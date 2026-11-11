package ml.mypals.lucidity.gui.worldEater;

import com.mojang.blaze3d.platform.InputConstants;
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
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;

import static ml.mypals.lucidity.gui.worldEater.WorldEaterTargetsPanel.ICON;

final class WidgetTargetRow extends WidgetConfigOption {
    private static final int MAX_RULE_LENGTH = 256;
    private static final int REMOVE_WIDTH = 18;
    private static final int GAP = 4;
    private static final int INVALID_COLOR = 0xFFFF8080;

    private ButtonGeneric removeButton;
    private int stripX;
    private int stripWidth;

    WidgetTargetRow(int x, int y, int width, int height, int labelWidth, int configWidth,
                    ConfigOptionWrapper wrapper, int listIndex, IKeybindConfigGui host,
                    WidgetListConfigOptionsBase<?, ?> parent) {
        super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
    }

    @Override
    protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
        if (!(config instanceof TargetRowConfig row)) return;

        int removeX = x + this.width - REMOVE_WIDTH;
        this.removeButton = this.addButton(
                new ButtonGeneric(removeX, y + 1, REMOVE_WIDTH, 20, GuiBase.TXT_RED + "x" + GuiBase.TXT_RST, WorldEaterTargetsPanel.text("remove")),
                (button, mouseButton) -> row.panel().remove(row.index()));

        int fieldX = x + ICON + 6;
        String value = row.getStringValue();
        int fieldWidth = Math.clamp(this.getStringWidth(value) + 10 + GAP, 60, Math.max(60, (removeX - fieldX) * 3 / 5));
        GuiTextFieldGeneric field = this.createTextField(fieldX, y + 3, fieldWidth - GAP, 16);
        field.setMaxLength(MAX_RULE_LENGTH);
        field.setValue(value);
        field.setCursorPosition(0);
        field.setHighlightPos(0);
        this.lastAppliedValue = field.getValue();
        this.textField = new TextFieldWrapper<>(field, textField -> false, TextFieldType.STRING.setMaxLength(MAX_RULE_LENGTH));
        this.parent.addTextField(this.textField);

        this.stripX = fieldX + fieldWidth;
        this.stripWidth = removeX - GAP - this.stripX;
    }

    TargetRowConfig row() {
        return (TargetRowConfig) this.wrapper.getConfig();
    }

    int[] removeCenter() {
        return new int[]{this.removeButton.getX() + this.removeButton.getWidth() / 2, this.removeButton.getY() + 10};
    }

    int[] fieldCenter() {
        GuiTextFieldGeneric field = this.textField.textField();
        return new int[]{field.getX() + field.getWidth() / 2, field.getY() + field.getHeight() / 2};
    }

    @Override
    public void applyNewValueToConfig() {
        super.applyNewValueToConfig();
        if (this.textField != null && this.wrapper.getConfig() instanceof TargetRowConfig row) {
            this.textField.textField().setValue(row.getStringValue());
            this.lastAppliedValue = row.getStringValue();
        }
    }

    @Override
    public boolean onKeyTyped(KeyEvent input) {
        if (this.textField != null && this.textField.isFocused()
                && (input.key() == InputConstants.KEY_RETURN || input.key() == InputConstants.KEY_NUMPADENTER)) {
            this.parent.applyPendingModifications();
            return true;
        }
        return super.onKeyTyped(input);
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        if (this.textField != null && this.wrapper.getConfig() instanceof TargetRowConfig row) {
            WorldEaterTargetsPanel panel = row.panel();
            GuiTextFieldGeneric field = this.textField.textField();
            TargetRule rule = panel.rule(field.getValue());
            field.setTextColor(rule.valid() ? EditBox.DEFAULT_TEXT_COLOR : INVALID_COLOR);

            int iconY = this.y + (this.height - ICON) / 2;
            WorldEaterTargetsPanel.drawLeadIcon(ctx, rule.blocks(), this.x + 2, iconY);
            panel.drawStrip(ctx, rule, this.stripX, iconY, this.stripWidth);

            boolean overIcon = mouseX >= this.x && mouseX < this.x + ICON + 4;
            boolean overStrip = mouseX >= this.stripX && mouseX < this.stripX + this.stripWidth;
            if ((overIcon || overStrip) && mouseY >= this.y && mouseY < this.y + this.height) {
                panel.showTooltip(panel.describe(rule), mouseX, mouseY);
            }
        }
        super.render(ctx, mouseX, mouseY, selected);
    }
}
