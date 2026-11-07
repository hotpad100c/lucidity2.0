package ml.mypals.lucidity.gui.imageRendering;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.ImageRendererConfigs;

public final class ImageRenderingList extends WidgetListConfigOptions {
    public static final int MIN_CONFIG_WIDTH = 116;

    public ImageRenderingList(int x, int y, int width, int height, int configWidth, GuiConfigsBase parent) {
        super(x, y, width, height, configWidth, 0.f, true, parent);
    }

    public static int minimumWidth(GuiBase screen) {
        int labelWidth = Math.max(
                screen.getStringWidth(ImageRendererConfigs.IMAGER_RENDERING.getConfigGuiDisplayName()),
                screen.getStringWidth(ImageRendererConfigs.PIXELS_PER_BLOCK.getConfigGuiDisplayName()));
        int resetWidth = screen.getStringWidth(StringUtils.translate("malilib.gui.button.reset.caps")) + 10;
        int rows = labelWidth + 10 + MIN_CONFIG_WIDTH + 2 + resetWidth;
        return Math.max(rows, WidgetImageToolbar.minimumWidth(screen)) + 14;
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
