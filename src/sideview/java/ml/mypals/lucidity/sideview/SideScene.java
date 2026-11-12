package ml.mypals.lucidity.sideview;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.features.multiServerChat.SideTerrain;
import ml.mypals.lucidity.features.multiServerChat.SideWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class SideScene {
    private static final double RANGE = 48;

    private record CachedBlockEntity(int revision, BlockState state, @Nullable BlockEntity blockEntity) {
    }

    private final Map<Long, CachedBlockEntity> blockEntities = new HashMap<>();
    private final Set<BlockEntityType<?>> brokenBlockEntities = new HashSet<>();
    private final Set<EntityType<?>> brokenEntities = new HashSet<>();
    private @Nullable SideTerrain terrain;

    static CameraRenderState camera(Vec3 eye, float yaw, float pitch) {
        CameraRenderState camera = new CameraRenderState();
        camera.pos = eye;
        camera.blockPos = BlockPos.containing(eye);
        camera.yRot = yaw;
        camera.xRot = pitch;
        camera.initialized = true;
        camera.orientation = new Quaternionf().rotationYXZ((float) Math.PI - yaw * (float) (Math.PI / 180.0), -pitch * (float) (Math.PI / 180.0), 0);
        return camera;
    }

    void submit(SideWorld world, Vec3 eye, CameraRenderState camera, SubmitNodeCollector collector, float ticks) {
        PoseStack poseStack = new PoseStack();
        this.submitBlockEntities(world.terrain(), eye, camera, poseStack, collector);
        this.submitEntities(world, eye, camera, poseStack, collector, ticks);
    }

    private void submitBlockEntities(SideTerrain terrain, Vec3 eye, CameraRenderState camera, PoseStack poseStack, SubmitNodeCollector collector) {
        if (terrain != this.terrain) {
            this.blockEntities.clear();
            this.terrain = terrain;
        }
        BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        Set<Long> seen = new HashSet<>();
        for (SideTerrain.BlockEntityData data : terrain.blockEntities()) {
            BlockPos pos = data.pos();
            if (pos.distToCenterSqr(eye) > RANGE * RANGE) {
                continue;
            }
            BlockState state = terrain.blockState(pos.getX(), pos.getY(), pos.getZ());
            long key = pos.asLong();
            seen.add(key);
            CachedBlockEntity cached = this.blockEntities.get(key);
            if (cached == null || cached.revision() != data.revision() || cached.state() != state) {
                cached = new CachedBlockEntity(data.revision(), state, create(data, state, terrain.registries()));
                this.blockEntities.put(key, cached);
            }
            BlockEntity blockEntity = cached.blockEntity();
            if (blockEntity == null || this.brokenBlockEntities.contains(blockEntity.getType())) {
                continue;
            }
            BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = dispatcher.getRenderer(blockEntity);
            if (renderer == null) {
                continue;
            }
            poseStack.pushPose();
            try {
                BlockEntityRenderState renderState = renderer.createRenderState();
                renderer.extractRenderState(blockEntity, renderState, 0, eye, null);
                poseStack.translate(pos.getX() - eye.x, pos.getY() - eye.y, pos.getZ() - eye.z);
                dispatcher.submit(renderState, poseStack, collector, camera);
            } catch (RuntimeException e) {
                this.brokenBlockEntities.add(blockEntity.getType());
                Lucidity.LOGGER.warn("Side view can't render block entity for {}", state, e);
            } finally {
                poseStack.popPose();
            }
        }
        this.blockEntities.keySet().retainAll(seen);
    }

    private static @Nullable BlockEntity create(SideTerrain.BlockEntityData data, BlockState state, @Nullable RegistryAccess registries) {
        try {
            BlockEntity blockEntity = data.type() != null
                    ? data.type().create(data.pos(), state)
                    : state.getBlock() instanceof EntityBlock block ? block.newBlockEntity(data.pos(), state) : null;
            if (blockEntity != null && data.tag() != null && registries != null) {
                blockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, data.tag()));
            }
            return blockEntity;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void submitEntities(SideWorld world, Vec3 eye, CameraRenderState camera, PoseStack poseStack, SubmitNodeCollector collector, float ticks) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        for (SideWorld.Tracked tracked : world.entities()) {
            EntityType<?> type = tracked.type();
            Vec3 at = tracked.renderPosition();
            if (this.brokenEntities.contains(type) || at.distanceToSqr(eye) > RANGE * RANGE) {
                continue;
            }
            try {
                EntityRenderState state = createState(dispatcher, type);
                if (state == null) {
                    continue;
                }
                EntityDimensions dimensions = type.getDimensions();
                state.entityType = type;
                state.x = at.x;
                state.y = at.y;
                state.z = at.z;
                state.ageInTicks = ticks;
                state.boundingBoxWidth = dimensions.width();
                state.boundingBoxHeight = dimensions.height();
                state.eyeHeight = dimensions.eyeHeight();
                state.distanceToCameraSq = at.distanceToSqr(eye);
                if (state instanceof LivingEntityRenderState living) {
                    living.bodyRot = tracked.renderYaw();
                    living.yRot = 0;
                    living.xRot = tracked.pitch();
                }
                dispatcher.submit(state, camera, at.x - eye.x, at.y - eye.y, at.z - eye.z, poseStack, collector);
            } catch (RuntimeException e) {
                this.brokenEntities.add(type);
                Lucidity.LOGGER.warn("Side view can't render entity {}", EntityType.getKey(type), e);
            }
        }
    }

    private static @Nullable EntityRenderState createState(EntityRenderDispatcher dispatcher, EntityType<?> type) {
        if (type == EntityTypes.PLAYER) {
            return dispatcher.getRenderer(new AvatarRenderState()).createRenderState();
        }
        EntityRenderState probe = new EntityRenderState();
        probe.entityType = type;
        EntityRenderer<?, ?> renderer = dispatcher.getRenderer(probe);
        return renderer == null ? null : renderer.createRenderState();
    }
}
