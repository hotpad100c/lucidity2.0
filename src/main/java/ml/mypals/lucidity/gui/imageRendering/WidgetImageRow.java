package ml.mypals.lucidity.gui.imageRendering;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.gui.wrappers.TextFieldType;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import ml.mypals.lucidity.features.imageRender.ImageEntry;
import net.minecraft.client.input.MouseButtonEvent;

final class WidgetImageRow extends WidgetConfigOption {
    private static final int TOOLTIP_WIDTH = 300;
    private static final int MAX_NAME_LENGTH = 256;
    private static final int REMOVE_WIDTH = 18;
    private static final int GAP = 4;
    private static final int SELECTED_COLOR = 0x50FFFFFF;
    private static final int SOURCE_COLOR = 0xFFA0A0A0;
    private static final int INVALID_COLOR = 0xFFFF8080;

    private ButtonGeneric removeButton;

    WidgetImageRow(int x, int y, int width, int height, int labelWidth, int configWidth,
                   ConfigOptionWrapper wrapper, int listIndex, IKeybindConfigGui host,
                   WidgetListConfigOptionsBase<?, ?> parent) {
        super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
    }

    @Override
    protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
        if (!(config instanceof ImageRowConfig row)) return;

        int removeX = x + this.width - REMOVE_WIDTH;
        this.removeButton = this.addButton(
                new ButtonGeneric(removeX, y + 1, REMOVE_WIDTH, 20, GuiBase.TXT_RED + "x" + GuiBase.TXT_RST, ImageRenderingPanel.text("remove")),
                (button, mouseButton) -> row.panel().remove(row.index()));

        ImageEntry entry = row.entry();
        if (entry == null) {
            int width = removeX - GAP - x;
            this.addLabel(x + 2, y + 7, width, 8, INVALID_COLOR, this.textRenderer.plainSubstrByWidth(row.raw(), width));
            this.addConfigComment(x, y + 5, width, 12, row.raw());
            return;
        }

        int nameWidth = (removeX - x) * 11 / 20;
        GuiTextFieldGeneric field = this.createTextField(x, y + 3, nameWidth - 4, 16);
        field.setMaxLength(MAX_NAME_LENGTH);
        field.setValue(entry.name());
        this.lastAppliedValue = field.getValue();
        this.textField = new TextFieldWrapper<>(field, textField -> false, TextFieldType.STRING.setMaxLength(MAX_NAME_LENGTH));
        this.parent.addTextField(this.textField);

        int sourceX = x + nameWidth + GAP;
        int sourceWidth = removeX - GAP - sourceX;
        String fileName;
        try {
            fileName = ImageRenderingPanel.sourceFileName(entry.path());
        } catch (IllegalArgumentException e) {
            fileName = entry.path();
        }
        this.addLabel(sourceX, y + 7, sourceWidth, 8, SOURCE_COLOR, this.textRenderer.plainSubstrByWidth(fileName, sourceWidth));
        this.addConfigComment(sourceX, y + 5, sourceWidth, 12, this.wrapped(entry.path()));
    }

    private String wrapped(String text) {
        StringBuilder result = new StringBuilder();
        String rest = text;
        while (!rest.isEmpty()) {
            String line = this.textRenderer.plainSubstrByWidth(rest, TOOLTIP_WIDTH);
            if (line.isEmpty()) break;
            result.append(line).append('\n');
            rest = rest.substring(line.length());
        }
        return result.toString();
    }

    @Override
    public void applyNewValueToConfig() {
        super.applyNewValueToConfig();
        if (this.textField != null && this.wrapper.getConfig() instanceof ImageRowConfig row) {
            this.textField.textField().setValue(row.getStringValue());
            this.lastAppliedValue = row.getStringValue();
        }
    }

    @Override
    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick) {
        boolean overRemove = this.removeButton != null && this.removeButton.isMouseOver((int) click.x(), (int) click.y());
        if (!overRemove && this.wrapper.getConfig() instanceof ImageRowConfig row) {
            row.panel().select(row.index());
        }
        return super.onMouseClicked(click, doubleClick) || !overRemove;
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        if (this.wrapper.getConfig() instanceof ImageRowConfig row && row.panel().selected() == row.index()) {
            RenderUtils.drawRect(ctx, this.getX(), this.getY(), this.getWidth(), this.getHeight() - 1, SELECTED_COLOR);
        }
        super.render(ctx, mouseX, mouseY, selected);
    }
}
