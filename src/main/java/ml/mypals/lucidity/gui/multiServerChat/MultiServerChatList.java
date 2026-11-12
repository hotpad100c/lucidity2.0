package ml.mypals.lucidity.gui.multiServerChat;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import net.minecraft.client.input.MouseButtonEvent;

public final class MultiServerChatList extends WidgetListConfigOptions {
    private final MultiServerChatPanel panel;

    public MultiServerChatList(int x, int y, int width, int height, int configWidth, GuiConfigsBase parent, MultiServerChatPanel panel) {
        super(x, y, width, height, configWidth, 0.f, false, parent);
        this.panel = panel;
    }

    @Override
    protected WidgetConfigOption createListEntryWidget(int x, int y, int listIndex, boolean isOdd, ConfigOptionWrapper entry) {
        if (entry.getConfig() instanceof ServerRowConfig) {
            return new WidgetServerRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                    this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
        }
        return super.createListEntryWidget(x, y, listIndex, isOdd, entry);
    }

    @Override
    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (super.onMouseClicked(click, doubleClick)) {
            return true;
        }
        if (click.x() >= this.posX && click.x() < this.posX + this.totalWidth && click.y() >= this.posY && click.y() < this.posY + this.totalHeight) {
            this.panel.select(null);
            return true;
        }
        return false;
    }
}
