package ml.mypals.lucidity.features.shaderBypass;

import fi.dy.masa.malilib.config.options.ConfigBoolean;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Arrays;
import java.util.List;

public enum BypassTarget {
    LUCIDITY("lucidity", "Lucidity", "LU", 0xFF8CE68C, "ml.mypals.lucidity."),
    RYANS_RENDERING_KIT("ryansrenderingkit", "Ryan's Rendering Kit", "RK", 0xFFE0A15B, "ml.mypals.ryansrenderingkit."),
    MINIHUD("minihud", "MiniHUD", "MH", 0xFF68C6A3, "fi.dy.masa.minihud."),
    TWEAKEROO("tweakeroo", "Tweakeroo", "TW", 0xFFE4AD61, "fi.dy.masa.tweakeroo."),
    LITEMATICA("litematica", "Litematica", "LM", 0xFF79B9EA, "fi.dy.masa.litematica."),
    TWEAKERMORE("tweakermore", "TweakerMore", "TM", 0xFFBD9BE8, "me.fallenbreath.tweakermore."),
    //? if <=26.2 {
    MASAGADGET("masa_gadget_mod", "MasaGadget", "MG", 0xFF7DADD9, "com.plusls.MasaGadget."),
    //?}
    WORLDEDIT_CUI("worldeditcui", "WorldEdit CUI", "WE", 0xFFEBBC5D, "org.enginehub.worldeditcui."),
    CARPET("carpet", "Carpet", "CP", 0xFFD77870, "carpet."),
    MALILIB("malilib", "MaLiLib", "ML", 0xFF9CC68A, "fi.dy.masa.malilib."),
    MINECRAFT("minecraft", "Minecraft", "MC", 0xFF8BBC76, "net.minecraft.");

    public static final List<ConfigBoolean> CONFIGS = Arrays.stream(values()).map(BypassTarget::config).toList();

    private final String id;
    private final String displayName;
    private final String initials;
    private final int color;
    private final String rendererPackage;
    private final ConfigBoolean config;

    BypassTarget(String id, String displayName, String initials, int color, String rendererPackage) {
        this.id = id;
        this.displayName = displayName;
        this.initials = initials;
        this.color = color;
        this.rendererPackage = rendererPackage;
        this.config = new ConfigBoolean(id, true).apply("lucidity.config.shader_bypass");
    }

    public String id() {
        return this.id;
    }

    public String displayName() {
        return this.displayName;
    }

    public String initials() {
        return this.initials;
    }

    public int color() {
        return this.color;
    }

    public ConfigBoolean config() {
        return this.config;
    }

    public boolean installed() {
        return FabricLoader.getInstance().isModLoaded(this.id);
    }

    public boolean enabled() {
        return this.config.getBooleanValue();
    }

    public static BypassTarget forRenderer(Object renderer) {
        String className = renderer.getClass().getName();
        for (BypassTarget target : values()) {
            if (className.startsWith(target.rendererPackage)) return target;
        }
        return MALILIB;
    }
}
