package ml.mypals.lucidity.gui.v2;

import ml.mypals.lucidity.config.FeatureToggle;

import java.util.EnumSet;
import java.util.Set;

public final class FeatureListState {
    static final Set<FeatureToggle> EXPANDED = EnumSet.noneOf(FeatureToggle.class);
    static String filter = "";
    static int scroll;

    private FeatureListState() {
    }

    public static String filter() {
        return filter;
    }

    public static void setFilter(String text) {
        filter = text == null ? "" : text;
    }

    public static boolean isExpanded(FeatureToggle toggle) {
        return EXPANDED.contains(toggle);
    }

    public static void toggleExpanded(FeatureToggle toggle) {
        if (!EXPANDED.remove(toggle)) {
            EXPANDED.add(toggle);
        }
    }
}
