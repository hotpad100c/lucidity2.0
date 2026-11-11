package ml.mypals.lucidity.features.blockGlow.flashback;

import com.moulberry.flashback.keyframe.change.KeyframeChange;
import com.moulberry.flashback.keyframe.handler.KeyframeHandler;
import ml.mypals.lucidity.features.blockGlow.GlowColorOverrides;

public record GlowKeyframeChange(String areaKey, float red, float green, float blue, float alpha) implements KeyframeChange {
	@Override
	public void apply(KeyframeHandler keyframeHandler) {
		if (this.areaKey == null || this.areaKey.isEmpty()) {
			return;
		}

		GlowColorOverrides.set(this.areaKey, (channel(this.red) << 16) | (channel(this.green) << 8) | channel(this.blue));
	}

	private static int channel(float value) {
		return Math.round(Math.clamp(value, 0.0F, 255.0F));
	}

	@Override
	public KeyframeChange interpolate(KeyframeChange other, double amount) {
		if (!(other instanceof GlowKeyframeChange target)) {
			return this;
		}

		return new GlowKeyframeChange(
			this.areaKey,
			(float) (this.red + (target.red - this.red) * amount),
			(float) (this.green + (target.green - this.green) * amount),
			(float) (this.blue + (target.blue - this.blue) * amount),
			(float) (this.alpha + (target.alpha - this.alpha) * amount));
	}
}
