package ml.mypals.lucidity.features.blockGlow;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import ml.mypals.lucidity.selectiverendering.region.Area;
import ml.mypals.lucidity.selectiverendering.region.Region;
import ml.mypals.lucidity.selectiverendering.region.RegionOptions;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class LegacyImport {
	private static final String FILE_NAME = "GlowMyBlocksConfig.json5";

	private LegacyImport() {
	}

	static BlockGlow.Settings read() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
		if (!Files.isRegularFile(path)) {
			return null;
		}

		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			JsonReader json = new JsonReader(reader);
			json.setStrictness(Strictness.LENIENT);
			JsonElement root = JsonParser.parseReader(json);
			if (!root.isJsonObject()) {
				return null;
			}

			BlockGlow.Settings settings = convert(root.getAsJsonObject());
			BlockGlow.LOGGER.info("Imported {} area(s) from {}", settings.regions.size(), FILE_NAME);
			return settings;
		}
		catch (Exception e) {
			BlockGlow.LOGGER.warn("Could not import {}", FILE_NAME, e);
			return null;
		}
	}

	private static BlockGlow.Settings convert(JsonObject root) {
		BlockGlow.Settings settings = new BlockGlow.Settings();

		int mode = root.has("glowBlockMode") ? root.get("glowBlockMode").getAsInt() : 0;
		GlowMode[] modes = GlowMode.values();
		settings.mode = modes[Math.clamp(mode, 0, modes.length - 1)].name();
		settings.rules = strings(root.get("selectedBlockTypes"));
		settings.wand = root.has("wand") ? root.get("wand").getAsString() : null;
		settings.spectatorSelect = root.has("selectInSpectator") ? root.get("selectInSpectator").getAsBoolean() : null;
		settings.defaultColor = root.has("areaColor") ? color(root.get("areaColor")) : null;

		List<String> regions = new ArrayList<>();
		for (String source : strings(root.get("selectedAreasSaved"))) {
			Region region = area(source);
			if (region != null) {
				regions.add(region.toSource());
			}
		}

		settings.regions = regions;
		return settings;
	}

	private static Region area(String source) {
		String[] parts = source.trim().split(":");
		if (parts.length < 2) {
			return null;
		}

		Area area = Area.parse(parts[0] + ":" + parts[1]);
		if (area == null) {
			return null;
		}

		int color = BlockGlow.DEFAULT_COLOR;
		if (parts.length > 2) {
			try {
				color = Integer.parseInt(parts[2].trim());
			}
			catch (NumberFormatException ignored) {
			}
		}

		return new Region(UUID.randomUUID(), color, List.of(area), RegionOptions.DEFAULT);
	}

	private static Integer color(JsonElement element) {
		try {
			if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
				return element.getAsInt() & 0xFFFFFF;
			}

			String text = element.getAsString().trim();
			if (text.startsWith("#")) {
				text = text.substring(1);
			}

			return (int) (Long.parseLong(text, 16) & 0xFFFFFF);
		}
		catch (Exception e) {
			return null;
		}
	}

	private static List<String> strings(JsonElement element) {
		List<String> values = new ArrayList<>();

		if (element instanceof JsonArray array) {
			for (JsonElement entry : array) {
				if (entry.isJsonPrimitive()) {
					values.add(entry.getAsString());
				}
			}
		}

		return values;
	}
}
