package ml.mypals.lucidity.features.blockGlow;

import net.fabricmc.loader.api.FabricLoader;

final class FlashbackCompat {
	private FlashbackCompat() {
	}

	static void init() {
		if (!FabricLoader.getInstance().isModLoaded("flashback")) {
			return;
		}

		try {
			ml.mypals.lucidity.features.blockGlow.flashback.GlowKeyframeType.register();
		}
		catch (Throwable throwable) {
			BlockGlow.LOGGER.warn("Failed to register the glow colour keyframe with Flashback", throwable);
		}
	}
}
