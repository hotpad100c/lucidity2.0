package ml.mypals.lucidity.features.blockGlow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import ml.mypals.lucidity.selectiverendering.SelectiveRendering;
import ml.mypals.lucidity.selectiverendering.matchingrule.BlockMatchRule;
import ml.mypals.lucidity.selectiverendering.region.Area;
import ml.mypals.lucidity.selectiverendering.region.Region;
import ml.mypals.lucidity.selectiverendering.region.RegionOptions;
import ml.mypals.lucidity.selectiverendering.region.RegionStore;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

public final class BlockGlow {
	public static final Logger LOGGER = LoggerFactory.getLogger("lucidity/block_glow");
	public static final String DEFAULT_WAND = "minecraft:blaze_rod";
	public static final int DEFAULT_COLOR = 0xFFFFFF;
	private static final String FILE_NAME = "lucidity_block_glow.json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static final Object LOCK = new Object();
	public static final RegionStore STORE = new Store();

	private static volatile GlowMode mode = GlowMode.OFF;
	private static volatile Rules rules = new Rules(GlowMode.OFF, List.of());
	private static volatile List<String> ruleSources = List.of();
	private static volatile String wand = DEFAULT_WAND;
	private static volatile Item wandItem = Items.BLAZE_ROD;
	private static volatile int defaultColor = DEFAULT_COLOR;
	private static volatile boolean spectatorSelect = true;
	private static volatile boolean showProgress = true;
	private static volatile List<Region> published = List.of();

	private BlockGlow() {
	}

	public record Rules(GlowMode mode, List<BlockMatchRule> global) {
		public boolean glows(BlockState state, Region region) {
			if (mode == GlowMode.OFF) {
				return false;
			}

			if (!mode.usesList()) {
				return true;
			}

			return mode.glows(listed(state, region));
		}

		private boolean listed(BlockState state, Region region) {
			for (BlockMatchRule rule : global) {
				if (rule.matches(state)) {
					return true;
				}
			}

			for (BlockMatchRule rule : region.options().rules()) {
				if (rule.matches(state)) {
					return true;
				}
			}

			return false;
		}
	}

	static final class Settings {
		String mode;
		List<String> rules;
		String wand;
		Integer defaultColor;
		Boolean spectatorSelect;
		Boolean showProgress;
		List<String> regions;
		int[] corner1;
		int[] corner2;
	}

	public static void init() {
		RegionStore.register(STORE);
		load();
		GlowConfigs.init();
		FlashbackCompat.init();
	}

	public static GlowMode mode() {
		return mode;
	}

	public static Rules rules() {
		return rules;
	}

	public static List<String> ruleSources() {
		return ruleSources;
	}

	public static String wand() {
		return wand;
	}

	public static int defaultColor() {
		return defaultColor;
	}

	public static boolean spectatorSelect() {
		return spectatorSelect;
	}

	public static boolean showProgress() {
		return showProgress;
	}

	public static void setMode(GlowMode value) {
		if (value == null || value == mode) {
			return;
		}

		mode = value;
		refreshRules();
		save();
		GlowMeshes.requestFullRebuild();
	}

	public static void setRuleSources(List<String> sources) {
		List<String> cleaned = new ArrayList<>(new LinkedHashSet<>(sources.stream().map(String::trim).filter(source -> !source.isEmpty()).toList()));
		if (cleaned.equals(ruleSources)) {
			return;
		}

		ruleSources = List.copyOf(cleaned);
		refreshRules();
		save();
		GlowMeshes.requestFullRebuild();
		GlowConfigs.syncRules();
	}

	public static void setWand(String value) {
		String trimmed = value == null || value.isBlank() ? DEFAULT_WAND : value.trim();
		if (trimmed.equals(wand)) {
			return;
		}

		wand = trimmed;
		wandItem = resolve(trimmed);
		save();
	}

	public static void setDefaultColor(int value) {
		defaultColor = value & 0xFFFFFF;
		save();
	}

	public static void setSpectatorSelect(boolean value) {
		spectatorSelect = value;
		save();
	}

	public static void setShowProgress(boolean value) {
		showProgress = value;
		save();
	}

	public static void setRegionColor(Region region, int color) {
		Region current = STORE.find(region.id());
		if (current != null) {
			STORE.editor.updateRegion(current, current.withColor(color));
		}
	}

	private static void refreshRules() {
		List<BlockMatchRule> parsed = new ArrayList<>();

		for (String source : ruleSources) {
			BlockMatchRule rule = BlockMatchRule.parse(source);
			if (rule != null) {
				parsed.add(rule);
			}
		}

		rules = new Rules(mode, List.copyOf(parsed));
	}

	private static Item resolve(String source) {
		Identifier id = Identifier.tryParse(source);
		return id == null ? Items.BLAZE_ROD : BuiltInRegistries.ITEM.getOptional(id).orElse(Items.BLAZE_ROD);
	}

	static boolean isWandHeld() {
		Player player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}

		if (spectatorSelect && player.isSpectator() && mode != GlowMode.OFF) {
			return true;
		}

		Item item = wandItem;
		return player.getMainHandItem().is(item) || player.getOffhandItem().is(item);
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	private static void load() {
		Settings settings = null;
		Path path = path();

		if (Files.isRegularFile(path)) {
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				settings = GSON.fromJson(reader, Settings.class);
			}
			catch (Exception e) {
				LOGGER.error("Could not read {}", FILE_NAME, e);
			}
		}
		else {
			settings = LegacyImport.read();
		}

		apply(settings == null ? new Settings() : settings);

		if (!Files.isRegularFile(path) && settings != null) {
			save();
		}
	}

	private static void apply(Settings settings) {
		mode = GlowMode.parse(settings.mode);
		ruleSources = settings.rules == null ? List.of() : List.copyOf(settings.rules);
		wand = settings.wand == null || settings.wand.isBlank() ? DEFAULT_WAND : settings.wand.trim();
		wandItem = resolve(wand);
		defaultColor = settings.defaultColor == null ? DEFAULT_COLOR : settings.defaultColor & 0xFFFFFF;
		spectatorSelect = settings.spectatorSelect == null || settings.spectatorSelect;
		showProgress = settings.showProgress == null || settings.showProgress;
		refreshRules();

		synchronized (LOCK) {
			STORE.regions.clear();

			if (settings.regions != null) {
				for (String source : settings.regions) {
					Region region = Region.parse(source);
					if (region != null) {
						STORE.regions.add(region);
					}
				}
			}

			STORE.corner1 = toPos(settings.corner1);
			STORE.corner2 = toPos(settings.corner2);
			STORE.selectedCorner = STORE.corner2 != null ? 1 : STORE.corner1 != null ? 0 : -1;
			published = List.copyOf(STORE.regions);
			STORE.history.reset();
		}

		GlowMeshes.requestFullRebuild();
	}

	static void save() {
		Settings settings = new Settings();
		settings.mode = mode.name();
		settings.rules = new ArrayList<>(ruleSources);
		settings.wand = wand;
		settings.defaultColor = defaultColor;
		settings.spectatorSelect = spectatorSelect;
		settings.showProgress = showProgress;
		settings.regions = published.stream().map(Region::toSource).toList();
		settings.corner1 = toArray(STORE.corner1);
		settings.corner2 = toArray(STORE.corner2);

		try {
			Path path = path();
			Files.createDirectories(path.getParent());

			try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				GSON.toJson(settings, writer);
			}
		}
		catch (IOException e) {
			LOGGER.error("Could not write {}", FILE_NAME, e);
		}
	}

	private static BlockPos toPos(int[] values) {
		return values == null || values.length != 3 ? null : new BlockPos(values[0], values[1], values[2]);
	}

	private static int[] toArray(BlockPos pos) {
		return pos == null ? null : new int[]{pos.getX(), pos.getY(), pos.getZ()};
	}

	private static final class Store extends RegionStore {
		private Store() {
			super(LOCK);
		}

		@Override
		public List<Region> published() {
			return published;
		}

		@Override
		public boolean isWandHeld() {
			return BlockGlow.isWandHeld();
		}

		@Override
		public void commit() {
			published = List.copyOf(regions);
			save();
		}

		@Override
		protected void changed(List<Area> touched, List<Area> retired, boolean fullRebuild) {
			GlowMeshes.requestFullRebuild();
		}

		@Override
		public Region newRegion(List<Area> areas) {
			return new Region(UUID.randomUUID(), defaultColor, areas, RegionOptions.DEFAULT);
		}

		@Override
		public Component modeName() {
			return Component.translatable(SelectiveRendering.MOD_ID + ".glow.hud.mode", mode.display().displayName());
		}

		@Override
		public String modeIcon() {
			return mode.display().icon();
		}

		@Override
		public void cycleMode(int direction) {
			setMode(mode.cycle(direction));
			GlowConfigs.syncMode();
		}

		@Override
		public boolean toggleGlobalRule(String source) {
			List<String> next = new ArrayList<>(ruleSources);
			boolean removed = next.removeIf(entry -> entry.equalsIgnoreCase(source));

			if (!removed) {
				next.add(source);
			}

			setRuleSources(next);
			return !removed;
		}

		@Override
		public boolean hasEntityLists() {
			return false;
		}
	}
}
