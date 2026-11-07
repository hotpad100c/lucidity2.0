package ml.mypals.lucidity.mixin.features.betterBarrier;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ml.mypals.lucidity.features.betterBarrier.HideableAnimation;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(SpriteContents.AnimationState.class)
public abstract class SpriteAnimationStateMixin implements HideableAnimation {
    @Shadow
    private int frame;
    @Shadow
    private int subFrame;
    @Shadow
    private boolean isDirty;

    @Unique
    private BooleanSupplier lucidity$visibility;
    @Unique
    private int lucidity$blankFrame;

    @Override
    public void lucidity$bindVisibility(BooleanSupplier visibility, int blankFrame) {
        lucidity$visibility = visibility;
        lucidity$blankFrame = blankFrame;
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private int lucidity_betterBarrier$skipBlankFrame(int size) {
        return lucidity$visibility == null ? size : size - 1;
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void lucidity_betterBarrier$hide(CallbackInfo ci) {
        if (lucidity$visibility != null && !lucidity$visibility.getAsBoolean()) {
            frame = lucidity$blankFrame;
            subFrame = 0;
            isDirty = true;
        }
    }
}
