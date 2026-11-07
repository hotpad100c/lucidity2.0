package ml.mypals.lucidity.gui.imageRendering;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiBase;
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

    private static String exportLabel() {
        return StringUtils.translate("lucidity.config.selective_rendering.export");
    }

    private static String importLabel() {
        return StringUtils.translate("lucidity.config.selective_rendering.import");
    }

    static int minimumWidth(GuiBase screen) {
        int width = 3 * GAP;
        for (String label : new String[]{ImageRenderingPanel.text("add_file"), ImageRenderingPanel.text("add_url"), exportLabel(), importLabel()}) {
            width += screen.getStringWidth(label) + PADDING;
        }
        return width;
    }

    @Override
    protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
        if (!(config instanceof ImageToolbarConfig toolbar)) return;

        ImageRenderingPanel panel = toolbar.panel();
        String urlLabel = ImageRenderingPanel.text("add_url");
        String exportLabel = exportLabel();
        String importLabel = importLabel();

        int right = x + this.width;
        int importWidth = this.getStringWidth(importLabel) + PADDING;
        int exportWidth = this.getStringWidth(exportLabel) + PADDING;
        int urlWidth = this.getStringWidth(urlLabel) + PADDING;
        int importX = right - importWidth;
        int exportX = importX - GAP - exportWidth;
        int urlX = exportX - GAP - urlWidth;

        int fileWidth = Math.max(20, urlX - GAP - x);
        String fileLabel = this.textRenderer.plainSubstrByWidth(ImageRenderingPanel.text("add_file"), fileWidth - PADDING);
        this.addButton(new ButtonGeneric(x, y + 1, fileWidth, 20, fileLabel),
                (button, mouseButton) -> panel.addFromFile());
        this.addButton(new ButtonGeneric(urlX, y + 1, urlWidth, 20, urlLabel),
                (button, mouseButton) -> panel.addFromUrl());
        this.addButton(new ButtonGeneric(exportX, y + 1, exportWidth, 20, exportLabel),
                (button, mouseButton) -> panel.exportToClipboard());
        this.addButton(new ButtonGeneric(importX, y + 1, importWidth, 20, importLabel),
                (button, mouseButton) -> panel.importFromClipboard());
    }
}
