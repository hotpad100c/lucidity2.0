package ml.mypals.lucidity.hotkeys;

import ml.mypals.lucidity.selectiverendering.compat.Platform;
import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.hotkeys.IHotkeyCallback;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import ml.mypals.lucidity.config.ImageRendererConfigs;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.features.imageRender.ImageRenderManager;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.gui.LucidityGuiConfigs;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;

public class HotkeyCallbacks {
    public static void init ()
    {
        Callbacks callback = new Callbacks();
        LucidityConfigs.Other.EXPORTABLE_LIST.setValueChangeCallback(bl ->{Screen screen = Platform.screen(Minecraft.getInstance());if (screen instanceof GuiBase guiBase) {guiBase.initGui();}});
        LucidityConfigs.Generic.OPEN_CONFIG_GUI.getKeybind().setCallback(callback);
        LucidityConfigs.Generic.UNDO_REDO_UNDO.getKeybind().setCallback((action, key) -> UndoRedoManager.undo());
        LucidityConfigs.Generic.UNDO_REDO_REDO.getKeybind().setCallback((action, key) -> UndoRedoManager.redo());
        LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.setValueChangeCallback(configStringList -> WorldEaterHelperManager.refresh());
        LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_HEIGHT.setValueChangeCallback(configFloat -> WorldEaterHelperManager.refresh());
        FeatureToggle.FLUID_TRANSPARENCY_OVERRIDE.setValueChangeCallback(iConfigBoolean -> Platform.rebuildAll());
        LucidityConfigs.Generic.FLUID_TRANSPARENCY.setValueChangeCallback(configFloat -> {
            if (FeatureToggle.FLUID_TRANSPARENCY_OVERRIDE.getBooleanValue()) {
                Platform.rebuildAll();
            }
        });
        FeatureToggle.WORLD_EATER_MINE_HELPER.setValueChangeCallback(iConfigBoolean -> WorldEaterHelperManager.refresh());
        FeatureToggle.FLUID_SOURCE_HIGHLIGHT.setValueChangeCallback(iConfigBoolean -> Platform.rebuildAll());
        FeatureToggle.BLOCK_NO_RANDOM_OFFSET.setValueChangeCallback(iConfigBoolean -> Platform.rebuildAll());
        FeatureToggle.BETTER_BARRIER.setValueChangeCallback(iConfigBoolean -> Platform.rebuildAll());
        FeatureToggle.BETTER_STRUCTURE_VOID.setValueChangeCallback(iConfigBoolean -> Platform.rebuildAll());
        FeatureToggle.BETTER_LIGHT.setValueChangeCallback(iConfigBoolean -> Platform.rebuildAll());
        FeatureToggle.FORCE_RENDER_TECHNICAL_BLOCKS.setValueChangeCallback(iConfigBoolean -> Platform.rebuildAll());
        ImageRendererConfigs.IMAGES.setValueChangeCallback(configStringList -> ImageRenderManager.prepareImages());
    }
    public static class Callbacks implements IHotkeyCallback {
        @Override
        public boolean onKeyAction(KeyAction action, IKeybind key) {
            Minecraft mc = Minecraft.getInstance();

            if (mc.player == null) {
                return false;
            }

            if (key == LucidityConfigs.Generic.OPEN_CONFIG_GUI.getKeybind()) {
                GuiBase.openGui(new LucidityGuiConfigs());
            }
            return true;
        }
    }
}
