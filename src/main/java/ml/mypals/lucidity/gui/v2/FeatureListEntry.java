package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;

public final class FeatureListEntry extends ConfigOptionWrapper {
    public enum Kind { MOD, SECTION, FEATURE, SETTING }

    private final Kind kind;
    private final Object section;
    private final String label;
    private final FeatureEntry feature;
    private final MalilibMods.Mod mod;
    private final int column;
    private final boolean open;

    private FeatureListEntry(Kind kind, Object section, String label, FeatureEntry feature, MalilibMods.Mod mod,
                             IConfigBase config, int column, boolean open) {
        super(config);
        this.kind = kind;
        this.section = section;
        this.label = label;
        this.feature = feature;
        this.mod = mod;
        this.column = column;
        this.open = open;
    }

    static FeatureListEntry mod(MalilibMods.Mod mod) {
        return new FeatureListEntry(Kind.MOD, null, mod.name(), null, mod, null, 0, false);
    }

    static FeatureListEntry section(Object section, String label) {
        return new FeatureListEntry(Kind.SECTION, section, label, null, null, null, 0, false);
    }

    static FeatureListEntry feature(FeatureEntry feature, boolean open) {
        return new FeatureListEntry(Kind.FEATURE, feature.category(), null, feature, null, feature.toggle(), 0, open);
    }

    static FeatureListEntry setting(FeatureEntry feature, IConfigBase config, int column) {
        return new FeatureListEntry(Kind.SETTING, feature.category(), null, feature, null, config, column, true);
    }

    static FeatureListEntry config(Object section, IConfigBase config, int column) {
        return new FeatureListEntry(Kind.SETTING, section, null, null, null, config, column, false);
    }

    public Kind kind() {
        return this.kind;
    }

    public Object section() {
        return this.section;
    }

    public String label() {
        return this.label;
    }

    public FeatureEntry feature() {
        return this.feature;
    }

    public MalilibMods.Mod mod() {
        return this.mod;
    }

    public int column() {
        return this.column;
    }

    public boolean open() {
        return this.open;
    }
}
