package ml.mypals.lucidity.mixin.features.visualizers.extendedHitbox;

import ml.mypals.lucidity.config.FeatureToggle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "showHitboxes", at = @At("TAIL"))
    private void showExtendedHitbox(Entity target, float partialTick, boolean serverSide, CallbackInfo ci) {
        if (serverSide || !FeatureToggle.EXTENDED_HITBOX.getBooleanValue()) return;
        Entity serverEntity = lucidity$getServerSideEntity(target);
        Entity entity = serverEntity != null ? serverEntity : target;
        if (entity instanceof Projectile projectile && projectile.getPickRadius() > 0) {
            Vec3 offset = target.getPosition(partialTick).subtract(entity.position());
            Gizmos.cuboid(entity.getBoundingBox().inflate(projectile.getPickRadius()).move(offset), GizmoStyle.stroke(0x99FFFF00));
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
