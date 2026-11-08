package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class AllConfigList extends FeatureConfigList {
    private static int scroll;

    private final MalilibMods mods;

    public AllConfigList(int x, int y, int width, int height, GuiConfigsBase parent, MalilibMods mods) {
        super(x, y, width, height, parent);
        this.mods = mods;
    }

    @Override
    protected int savedScroll() {
        return scroll;
    }

    @Override
    protected void saveScroll(int value) {
        scroll = value;
    }

    @Override
    protected Collection<ConfigOptionWrapper> getAllEntries() {
        String filter = filter();
        List<ConfigOptionWrapper> entries = new ArrayList<>();

        for (MalilibMods.Mod mod : this.mods.mods()) {
            List<ConfigOptionWrapper> rows = new ArrayList<>();
            boolean modMatches = !filter.isEmpty() && matches(filter, List.of(mod.id(), mod.name()));
            for (FeatureCategory category : mod.features()) {
                this.addFeatures(rows, category, filter);
            }
            for (MalilibMods.Category category : mod.categories()) {
                boolean all = modMatches || !filter.isEmpty() && matches(filter, List.of(category.label()));
                this.addConfigs(rows, category, category.label(), category.configs(), filter, all);
            }
            if (!rows.isEmpty() || filter.isEmpty()) {
                entries.add(FeatureListEntry.mod(mod));
                entries.addAll(rows);
            }
        }

        return entries;
    }
}
