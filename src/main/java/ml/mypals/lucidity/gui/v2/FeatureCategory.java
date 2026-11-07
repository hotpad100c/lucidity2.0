package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.util.StringUtils;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;

public enum FeatureCategory {
    ENTITIES("entities"),
    BOSSES("bosses"),
    REDSTONE("redstone"),
    BLOCKS("blocks"),
    NAVIGATION("navigation"),
    INTERFACE("interface"),
    UNSORTED("unsorted");

    private final String translationKey;

    FeatureCategory(String id) {
        this.translationKey = MOD_ID + ".config_gui.category." + id;
    }

    public String getDisplayName() {
        return StringUtils.translate(this.translationKey);
    }
}
