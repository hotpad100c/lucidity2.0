package ml.mypals.lucidity.mixin.features.visualizers.entityYaw;

import ml.mypals.lucidity.config.FeatureToggle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static ml.mypals.lucidity.config.VisualizerColors.BODY_ROT_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.YROT_COLOR;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "showHitboxes", at = @At("TAIL"))
    private void showYaw(Entity target, float partialTick, boolean serverSide, CallbackInfo ci) {
        if (serverSide || !FeatureToggle.BODY_YAW.getBooleanValue()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getCameraEntity() == null || target.is(minecraft.getCameraEntity())) return;
        Entity serverEntity = lucidity$getServerSideEntity(target);
        Entity entity = serverEntity != null ? serverEntity : target;
        Vec3 origin = target.getPosition(partialTick).add(0.0, entity.getBbHeight() / 2, 0.0);
        Gizmos.arrow(origin, origin.add(Vec3.directionFromRotation(0.0F, entity.getYRot(partialTick)).scale(2.5F)), YROT_COLOR.getIntegerValue());
        if (entity instanceof LivingEntity livingEntity) {
            Gizmos.arrow(origin, origin.add(Vec3.directionFromRotation(0.0F, livingEntity.getPreciseBodyRotation(partialTick)).scale(3.0F)), BODY_ROT_COLOR.getIntegerValue());
        }
    }

    @Unique
    private static Entity lucidity$getServerSideEntity(Entity entity) {
        IntegratedServer integratedServer = Minecraft.getInstance().getSingleplayerServer();
        if (integratedServer != null) {
            ServerLevel serverLevel = integratedServer.getLevel(entity.level().dimension());
            if (serverLevel != null) {
                return serverLevel.getEntity(entity.getId());
            }
        }
        return null;
    }
}
