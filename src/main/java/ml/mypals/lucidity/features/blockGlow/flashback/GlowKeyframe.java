package ml.mypals.lucidity.features.blockGlow.flashback;

import com.google.common.collect.Maps;
import com.moulberry.flashback.keyframe.Keyframe;
import com.moulberry.flashback.keyframe.KeyframeType;
import com.moulberry.flashback.keyframe.change.KeyframeChange;
import com.moulberry.flashback.keyframe.interpolation.InterpolationType;
import com.moulberry.flashback.spline.CatmullRom;
import com.moulberry.flashback.spline.Hermite;
import imgui.moulberry90.ImGui;
import ml.mypals.lucidity.features.blockGlow.BlockGlow;
import ml.mypals.lucidity.features.blockGlow.GlowColorOverrides;
import ml.mypals.lucidity.selectiverendering.region.Region;
import net.minecraft.client.resources.language.I18n;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GlowKeyframe extends Keyframe {
	public String areaKey;
	public float red;
	public float green;
	public float blue;
	public float alpha;

	public GlowKeyframe(String areaKey, float red, float green, float blue, float alpha) {
		this.areaKey = areaKey == null ? "" : areaKey;
		this.red = red;
		this.green = green;
		this.blue = blue;
		this.alpha = alpha;
	}

	public GlowKeyframe(String areaKey, float red, float green, float blue, float alpha, InterpolationType interpolationType) {
		this(areaKey, red, green, blue, alpha);
		this.interpolationType(interpolationType);
	}

	@Override
	public KeyframeType<?> keyframeType() {
		return GlowKeyframeType.INSTANCE;
	}

	@Override
	public Keyframe copy() {
		return new GlowKeyframe(this.areaKey, this.red, this.green, this.blue, this.alpha, this.interpolationType());
	}

	@Override
	public void renderEditKeyframe(Consumer<Consumer<Keyframe>> update) {
		String picked = renderRegionSelector(this.areaKey);
		if (picked != null) {
			update.accept(keyframe -> ((GlowKeyframe) keyframe).areaKey = picked);
		}

		float[] rgba = {this.red / 255.0F, this.green / 255.0F, this.blue / 255.0F, this.alpha / 255.0F};
		ImGui.setNextItemWidth(200);
		if (ImGui.colorEdit4(I18n.get("selective_rendering.glow.flashback.color"), rgba)) {
			update.accept(keyframe -> {
				GlowKeyframe target = (GlowKeyframe) keyframe;
				target.red = rgba[0] * 255.0F;
				target.green = rgba[1] * 255.0F;
				target.blue = rgba[2] * 255.0F;
				target.alpha = rgba[3] * 255.0F;
			});
		}
	}

	@Nullable
	static String renderRegionSelector(String currentKey) {
		List<Region> regions = BlockGlow.STORE.published();
		if (regions.isEmpty()) {
			ImGui.text(I18n.get("selective_rendering.glow.flashback.no_regions"));
			return null;
		}

		String result = null;
		ImGui.setNextItemWidth(260);
		if (ImGui.beginCombo(I18n.get("selective_rendering.glow.flashback.region"), label(currentKey, regions))) {
			for (int index = 0; index < regions.size(); index++) {
				String key = GlowColorOverrides.keyOf(regions.get(index));
				if (ImGui.selectable(describe(regions.get(index), index), key.equals(currentKey))) {
					result = key;
				}
			}

			ImGui.endCombo();
		}

		return result;
	}

	static String describe(Region region, int index) {
		return "#" + (index + 1) + "  " + region.bounds().min().toShortString() + " -> " + region.bounds().max().toShortString();
	}

	private static String label(String key, List<Region> regions) {
		if (key == null || key.isEmpty()) {
			return I18n.get("selective_rendering.glow.flashback.pick_region");
		}

		for (int index = 0; index < regions.size(); index++) {
			if (GlowColorOverrides.keyOf(regions.get(index)).equals(key)) {
				return describe(regions.get(index), index);
			}
		}

		return key + " (?)";
	}

	@Override
	public @Nullable KeyframeChange createChange() {
		return new GlowKeyframeChange(this.areaKey, this.red, this.green, this.blue, this.alpha);
	}

	@Override
	public @Nullable KeyframeChange createSmoothInterpolatedChange(Keyframe p1, Keyframe p2, Keyframe p3, float t0, float t1, float t2, float t3, float amount) {
		GlowKeyframe k1 = (GlowKeyframe) p1;
		GlowKeyframe k2 = (GlowKeyframe) p2;
		GlowKeyframe k3 = (GlowKeyframe) p3;

		float r = CatmullRom.value(this.red, k1.red, k2.red, k3.red, t1 - t0, t2 - t0, t3 - t0, amount);
		float g = CatmullRom.value(this.green, k1.green, k2.green, k3.green, t1 - t0, t2 - t0, t3 - t0, amount);
		float b = CatmullRom.value(this.blue, k1.blue, k2.blue, k3.blue, t1 - t0, t2 - t0, t3 - t0, amount);
		float a = CatmullRom.value(this.alpha, k1.alpha, k2.alpha, k3.alpha, t1 - t0, t2 - t0, t3 - t0, amount);

		return new GlowKeyframeChange(this.areaKey, r, g, b, a);
	}

	@Override
	public @Nullable KeyframeChange createHermiteInterpolatedChange(Map<Float, Keyframe> keyframes, float amount) {
		double r = Hermite.value(Maps.transformValues(keyframes, k -> (double) ((GlowKeyframe) k).red), amount);
		double g = Hermite.value(Maps.transformValues(keyframes, k -> (double) ((GlowKeyframe) k).green), amount);
		double b = Hermite.value(Maps.transformValues(keyframes, k -> (double) ((GlowKeyframe) k).blue), amount);
		double a = Hermite.value(Maps.transformValues(keyframes, k -> (double) ((GlowKeyframe) k).alpha), amount);

		return new GlowKeyframeChange(this.areaKey, (float) r, (float) g, (float) b, (float) a);
	}
}
