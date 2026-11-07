package ml.mypals.lucidity.selectiverendering.config.entrypoint;

import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.gui.LucidityGuiConfigs;
import ml.mypals.lucidity.gui.LucidityGuiTab;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ModConfigScreen {
	private ModConfigScreen() {
	}

	public static void open(Minecraft minecraft) {
		Platform.setScreen(minecraft, create(Platform.screen(minecraft)));
	}

	public static LucidityGuiConfigs create(Screen parent) {
		ModConfigs.syncFromManager();
		LucidityGuiConfigs.tab = LucidityGuiTab.SELECTIVE_RENDERING;
		LucidityGuiConfigs gui = new LucidityGuiConfigs();
		gui.setParent(parent);
		return gui;
	}

	public static boolean sharesMainHotkey() {
		return ModConfigs.OPEN_CONFIG_GUI.getKeybind().getKeys().equals(LucidityConfigs.Generic.OPEN_CONFIG_GUI.getKeybind().getKeys());
	}

	public static String configKeyName() {
		String keys = ModConfigs.OPEN_CONFIG_GUI.getKeybind().getKeysDisplayString();
		return keys == null || keys.isBlank() ? null : keys;
	}

	public static String recordKeyName() {
		String keys = ModConfigs.RECORD_KEY.getKeybind().getKeysDisplayString();
		return keys == null || keys.isBlank() ? null : keys;
	}

	public static void register() {
		ModConfigs.init();
	}
}
