package ml.mypals.lucidity.selectiverendering.config.entrypoint;

import ml.mypals.lucidity.gui.LucidityGuiConfigs;
import ml.mypals.lucidity.gui.LucidityGuiTab;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** 提供配置界面的打开入口和按键显示名；配置已经并进 Lucidity 自己的界面，这里只负责跳到那边的对应标签。 */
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
