package ml.mypals.lucidity.gui.worldEater;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.util.StringUtils;

final class WidgetTargetToolbar extends WidgetConfigOption {
    private static final int GAP = 2;
    private static final int PADDING = 8;

    WidgetTargetToolbar(int x, int y, int width, int height, int labelWidth, int configWidth,
                        ConfigOptionWrapper wrapper, int listIndex, IKeybindConfigGui host,
                        WidgetListConfigOptionsBase<?, ?> parent) {
        super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
    }

    @Override
    protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
        if (!(config instanceof TargetToolbarConfig toolbar)) return;

        WorldEaterTargetsPanel panel = toolbar.panel();
        String exportLabel = StringUtils.translate("lucidity.config.selective_rendering.export");
        String importLabel = StringUtils.translate("lucidity.config.selective_rendering.import");
        int importWidth = this.getStringWidth(importLabel) + PADDING;
        int exportWidth = this.getStringWidth(exportLabel) + PADDING;
        int importX = x + this.width - importWidth;
        int exportX = importX - GAP - exportWidth;

        int toggleWidth = Math.max(20, exportX - GAP - x);
        String toggleLabel = this.textRenderer.plainSubstrByWidth(WorldEaterTargetsPanel.stateLabel(), toggleWidth - PADDING);
        this.addButton(new ButtonGeneric(x, y + 1, toggleWidth, 20, toggleLabel, WorldEaterTargetsPanel.text("toggle_hint")),
                (button, mouseButton) -> panel.toggleEnabled());
        this.addButton(new ButtonGeneric(exportX, y + 1, exportWidth, 20, exportLabel),
                (button, mouseButton) -> panel.exportToClipboard());
        this.addButton(new ButtonGeneric(importX, y + 1, importWidth, 20, importLabel),
                (button, mouseButton) -> panel.importFromClipboard());
    }
}
