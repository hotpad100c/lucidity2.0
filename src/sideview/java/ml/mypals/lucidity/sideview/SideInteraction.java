package ml.mypals.lucidity.sideview;

import ml.mypals.lucidity.features.multiServerChat.SideInventory;
import ml.mypals.lucidity.features.multiServerChat.SideServer;
import ml.mypals.lucidity.features.multiServerChat.SideWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

final class SideInteraction {
    static final double BLOCK_REACH = 4.5;
    static final double ENTITY_REACH = 3.0;
    private static final int DESTROY_DELAY = 5;
    private static final float AIRBORNE_PENALTY = 5;
    private static final float CORRECT_TOOL_DIVISOR = 30;
    private static final float WRONG_TOOL_DIVISOR = 100;

    record Target(@Nullable BlockHitResult block, @Nullable SideWorld.Tracked entity, @Nullable Vec3 entityHit) {
        boolean empty() {
            return this.block == null && this.entity == null;
        }
    }

    private final SideServer server;
    private boolean attacking;
    private @Nullable BlockPos breaking;
    private @Nullable Direction breakingFace;
    private float progress;
    private int delay;

    SideInteraction(SideServer server) {
        this.server = server;
    }

    float progress() {
        return this.breaking == null ? 0 : this.progress;
    }

    static Target target(SideWorld world, float yaw, float pitch) {
        Vec3 eye = SideViewRenderer.eye(world);
        Vec3 look = Vec3.directionFromRotation(pitch, yaw);
        SideBlockGetter getter = new SideBlockGetter(world.terrain());
        BlockHitResult block = getter.clip(new ClipContext(eye, eye.add(look.scale(BLOCK_REACH)), ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, CollisionContext.empty()));
        double blockDistance = block.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : block.getLocation().distanceToSqr(eye);

        SideWorld.Tracked entity = null;
        Vec3 entityHit = null;
        double entityDistance = Math.min(ENTITY_REACH * ENTITY_REACH, blockDistance);
        Vec3 end = eye.add(look.scale(ENTITY_REACH));
        for (SideWorld.Tracked tracked : world.entities()) {
            AABB box = tracked.type().getDimensions().makeBoundingBox(tracked.position());
            Optional<Vec3> hit = box.contains(eye) ? Optional.of(eye) : box.clip(eye, end);
            if (hit.isPresent() && hit.get().distanceToSqr(eye) < entityDistance) {
                entity = tracked;
                entityHit = hit.get();
                entityDistance = hit.get().distanceToSqr(eye);
            }
        }
        if (entity != null) {
            return new Target(null, entity, entityHit);
        }
        return new Target(block.getType() == HitResult.Type.MISS ? null : block, null, null);
    }

    void attack(SideWorld world, float yaw, float pitch) {
        if (world.gameType() == GameType.SPECTATOR) {
            return;
        }
        this.attacking = true;
        Target target = target(world, yaw, pitch);
        this.server.send(ServerboundPunchPacket.INSTANCE);
        if (target.entity() != null) {
            this.server.send(new ServerboundAttackPacket(target.entity().id()));
            this.attacking = false;
        } else if (target.block() != null) {
            this.startBreaking(world, target.block());
        }
    }

    void release() {
        this.attacking = false;
        this.abort();
    }

    void use(SideWorld world, float yaw, float pitch, boolean sneaking) {
        if (world.gameType() == GameType.SPECTATOR) {
            return;
        }
        Target target = target(world, yaw, pitch);
        SideInventory inventory = world.inventory();
        if (target.entity() != null) {
            Vec3 location = target.entityHit().subtract(target.entity().position());
            this.server.send(new ServerboundInteractPacket(target.entity().id(), InteractionHand.MAIN_HAND, location, sneaking));
        } else if (target.block() != null) {
            this.server.send(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND, target.block(), inventory.nextSequence()));
        } else {
            inventory.use(InteractionHand.MAIN_HAND);
        }
        this.server.send(ServerboundPunchPacket.INSTANCE);
    }

    void tick(SideWorld world, float yaw, float pitch, boolean onGround) {
        if (this.delay > 0) {
            this.delay--;
            return;
        }
        if (!this.attacking) {
            return;
        }
        BlockHitResult block = target(world, yaw, pitch).block();
        if (block == null) {
            this.abort();
            return;
        }
        if (!block.getBlockPos().equals(this.breaking)) {
            this.abort();
            this.startBreaking(world, block);
            return;
        }
        BlockState state = world.terrain().blockState(this.breaking.getX(), this.breaking.getY(), this.breaking.getZ());
        if (state.isAir()) {
            this.breaking = null;
            return;
        }
        this.progress += rate(world, state, this.breaking, onGround);
        if (this.progress >= 1) {
            this.server.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, this.breaking,
                    this.breakingFace, world.inventory().nextSequence()));
            this.breaking = null;
            this.delay = DESTROY_DELAY;
        } else if (block.getDirection() != this.breakingFace) {
            this.breakingFace = block.getDirection();
            this.server.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.CHANGE_DESTROY_DIRECTION, this.breaking, this.breakingFace));
        }
    }

    private void startBreaking(SideWorld world, BlockHitResult block) {
        BlockPos pos = block.getBlockPos();
        Direction face = block.getDirection();
        this.server.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos, face,
                world.inventory().nextSequence()));
        if (world.gameType().isCreative()) {
            this.delay = DESTROY_DELAY;
            this.breaking = null;
            return;
        }
        this.breaking = pos;
        this.breakingFace = face;
        this.progress = 0;
    }

    private void abort() {
        if (this.breaking != null) {
            this.server.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.breaking, Direction.DOWN));
            this.breaking = null;
            this.progress = 0;
        }
    }

    private static float rate(SideWorld world, BlockState state, BlockPos pos, boolean onGround) {
        float hardness = state.getDestroySpeed(new SideBlockGetter(world.terrain()), pos);
        if (hardness < 0) {
            return 0;
        }
        SideInventory inventory = world.inventory();
        ItemStack tool = inventory.slot(SideInventory.HOTBAR_START + inventory.selected());
        float speed = tool.getDestroySpeed(state);
        if (!onGround) {
            speed /= AIRBORNE_PENALTY;
        }
        boolean correct = !state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state);
        return hardness == 0 ? 1 : speed / hardness / (correct ? CORRECT_TOOL_DIVISOR : WRONG_TOOL_DIVISOR);
    }
}
