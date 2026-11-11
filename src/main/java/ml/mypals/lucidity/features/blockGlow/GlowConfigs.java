package ml.mypals.lucidity.features.blockGlow;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigColor;
import fi.dy.masa.malilib.config.options.ConfigOptionList;
import fi.dy.masa.malilib.config.options.ConfigString;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.selectiverendering.SelectiveRendering;
import ml.mypals.lucidity.selectiverendering.config.region.RegionHandle;
import ml.mypals.lucidity.selectiverendering.config.region.RegionRowConfig;
import ml.mypals.lucidity.selectiverendering.config.suggest.SuggestKind;
import ml.mypals.lucidity.selectiverendering.config.suggest.SuggestingStringList;
import ml.mypals.lucidity.selectiverendering.region.Region;

import java.util.ArrayList;
import java.util.List;

public final class GlowConfigs {
	public static final String KEY = SelectiveRendering.MOD_ID + ".glow.config";

	public static final ConfigOptionList MODE = new ConfigOptionList("mode", GlowMode.OFF).apply(KEY);
	public static final SuggestingStringList RULES = new SuggestingStringList("rules", SuggestKind.BLOCK).apply(KEY);
	public static final ConfigString WAND = new ConfigString("wand", BlockGlow.DEFAULT_WAND).apply(KEY);
	public static final ConfigColor DEFAULT_COLOR = new ConfigColor("default_color", "#FFFFFFFF").apply(KEY);
	public static final ConfigBoolean SPECTATOR_SELECT = new ConfigBoolean("spectator_select", true).apply(KEY);
	public static final ConfigBoolean SHOW_PROGRESS = new ConfigBoolean("show_progress", true).apply(KEY);

	public static final List<IConfigBase> OPTIONS = List.of(MODE, RULES, WAND, DEFAULT_COLOR, SPECTATOR_SELECT, SHOW_PROGRESS);

	private static boolean syncing;

	private GlowConfigs() {
	}

	static void init() {
		MODE.setValueChangeCallback(config -> write(() -> BlockGlow.setMode((GlowMode) config.getOptionListValue())));
		RULES.setValueChangeCallback(config -> write(() -> BlockGlow.setRuleSources(config.getStrings())));
		WAND.setValueChangeCallback(config -> write(() -> BlockGlow.setWand(config.getStringValue())));
		DEFAULT_COLOR.setValueChangeCallback(config -> write(() -> BlockGlow.setDefaultColor(config.getIntegerValue())));
		SPECTATOR_SELECT.setValueChangeCallback(config -> write(() -> BlockGlow.setSpectatorSelect(config.getBooleanValue())));
		SHOW_PROGRESS.setValueChangeCallback(config -> write(() -> BlockGlow.setShowProgress(config.getBooleanValue())));
		sync();
	}

	static void syncMode() {
		sync(() -> MODE.setOptionListValue(BlockGlow.mode()));
	}

	static void syncRules() {
		sync(() -> RULES.setStrings(BlockGlow.ruleSources()));
	}

	private static void sync() {
		sync(() -> {
			MODE.setOptionListValue(BlockGlow.mode());
			RULES.setStrings(BlockGlow.ruleSources());
			WAND.setValueFromString(BlockGlow.wand());
			DEFAULT_COLOR.setIntegerValue(0xFF000000 | BlockGlow.defaultColor());
			SPECTATOR_SELECT.setBooleanValue(BlockGlow.spectatorSelect());
			SHOW_PROGRESS.setBooleanValue(BlockGlow.showProgress());
		});
	}

	private static void sync(Runnable apply) {
		syncing = true;
		try {
			apply.run();
		}
		finally {
			syncing = false;
		}
	}

	private static void write(Runnable apply) {
		if (!syncing) {
			apply.run();
		}
	}

	public static List<ConfigOptionWrapper> buildConfigList() {
		List<ConfigOptionWrapper> configs = new ArrayList<>(ConfigOptionWrapper.createFor(OPTIONS));
		configs.add(new ConfigOptionWrapper(StringUtils.translate(KEY + ".regions_heading")));

		int index = 1;
		for (Region region : BlockGlow.STORE.published()) {
			configs.add(new ConfigOptionWrapper(new RegionRowConfig(BlockGlow.STORE, GlowConfigs::regionRows, region, index++)));
		}

		return configs;
	}

	private static List<ConfigOptionWrapper> regionRows(RegionHandle handle) {
		Region region = handle.region();

		ConfigColor color = new ConfigColor("region_color", "#FFFFFFFF").apply(KEY);
		color.setIntegerValue(0xFF000000 | region.color());
		color.setValueChangeCallback(config -> BlockGlow.setRegionColor(handle.region(), config.getIntegerValue()));

		SuggestingStringList rules = new SuggestingStringList("region_rules", SuggestKind.BLOCK).apply(KEY);
		rules.setStrings(region.options().ruleSources());
		rules.setValueChangeCallback(config -> handle.update(options -> options.withRuleSources(config.getStrings())));

		return ConfigOptionWrapper.createFor(List.of(color, rules));
	}
}
