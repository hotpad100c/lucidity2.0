package ml.mypals.lucidity.mixin.features.arrowCamera;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Camera.class)
public interface CameraAccessor {
    @Accessor("eyeHeight")
    void lucidity$setEyeHeight(float eyeHeight);

    @Accessor("eyeHeightOld")
    void lucidity$setEyeHeightOld(float eyeHeightOld);
}
