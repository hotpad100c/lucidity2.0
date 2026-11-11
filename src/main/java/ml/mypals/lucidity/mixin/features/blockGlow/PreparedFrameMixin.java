package ml.mypals.lucidity.mixin.features.blockGlow;

import ml.mypals.lucidity.features.blockGlow.GlowRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.2 起描边后处理只在本帧有描边提交时才跑，发光网格不走提交，要单独打开。 */
@Pseudo
@Mixin(targets = "net.minecraft.client.renderer.feature.FeatureRenderDispatcher$PreparedFrame")
public class PreparedFrameMixin {
	@Inject(method = "hasAnyOutline", at = @At("RETURN"), cancellable = true)
	private void lucidity$glowNeedsOutline(CallbackInfoReturnable<Boolean> cir) {
		if (GlowRenderer.hasAnything()) {
			//? if >=26.3 {
			/*GlowRenderer.prepare();
			*///?}
			cir.setReturnValue(true);
		}
	}
}
