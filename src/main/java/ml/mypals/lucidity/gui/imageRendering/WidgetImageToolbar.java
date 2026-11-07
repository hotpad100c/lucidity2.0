package ml.mypals.lucidity.gui.imageRendering;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.util.StringUtils;

final class WidgetImageToolbar extends WidgetConfigOption {
    private static final int GAP = 2;
    private static final int PADDING = 8;

    WidgetImageToolbar(int x, int y, int width, int height, int labelWidth, int configWidth,
                       ConfigOptionWrapper wrapper, int listIndex, IKeybindConfigGui host,
                       WidgetListConfigOptionsBase<?, ?> parent) {
        super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
    }

    @Override
    protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
        if (!(config instanceof ImageToolbarConfig toolbar)) return;

        ImageRenderingPanel panel = toolbar.panel();
        String urlLabel = ImageRenderingPanel.text("add_url");
        String exportLabel = StringUtils.translate("lucidity.config.selective_rendering.export");
        String importLabel = StringUtils.translate("lucidity.config.selective_rendering.import");

        int right = x + this.width;
        int importWidth = this.getStringWidth(importLabel) + PADDING;
        int exportWidth = this.getStringWidth(exportLabel) + PADDING;
        int urlWidth = this.getStringWidth(urlLabel) + PADDING;
        int importX = right - importWidth;
        int exportX = importX - GAP - exportWidth;
        int urlX = exportX - GAP - urlWidth;

        this.addButton(new ButtonGeneric(x, y + 1, urlX - GAP - x, 20, ImageRenderingPanel.text("add_file")),
                (button, mouseButton) -> panel.addFromFile());
        this.addButton(new ButtonGeneric(urlX, y + 1, urlWidth, 20, urlLabel),
                (button, mouseButton) -> panel.addFromUrl());
        this.addButton(new ButtonGeneric(exportX, y + 1, exportWidth, 20, exportLabel),
                (button, mouseButton) -> panel.exportToClipboard());
        this.addButton(new ButtonGeneric(importX, y + 1, importWidth, 20, importLabel),
                (button, mouseButton) -> panel.importFromClipboard());
    }
}
