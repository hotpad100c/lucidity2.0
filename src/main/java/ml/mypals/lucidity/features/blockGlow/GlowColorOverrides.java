package ml.mypals.lucidity.features.blockGlow;

import ml.mypals.lucidity.selectiverendering.region.Region;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Flashback 关键帧临时改的发光颜色；按选区第一个范围的坐标找选区，与 GlowMyBlocks 旧回放里的写法相同。 */
public final class GlowColorOverrides {
	private static final Map<String, Integer> OVERRIDES = new ConcurrentHashMap<>();

	private GlowColorOverrides() {
	}

	public static String keyOf(Region region) {
		return region.areas().getFirst().toSource();
	}

	public static void set(String key, int rgb) {
		OVERRIDES.put(key, rgb & 0xFFFFFF);
	}

	public static void clearAll() {
		OVERRIDES.clear();
	}

	public static int colorOf(Region region) {
		if (!OVERRIDES.isEmpty()) {
			Integer override = OVERRIDES.get(keyOf(region));
			if (override != null) {
				return override;
			}
		}

		return region.color();
	}
}
