package ml.mypals.lucidity.gui.multiServerChat;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;

public final class MultiServerChatList extends WidgetListConfigOptions {
    public MultiServerChatList(int x, int y, int width, int height, int configWidth, GuiConfigsBase parent) {
        super(x, y, width, height, configWidth, 0.f, false, parent);
    }

    @Override
    protected WidgetConfigOption createListEntryWidget(int x, int y, int listIndex, boolean isOdd, ConfigOptionWrapper entry) {
        if (entry.getConfig() instanceof ServerRowConfig) {
            return new WidgetServerRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                    this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
        }
        return super.createListEntryWidget(x, y, listIndex, isOdd, entry);
    }
}
