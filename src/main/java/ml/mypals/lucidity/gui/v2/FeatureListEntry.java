package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;

public final class FeatureListEntry extends ConfigOptionWrapper {
    public enum Kind { SECTION, FEATURE, SETTING }

    private final Kind kind;
    private final FeatureCategory category;
    private final FeatureEntry feature;
    private final int column;
    private final boolean open;

    private FeatureListEntry(Kind kind, FeatureCategory category, FeatureEntry feature, IConfigBase config, int column, boolean open) {
        super(config);
        this.kind = kind;
        this.category = category;
        this.feature = feature;
        this.column = column;
        this.open = open;
    }

    static FeatureListEntry section(FeatureCategory category) {
        return new FeatureListEntry(Kind.SECTION, category, null, null, 0, false);
    }

    static FeatureListEntry feature(FeatureEntry feature, boolean open) {
        return new FeatureListEntry(Kind.FEATURE, feature.category(), feature, feature.toggle(), 0, open);
    }

    static FeatureListEntry setting(FeatureEntry feature, IConfigBase config, int column) {
        return new FeatureListEntry(Kind.SETTING, feature.category(), feature, config, column, true);
    }

    public Kind kind() {
        return this.kind;
    }

    public FeatureCategory category() {
        return this.category;
    }

    public FeatureEntry feature() {
        return this.feature;
    }

    public int column() {
        return this.column;
    }

    public boolean open() {
        return this.open;
    }
}
