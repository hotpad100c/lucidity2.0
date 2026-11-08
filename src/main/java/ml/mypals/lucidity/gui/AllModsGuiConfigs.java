package ml.mypals.lucidity.gui;

import ml.mypals.lucidity.LucidityModInfo;
import ml.mypals.lucidity.gui.v2.AllConfigList;
import ml.mypals.lucidity.gui.v2.ConfigSidebar;
import ml.mypals.lucidity.gui.v2.FeatureConfigList;
import ml.mypals.lucidity.gui.v2.MalilibMods;

import java.util.List;

public class AllModsGuiConfigs extends LucidityGuiConfigs {
    private MalilibMods mods;
    private List<ConfigSidebar.Item> items;

    public AllModsGuiConfigs() {
        super(10, 30, MalilibMods.ALL_ID, null, LucidityModInfo.MOD_ID + ".title.all_configs");
    }

    public MalilibMods mods() {
        if (this.mods == null) {
            this.mods = new MalilibMods();
            this.items = ConfigSidebar.allModsItems(this.mods);
        }
        return this.mods;
    }

    @Override
    protected LucidityGuiTab view() {
        return LucidityGuiTab.FEATURES;
    }

    @Override
    protected List<ConfigSidebar.Item> sidebarItems() {
        this.mods();
        return this.items;
    }

    @Override
    protected FeatureConfigList createFeatureList(int listX, int listY) {
        return new AllConfigList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this, this.mods());
    }

    @Override
    protected void onSettingsChanged() {
        this.mods().saveChanged();
    }

    @Override
    public void removed() {
        super.removed();
        this.mods().saveChanged();
    }
}
