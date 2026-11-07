package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.IConfigBase;
import ml.mypals.lucidity.config.FeatureToggle;

import java.util.List;

public record FeatureEntry(FeatureToggle toggle, FeatureCategory category, List<IConfigBase> settings) {
}
