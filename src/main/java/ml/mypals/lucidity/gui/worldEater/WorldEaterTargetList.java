package ml.mypals.lucidity.gui.worldEater;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;

public final class WorldEaterTargetList extends WidgetListConfigOptions {
    public WorldEaterTargetList(int x, int y, int width, int height, int configWidth, GuiConfigsBase parent) {
        super(x, y, width, height, configWidth, 0.f, false, parent);
    }

    public int[] removeCenter(int index) {
        WidgetTargetRow row = this.row(index);
        return row == null ? null : row.removeCenter();
    }

    public int[] fieldCenter(int index) {
        WidgetTargetRow row = this.row(index);
        return row == null ? null : row.fieldCenter();
    }

    private WidgetTargetRow row(int index) {
        for (WidgetConfigOption widget : this.listWidgets) {
            if (widget instanceof WidgetTargetRow row && row.row().index() == index) {
                return row;
            }
        }
        return null;
    }

    @Override
    protected WidgetConfigOption createListEntryWidget(int x, int y, int listIndex, boolean isOdd, ConfigOptionWrapper entry) {
        if (entry.getConfig() instanceof TargetRowConfig) {
            return new WidgetTargetRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                    this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
        }
        if (entry.getConfig() instanceof TargetToolbarConfig) {
            return new WidgetTargetToolbar(x, y, this.browserEntryWidth, this.browserEntryHeight,
                    this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
        }
        return super.createListEntryWidget(x, y, listIndex, isOdd, entry);
    }
}
