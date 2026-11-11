package ml.mypals.lucidity.mixin.features.blockGlow.flashback;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.moulberry.flashback.keyframe.Keyframe;
import ml.mypals.lucidity.features.blockGlow.flashback.GlowKeyframe;
import ml.mypals.lucidity.features.blockGlow.flashback.GlowKeyframeSerializer;
import ml.mypals.lucidity.features.blockGlow.flashback.GlowKeyframeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Type;

@Pseudo
@Mixin(targets = "com.moulberry.flashback.keyframe.Keyframe$TypeAdapter", remap = false)
public class KeyframeTypeAdapterMixin {
	@Inject(
		method = "serialize(Lcom/moulberry/flashback/keyframe/Keyframe;Ljava/lang/reflect/Type;Lcom/google/gson/JsonSerializationContext;)Lcom/google/gson/JsonElement;",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void lucidity$serializeGlow(Keyframe keyframe, Type type, JsonSerializationContext context, CallbackInfoReturnable<JsonElement> cir) {
		if (keyframe instanceof GlowKeyframe glow) {
			cir.setReturnValue(GlowKeyframeSerializer.write(glow, context));
		}
	}

	@Inject(
		method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lcom/moulberry/flashback/keyframe/Keyframe;",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void lucidity$deserializeGlow(JsonElement element, Type type, JsonDeserializationContext context, CallbackInfoReturnable<Keyframe> cir) {
		if (!element.isJsonObject()) {
			return;
		}

		JsonObject json = element.getAsJsonObject();
		if (!json.has("type")) {
			GlowKeyframe recovered = GlowKeyframeSerializer.readLegacyReflective(json, context);
			if (recovered != null) {
				cir.setReturnValue(recovered);
			}

			return;
		}

		if (GlowKeyframeType.ID.equals(json.get("type").getAsString())) {
			cir.setReturnValue(GlowKeyframeSerializer.read(json, context));
		}
	}
}
