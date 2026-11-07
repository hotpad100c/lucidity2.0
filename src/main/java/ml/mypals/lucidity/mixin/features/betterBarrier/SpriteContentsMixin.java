package ml.mypals.lucidity.mixin.features.betterBarrier;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.unimi.dsi.fastutil.ints.IntList;
import ml.mypals.lucidity.features.betterBarrier.BetterBarrier;
import ml.mypals.lucidity.features.betterBarrier.HideableAnimation;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BooleanSupplier;

@Mixin(SpriteContents.class)
public abstract class SpriteContentsMixin {
    @Shadow
    public abstract Identifier name();

    @Shadow
    public abstract IntList getUniqueFrames();

    @ModifyReturnValue(method = "createAnimationState", at = @At("RETURN"))
    private SpriteContents.AnimationState lucidity_betterBarrier$bindVisibility(SpriteContents.AnimationState state) {
        BooleanSupplier visibility = BetterBarrier.spriteVisibility(name());
        if (state != null && visibility != null) {
            ((HideableAnimation) state).lucidity$bindVisibility(visibility, getUniqueFrames().size() - 1);
        }
        return state;
    }
}
