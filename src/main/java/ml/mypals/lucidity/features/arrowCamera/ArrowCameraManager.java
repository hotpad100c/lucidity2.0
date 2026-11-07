package ml.mypals.lucidity.features.arrowCamera;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import static ml.mypals.lucidity.config.FeatureToggle.ARROW_CAMERA;

public class ArrowCameraManager {
    private static final int CAMERA_ENTITY_ID = -1;
    private static final int LANDED_TICKS = 40;
    private static final int RETURN_TICKS = 20;
    private static final int MAX_FOV = 110;
    private static final double LANDED_DRIFT = 0.01;

    private static Marker camera;
    private static Projectile target;
    private static boolean landed;
    private static int landedTicks;
    private static boolean savedHudHidden;
    private static int savedFov;
    private static CameraType savedCameraType;

    public static void init() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (ARROW_CAMERA.getBooleanValue()
                    && !isActive()
                    && entity instanceof Projectile projectile
                    && minecraft.options.keySprint.isDown()
                    && minecraft.player != null
                    && projectile.getOwner() == minecraft.player
                    && !Vec3.ZERO.equals(projectile.getDeltaMovement())) {
                start(minecraft, projectile);
            }
        });
    }

    public static boolean isActive() {
        return camera != null;
    }

    public static void onClientTick() {
        if (!isActive()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level != camera.level() || minecraft.getCameraEntity() != camera) {
            stop(minecraft);
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        if (minecraft.options.keyShift.consumeClick()) {
            stop(minecraft);
            return;
        }
        camera.setOldPosAndRot();
        landed = landed || hasLanded(camera.level());
        if (!landed) {
            followTarget();
        } else if (--landedTicks <= 0) {
            stop(minecraft);
        } else if (landedTicks < RETURN_TICKS) {
            returnToPlayer(minecraft);
        } else if (landedTicks > RETURN_TICKS) {
            driftForward();
        }
    }

    private static void start(Minecraft minecraft, Projectile projectile) {
        Options options = minecraft.options;
        target = projectile;
        landed = false;
        landedTicks = LANDED_TICKS;
        camera = new Marker(EntityType.MARKER, projectile.level());
        camera.setId(CAMERA_ENTITY_ID);
        followTarget();
        camera.setOldPosAndRot();

        savedHudHidden = isHudHidden(minecraft);
        savedFov = options.fov().get();
        savedCameraType = options.getCameraType();
        setHudHidden(minecraft, true);
        options.fov().set(Math.min(savedFov + 1, MAX_FOV));
        options.setCameraType(CameraType.THIRD_PERSON_BACK);
        while (options.keyShift.consumeClick()) {
        }
        minecraft.setCameraEntity(camera);
    }

    private static void stop(Minecraft minecraft) {
        Options options = minecraft.options;
        setHudHidden(minecraft, savedHudHidden);
        options.fov().set(savedFov);
        options.setCameraType(savedCameraType);
        if (minecraft.getCameraEntity() == camera) {
            minecraft.setCameraEntity(minecraft.player);
        }
        camera = null;
        target = null;
    }

    private static boolean hasLanded(Level level) {
        if (!target.isAlive() || !level.hasChunkAt(camera.blockPosition())) {
            return true;
        }
        if (!(target instanceof AbstractArrow)) {
            return false;
        }
        Vec3 velocity = target.getDeltaMovement();
        if (Vec3.ZERO.equals(velocity)) {
            return true;
        }
        Vec3 start = target.position();
        return level.clip(new ClipContext(start, start.add(velocity), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target)).getType() == HitResult.Type.BLOCK;
    }

    private static void followTarget() {
        Vec3 velocity = target.getDeltaMovement();
        camera.setPos(target.getX(), target.getY() + 1, target.getZ());
        camera.setYRot((float) Mth.atan2(velocity.z, velocity.x) * Mth.RAD_TO_DEG - 90.0F);
        camera.setXRot((float) -Mth.atan2(velocity.y, velocity.horizontalDistance()) * Mth.RAD_TO_DEG);
        camera.setOldRot();
    }

    private static void driftForward() {
        float yaw = (camera.getYRot() + 90.0F) * Mth.DEG_TO_RAD;
        float pitch = (camera.getXRot() + 90.0F) * Mth.DEG_TO_RAD;
        camera.setPos(
                camera.getX() + Mth.cos(yaw) * LANDED_DRIFT,
                camera.getY() + Mth.sin(pitch) * LANDED_DRIFT,
                camera.getZ() + Mth.sin(yaw) * LANDED_DRIFT
        );
    }

    private static void returnToPlayer(Minecraft minecraft) {
        minecraft.options.setCameraType(savedCameraType);
        Vec3 eye = minecraft.player.getEyePosition();
        double progress = Math.sin((1.0 - landedTicks / (double) RETURN_TICKS) * Math.PI / 2.0);
        camera.setPos(
                Mth.lerp(progress, camera.getX(), eye.x),
                Mth.lerp(progress, camera.getY(), eye.y),
                Mth.lerp(progress, camera.getZ(), eye.z)
        );
    }

    private static boolean isHudHidden(Minecraft minecraft) {
        //? if >=26.2 {
        /*return minecraft.gui.hud.isHidden();
        *///?} else {
        return minecraft.options.hideGui;
        //?}
    }

    private static void setHudHidden(Minecraft minecraft, boolean hidden) {
        //? if >=26.2 {
        /*if (minecraft.gui.hud.isHidden() != hidden) {
            minecraft.gui.hud.toggle();
        }
        *///?} else {
        minecraft.options.hideGui = hidden;
        //?}
    }
}
