package ml.mypals.lucidity.mixin.features.undoRedo;

import ml.mypals.lucidity.features.undoRedo.recorder.ActionRecorder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "addEntity", at = @At("TAIL"))
    private void lucidity$watchSpawn(Entity entity, CallbackInfo ci) {
        ActionRecorder.onEntityAdded(entity);
    }
}
