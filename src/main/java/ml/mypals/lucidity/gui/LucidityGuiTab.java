package ml.mypals.lucidity.gui;

import fi.dy.masa.malilib.util.StringUtils;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;

public enum LucidityGuiTab
{
    FEATURES                (MOD_ID + ".config_gui.features"),
    EXPLOSION_VISUALIZER    (MOD_ID + ".config_gui.explosion_visualizer"),
    SELECTIVE_RENDERING     (MOD_ID + ".config_gui.selective_rendering"),
    WORLD_EATER_HELPER      (MOD_ID + ".config_gui.world_eater_helper"),
    BLOCK_GLOW              (MOD_ID + ".config_gui.block_glow"),
    IMAGE_RENDERING         (MOD_ID + ".config_gui.image_rendering"),
    SHADER_BYPASS           (MOD_ID + ".config_gui.shader_bypass"),
    MULTI_SERVER_CHAT       (MOD_ID + ".config_gui.multi_server_chat"),
    OTHER                   (MOD_ID + ".config_gui.other");

    private final String translationKey;

    LucidityGuiTab(String translationKey)
    {
        this.translationKey = translationKey;
    }

    public String getDisplayName()
    {
        return StringUtils.translate(this.translationKey);
    }
}
