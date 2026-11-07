package ml.mypals.lucidity.features.visualizers.trajectory;

import fi.dy.masa.malilib.config.options.ConfigColor;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.box.BoxFaceShape;
import ml.mypals.ryansrenderingkit.shape.line.StripLineShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.TRAJECTORY;
import static ml.mypals.lucidity.config.VisualizerColors.FAR_TRAJECTORY_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.LINER_TRAJECTORY_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.MOB_TRAJECTORY_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.NEAR_TRAJECTORY_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.PLAYER_TRAJECTORY_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.SELF_TRAJECTORY_COLOR;
import static ml.mypals.lucidity.utils.LucidityColorHelper.c4f2C;

public class TrajectoryManager {
    private static final int MAX_STEPS = 100;
    private static final double PROJECTILE_RANGE_SQR = 128 * 128;
    private static final double HAND_OFFSET = 1.0;
    private static final double MARKER_RADIUS = 0.2;
    private static final float LINE_WIDTH = 2.0F;
    private static final float THROW_POWER = 1.5F;
    private static final float BOW_POWER = 3.0F;
    private static final float CROSSBOW_POWER = 3.15F;
    private static final float SLOW_POWER = 1.6F;

    private static final Flight THROWN = new Flight(false, 0.03, 0.99F, 0.8F, 0.0);
    private static final Flight ARROW = new Flight(true, 0.05, 0.99F, 0.6F, 0.0);
    private static final Flight TRIDENT = new Flight(true, 0.05, 0.99F, 0.99F, 0.0);
    private static final Flight STRAIGHT = new Flight(true, 0.0, 1.0F, 1.0F, 0.0);

    private static final Map<UUID, Visual> VISUALS = new HashMap<>();

    private record Flight(boolean movesBeforeDrag, double gravity, float airInertia, float waterInertia, double acceleration) {
    }

    private record Launch(Flight flight, float power, boolean inheritsMovement) {
    }

    private record Path(List<Vec3> points, @Nullable Vec3 hit) {
    }

    private static final class Visual {
        private final StripLineShape line;
        private @Nullable BoxFaceShape marker;

        private Visual(StripLineShape line) {
            this.line = line;
        }

        private void discard() {
            line.discard();
            if (marker != null) {
                marker.discard();
            }
        }
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        Set<UUID> shown = new HashSet<>();
        if (TRAJECTORY.getBooleanValue() && level != null && player != null) {
            for (Entity entity : level.entitiesForRendering()) {
                Path path = null;
                ConfigColor color = null;
                if (entity instanceof LivingEntity living && living.isAlive()) {
                    path = predictHeld(level, living, living == player);
                    color = living == player ? SELF_TRAJECTORY_COLOR : living instanceof Player ? PLAYER_TRAJECTORY_COLOR : MOB_TRAJECTORY_COLOR;
                } else if (entity instanceof Projectile projectile && projectile.distanceToSqr(player) <= PROJECTILE_RANGE_SQR) {
                    Flight flight = flightOf(projectile);
                    if (flight != null) {
                        path = simulate(level, projectile.position(), projectile.getDeltaMovement(), flight);
                        color = projectile instanceof ThrowableProjectile ? NEAR_TRAJECTORY_COLOR : projectile instanceof AbstractArrow ? FAR_TRAJECTORY_COLOR : LINER_TRAJECTORY_COLOR;
                    }
                }
                if (path != null) {
                    show(entity, path, c4f2C(color.getColor()));
                    shown.add(entity.getUUID());
                }
            }
        }
        VISUALS.entrySet().removeIf(entry -> {
            if (shown.contains(entry.getKey())) {
                return false;
            }
            entry.getValue().discard();
            return true;
        });
    }

    private static @Nullable Path predictHeld(Level level, LivingEntity entity, boolean offsetToHand) {
        ItemStack stack = heldLauncher(entity);
        Launch launch = launchOf(entity, stack);
        if (launch == null) {
            return null;
        }
        Vec3 direction = entity instanceof Player
                ? Vec3.directionFromRotation(entity.getXRot(), entity.getYRot())
                : entity.getViewVector(1.0F);
        Vec3 velocity = direction.scale(launch.power());
        if (launch.inheritsMovement()) {
            Vec3 movement = entity.getKnownMovement();
            velocity = velocity.add(movement.x, entity.onGround() ? 0.0 : movement.y, movement.z);
        }
        Path path = simulate(level, new Vec3(entity.getX(), entity.getEyeY() - 0.1F, entity.getZ()), velocity, launch.flight());
        if (offsetToHand) {
            offsetToHand(path.points(), entity, stack);
        }
        return path;
    }

    private static ItemStack heldLauncher(LivingEntity entity) {
        if (isLauncher(entity.getUseItem())) {
            return entity.getUseItem();
        }
        ItemStack main = entity.getMainHandItem();
        return isLauncher(main) ? main : entity.getOffhandItem();
    }

    private static boolean isLauncher(ItemStack stack) {
        return stack.is(Items.SNOWBALL) || stack.is(Items.EGG) || stack.is(Items.ENDER_PEARL)
                || stack.is(Items.BOW) || stack.is(Items.TRIDENT) || stack.is(Items.CROSSBOW);
    }

    private static @Nullable Launch launchOf(LivingEntity entity, ItemStack stack) {
        boolean player = entity instanceof Player;
        boolean inUse = entity.getUseItem() == stack;
        if (stack.is(Items.SNOWBALL) || stack.is(Items.EGG) || stack.is(Items.ENDER_PEARL)) {
            return new Launch(THROWN, THROW_POWER, player);
        }
        if (stack.is(Items.BOW)) {
            float pull = BowItem.getPowerForTime(entity.getTicksUsingItem());
            return inUse && pull >= 0.1F ? new Launch(ARROW, player ? pull * BOW_POWER : SLOW_POWER, player) : null;
        }
        if (stack.is(Items.TRIDENT)) {
            if (!inUse || player && EnchantmentHelper.getTridentSpinAttackStrength(stack, entity) > 0.0F) {
                return null;
            }
            return new Launch(TRIDENT, player ? TridentItem.PROJECTILE_SHOOT_POWER : SLOW_POWER, player);
        }
        if (stack.is(Items.CROSSBOW)) {
            ChargedProjectiles charged = stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
            if (charged.isEmpty()) {
                return null;
            }
            boolean firework = charged.contains(Items.FIREWORK_ROCKET);
            return new Launch(firework ? STRAIGHT : ARROW, firework || !player ? SLOW_POWER : CROSSBOW_POWER, false);
        }
        return null;
    }

    private static @Nullable Flight flightOf(Projectile projectile) {
        if (projectile instanceof ThrowableProjectile) {
            return new Flight(THROWN.movesBeforeDrag(), projectile.getGravity(), THROWN.airInertia(), THROWN.waterInertia(), 0.0);
        }
        if (projectile instanceof AbstractArrow arrow) {
            if (arrow.isInGround() || arrow.isNoPhysics()) {
                return null;
            }
            Flight base = arrow instanceof ThrownTrident ? TRIDENT : ARROW;
            return new Flight(base.movesBeforeDrag(), arrow.getGravity(), base.airInertia(), base.waterInertia(), 0.0);
        }
        if (projectile instanceof AbstractHurtingProjectile hurting) {
            if (hurting instanceof AbstractWindCharge) {
                return new Flight(false, 0.0, 1.0F, 1.0F, hurting.accelerationPower);
            }
            float inertia = hurting instanceof WitherSkull skull && skull.isDangerous() ? 0.73F : 0.95F;
            return new Flight(false, 0.0, inertia, 0.8F, hurting.accelerationPower);
        }
        return projectile instanceof ShulkerBullet ? STRAIGHT : null;
    }

    private static Path simulate(Level level, Vec3 start, Vec3 startVelocity, Flight flight) {
        List<Vec3> points = new ArrayList<>();
        points.add(start);
        Vec3 position = start;
        Vec3 velocity = startVelocity;
        for (int step = 0; step < MAX_STEPS; step++) {
            boolean inWater = level.getFluidState(BlockPos.containing(position)).is(FluidTags.WATER);
            float inertia = inWater ? flight.waterInertia() : flight.airInertia();
            if (!flight.movesBeforeDrag()) {
                velocity = velocity.add(0.0, -flight.gravity(), 0.0);
                velocity = velocity.add(velocity.normalize().scale(flight.acceleration())).scale(inertia);
            } else if (inWater) {
                velocity = velocity.scale(inertia);
            }

            Vec3 next = position.add(velocity);
            BlockHitResult hit = level.clip(new ClipContext(position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (hit.getType() != HitResult.Type.MISS) {
                points.add(hit.getLocation());
                return new Path(points, hit.getLocation());
            }
            points.add(next);
            position = next;

            if (flight.movesBeforeDrag()) {
                if (!inWater) {
                    velocity = velocity.scale(inertia);
                }
                velocity = velocity.add(0.0, -flight.gravity(), 0.0);
            }
        }
        return new Path(points, null);
    }

    private static void offsetToHand(List<Vec3> points, LivingEntity owner, ItemStack stack) {
        HumanoidArm arm = stack == owner.getOffhandItem() ? owner.getMainArm().getOpposite() : owner.getMainArm();
        double yaw = Math.toRadians(owner.getYRot());
        Vec3 side = new Vec3(-Math.cos(yaw), 0.0, -Math.sin(yaw)).scale(arm == HumanoidArm.RIGHT ? HAND_OFFSET : -HAND_OFFSET);
        int last = points.size() - 1;
        for (int i = 0; i <= last; i++) {
            points.set(i, points.get(i).add(side.scale(1.0 - (double) i / last)));
        }
    }

    private static void show(Entity entity, Path path, Color color) {
        Visual visual = VISUALS.get(entity.getUUID());
        if (visual == null) {
            StripLineShape line = ShapeGenerator.generateStripLine()
                    .vertexes(path.points())
                    .lineWidth(LINE_WIDTH)
                    .color(color)
                    .build(Shape.RenderingType.BATCH);
            ShapeManagers.addShape(shapeId("trajectory_line_", entity), line);
            visual = new Visual(line);
            VISUALS.put(entity.getUUID(), visual);
        } else {
            visual.line.setVertexes(path.points());
            visual.line.setBaseColor(color);
        }
        visual.line.syncLastToTarget();

        Vec3 hit = path.hit();
        if (hit == null) {
            if (visual.marker != null) {
                visual.marker.enabled = false;
            }
            return;
        }
        if (visual.marker == null) {
            visual.marker = ShapeGenerator.generateBoxFace().color(color).build(Shape.RenderingType.BATCH);
            ShapeManagers.addShape(shapeId("trajectory_hit_", entity), visual.marker);
        }
        visual.marker.enabled = true;
        visual.marker.setBaseColor(color);
        visual.marker.forceSetCorners(
                hit.subtract(MARKER_RADIUS, MARKER_RADIUS, MARKER_RADIUS),
                hit.add(MARKER_RADIUS, MARKER_RADIUS, MARKER_RADIUS)
        );
        visual.marker.syncLastToTarget();
    }

    private static Identifier shapeId(String prefix, Entity entity) {
        return Identifier.fromNamespaceAndPath(MOD_ID, prefix + entity.getStringUUID().toLowerCase());
    }
}
