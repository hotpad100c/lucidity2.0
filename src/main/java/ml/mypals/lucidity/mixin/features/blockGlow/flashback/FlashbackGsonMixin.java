package ml.mypals.lucidity.mixin.features.blockGlow.flashback;

import com.google.gson.GsonBuilder;
import ml.mypals.lucidity.features.blockGlow.flashback.GlowKeyframe;
import ml.mypals.lucidity.features.blockGlow.flashback.GlowKeyframeSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** build() 对 PRETTY 和 COMPRESSED 各调用一次，在返回时注册就两份都覆盖了。 */
@Pseudo
@Mixin(targets = "com.moulberry.flashback.FlashbackGson", remap = false)
public class FlashbackGsonMixin {
	@Inject(method = "build", at = @At("RETURN"), remap = false)
	private static void lucidity$registerGlowKeyframe(CallbackInfoReturnable<GsonBuilder> cir) {
		GsonBuilder builder = cir.getReturnValue();
		if (builder != null) {
			builder.registerTypeAdapter(GlowKeyframe.class, GlowKeyframeSerializer.INSTANCE);
		}
	}
}
