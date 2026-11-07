package ml.mypals.lucidity.gui.imageRendering;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;

public final class ImageRenderingList extends WidgetListConfigOptions {
    public ImageRenderingList(int x, int y, int width, int height, int configWidth, GuiConfigsBase parent) {
        super(x, y, width, height, configWidth, 0.f, true, parent);
    }

    public void releaseFieldFocus() {
        this.clearTextFieldFocus();
    }

    @Override
    protected WidgetConfigOption createListEntryWidget(int x, int y, int listIndex, boolean isOdd, ConfigOptionWrapper entry) {
        if (entry.getConfig() instanceof ImageToolbarConfig) {
            return new WidgetImageToolbar(x, y, this.browserEntryWidth, this.browserEntryHeight,
                    this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
        }
        if (entry.getConfig() instanceof ImageRowConfig) {
            return new WidgetImageRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                    this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
        }
        return super.createListEntryWidget(x, y, listIndex, isOdd, entry);
    }
}
