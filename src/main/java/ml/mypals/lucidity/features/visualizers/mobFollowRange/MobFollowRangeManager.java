package ml.mypals.lucidity.features.visualizers.mobFollowRange;

import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.shape.cylinder.CylinderWireframeShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.shape.round.LineCircleShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.joml.Vector3fc;

import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.MOB_CHASE_RANGE;
import static ml.mypals.lucidity.config.FeatureToggle.MOB_EYE_LINE;
import static ml.mypals.lucidity.config.FeatureToggle.WARDEN_SONIC_BOOM_RANGE;

public class MobFollowRangeManager {
    private static final double SCAN_RADIUS = 50;
    private static final float SONIC_BOOM_RADIUS = 15;
    private static final float SONIC_BOOM_HEIGHT = 40;
    private static final long SONIC_BOOM_DURATION_MILLIS = 3000;
    private static final Vec3 CIRCLE_OFFSET = new Vec3(0, 0.05, 0);

    private static final Map<Identifier, Shape> shapes = new HashMap<>();
    private static final Map<Identifier, EyeLine> eyeLines = new HashMap<>();
    private static volatile Map<Integer, Double> serverFollowRanges = Map.of();

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Set<Identifier> touched = new HashSet<>();
        boolean chase = MOB_CHASE_RANGE.getBooleanValue();
        boolean eyeLine = MOB_EYE_LINE.getBooleanValue();
        boolean sonicBoom = WARDEN_SONIC_BOOM_RANGE.getBooleanValue();

        if (mc.level != null && mc.player != null && (chase || eyeLine || sonicBoom)) {
            List<Mob> mobs = mc.level.getEntitiesOfClass(Mob.class, mc.player.getBoundingBox().inflate(SCAN_RADIUS),
                    mob -> mob.isAlive() && (mob instanceof Monster || mob instanceof IronGolem));
            requestServerFollowRanges(mc, mc.level.dimension(), mobs);
            for (Mob mob : mobs) {
                double followRange = getFollowRange(mob);
                if (chase) {
                    updateChaseRange(mob, followRange, touched);
                }
                if (eyeLine) {
                    updateEyeLines(mc.level, mob, followRange, touched);
                }
                if (sonicBoom && mob instanceof Warden warden && isChargingSonicBoom(warden)) {
                    updateSonicBoomRange(warden, touched);
                }
            }
        }

        shapes.entrySet().removeIf(entry -> {
            if (touched.contains(entry.getKey())) {
                return false;
            }
            entry.getValue().discard();
            return true;
        });
        eyeLines.keySet().retainAll(touched);
    }

    public static double getFollowRange(Mob mob) {
        return serverFollowRanges.getOrDefault(mob.getId(), mob.getAttributeValue(Attributes.FOLLOW_RANGE));
    }

    private static void requestServerFollowRanges(Minecraft mc, ResourceKey<Level> dimension, List<Mob> mobs) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) {
            serverFollowRanges = Map.of();
            return;
        }
        int[] ids = mobs.stream().mapToInt(Entity::getId).toArray();
        server.execute(() -> {
            ServerLevel level = server.getLevel(dimension);
            if (level == null) {
                return;
            }
            Map<Integer, Double> ranges = new HashMap<>();
            for (int id : ids) {
                if (level.getEntity(id) instanceof Mob serverMob) {
                    ranges.put(id, serverMob.getAttributeValue(Attributes.FOLLOW_RANGE));
                }
            }
            serverFollowRanges = ranges;
        });
    }

    private static void updateChaseRange(Mob mob, double followRange, Set<Identifier> touched) {
        Vec3 center = mob.position().add(CIRCLE_OFFSET);
        LineCircleShape circle = getOrCreate("mob_chase_range_" + mob.getStringUUID(), touched, () -> ShapeGenerator.generateLineCircle()
                .axis(CircleLikeShape.CircleAxis.Y)
                .segments(64)
                .radius((float) followRange)
                .pos(center)
                .color(Color.ORANGE)
                .build(RenderHint.DYNAMIC));
        circle.setRadius((float) followRange);
        circle.getTransformer().setShapeWorldPivot(center);
    }

    private static void updateEyeLines(Level level, Mob mob, double followRange, Set<Identifier> touched) {
        Vec3 eye = mob.getEyePosition();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(followRange),
                target -> target != mob && target.isAlive() && isPotentialTarget(mob, target) && mob.distanceToSqr(target) <= followRange * followRange);
        for (LivingEntity target : targets) {
            BlockHitResult hit = level.clip(new ClipContext(eye, target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob));
            boolean visible = hit.getType() == HitResult.Type.MISS;
            String path = "mob_eye_line_" + mob.getStringUUID() + "_" + target.getStringUUID();
            EyeLine eyeLine = eyeLines.computeIfAbsent(Identifier.fromNamespaceAndPath(MOD_ID, path), key -> new EyeLine(mob, target));
            eyeLine.blockedAt = visible ? null : hit.getLocation();
            LineShape line = getOrCreate(path, touched, () -> ShapeGenerator.generateLine()
                    .start(eye)
                    .end(target.getEyePosition())
                    .seeThrough(true)
                    .transform(transformer -> eyeLine.place((LineShape) transformer.getShape()))
                    .build(RenderHint.DYNAMIC));
            line.setBaseColor(visible ? Color.GREEN : Color.RED);
        }
    }

    private static final class EyeLine {
        private static final double CROSSHAIR_DISTANCE = 1.0;

        private final Mob mob;
        private final LivingEntity target;
        private volatile Vec3 blockedAt;

        private EyeLine(Mob mob, LivingEntity target) {
            this.mob = mob;
            this.target = target;
        }

        private void place(LineShape line) {
            Minecraft mc = Minecraft.getInstance();
            float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            Vec3 blocked = this.blockedAt;
            line.forceSetStart(this.mob.getEyePosition(partialTick));
            line.forceSetEnd(blocked != null ? blocked : targetPoint(mc, partialTick));
        }

        private Vec3 targetPoint(Minecraft mc, float partialTick) {
            if (this.target == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) {
                Camera camera = Platform.camera(mc);
                Vector3fc forward = camera.forwardVector();
                return camera.position().add(forward.x() * CROSSHAIR_DISTANCE, forward.y() * CROSSHAIR_DISTANCE, forward.z() * CROSSHAIR_DISTANCE);
            }
            return this.target.getEyePosition(partialTick);
        }
    }

    private static boolean isPotentialTarget(Mob mob, LivingEntity target) {
        if (target instanceof Player player) {
            return !player.isSpectator();
        }
        if (mob instanceof IronGolem) {
            return target instanceof Enemy && !(target instanceof Creeper);
        }
        return target instanceof AbstractVillager || target instanceof IronGolem || target instanceof SnowGolem;
    }

    private static boolean isChargingSonicBoom(Warden warden) {
        return warden.sonicBoomAnimationState.isStarted()
                && warden.sonicBoomAnimationState.getTimeInMillis(warden.tickCount) < SONIC_BOOM_DURATION_MILLIS;
    }

    private static void updateSonicBoomRange(Warden warden, Set<Identifier> touched) {
        CylinderWireframeShape cylinder = getOrCreate("warden_sonic_boom_range_" + warden.getStringUUID(), touched, () -> ShapeGenerator.generateCylinderWireframe()
                .axis(CircleLikeShape.CircleAxis.Y)
                .segments(48)
                .radius(SONIC_BOOM_RADIUS)
                .height(SONIC_BOOM_HEIGHT)
                .pos(warden.position())
                .color(Color.CYAN)
                .seeThrough(true)
                .build(RenderHint.DYNAMIC));
        cylinder.getTransformer().setShapeWorldPivot(warden.position());
    }

    @SuppressWarnings("unchecked")
    private static <T extends Shape> T getOrCreate(String path, Set<Identifier> touched, Supplier<T> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, path);
        touched.add(id);
        return (T) shapes.computeIfAbsent(id, key -> {
            T shape = factory.get();
            ShapeRegistry.add(key, shape);
            return shape;
        });
    }
}
