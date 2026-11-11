package ml.mypals.lucidity.features.blockGlow.flashback;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.moulberry.flashback.keyframe.interpolation.InterpolationType;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;

/**
 * Flashback 有几处用 context.serialize(keyframe) 按运行时类型选适配器，没注册的关键帧类会被反射写出、缺 "type"，
 * 读回时整个编辑器状态加载失败；所以既注册成 Gson 适配器，也给 Keyframe.TypeAdapter 的路径用同一份格式。
 */
public final class GlowKeyframeSerializer implements JsonSerializer<GlowKeyframe>, JsonDeserializer<GlowKeyframe> {
	public static final GlowKeyframeSerializer INSTANCE = new GlowKeyframeSerializer();

	private GlowKeyframeSerializer() {
	}

	public static JsonObject write(GlowKeyframe keyframe, JsonSerializationContext context) {
		JsonObject json = new JsonObject();
		json.addProperty("type", GlowKeyframeType.ID);
		json.addProperty("area", keyframe.areaKey);
		json.addProperty("red", keyframe.red);
		json.addProperty("green", keyframe.green);
		json.addProperty("blue", keyframe.blue);
		json.addProperty("alpha", keyframe.alpha);
		json.add("interpolation_type", context.serialize(keyframe.interpolationType()));
		return json;
	}

	public static GlowKeyframe read(JsonObject json, JsonDeserializationContext context) {
		InterpolationType interpolation = json.has("interpolation_type")
			? context.deserialize(json.get("interpolation_type"), InterpolationType.class)
			: InterpolationType.getDefault();

		return new GlowKeyframe(
			json.has("area") ? json.get("area").getAsString() : "",
			channel(json, "red"), channel(json, "green"), channel(json, "blue"), channel(json, "alpha"),
			interpolation);
	}

	@Nullable
	public static GlowKeyframe readLegacyReflective(JsonObject json, JsonDeserializationContext context) {
		if (json.has("type") || !json.has("areaKey") || !json.has("interpolationType")) {
			return null;
		}

		try {
			InterpolationType interpolation = context.deserialize(json.get("interpolationType"), InterpolationType.class);
			return new GlowKeyframe(json.get("areaKey").getAsString(),
				channel(json, "red"), channel(json, "green"), channel(json, "blue"), channel(json, "alpha"),
				interpolation == null ? InterpolationType.getDefault() : interpolation);
		}
		catch (RuntimeException e) {
			return null;
		}
	}

	private static float channel(JsonObject json, String name) {
		return json.has(name) ? json.get(name).getAsFloat() : 255.0F;
	}

	@Override
	public JsonElement serialize(GlowKeyframe keyframe, Type type, JsonSerializationContext context) {
		return write(keyframe, context);
	}

	@Override
	public GlowKeyframe deserialize(JsonElement element, Type type, JsonDeserializationContext context) throws JsonParseException {
		return read(element.getAsJsonObject(), context);
	}
}
