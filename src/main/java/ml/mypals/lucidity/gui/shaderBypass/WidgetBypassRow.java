package ml.mypals.lucidity.gui.shaderBypass;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import net.minecraft.client.input.MouseButtonEvent;

final class WidgetBypassRow extends WidgetConfigOption {
    static final int ICON_SIZE = 16;
    private static final int SELECTED_COLOR = 0x50FFFFFF;
    private static final int HOVER_COLOR = 0x20FFFFFF;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int MISSING_COLOR = 0xFF808080;
    private static final int ON_COLOR = 0xFF8EC28B;
    private static final int OFF_COLOR = 0xFFE0A060;

    WidgetBypassRow(int x, int y, int width, int height, int labelWidth, int configWidth,
                    ConfigOptionWrapper wrapper, int listIndex, IKeybindConfigGui host,
                    WidgetListConfigOptionsBase<?, ?> parent) {
        super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
    }

    @Override
    protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
    }

    @Override
    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (this.wrapper.getConfig() instanceof BypassRowConfig row) {
            row.panel().select(row.target());
            return true;
        }
        return super.onMouseClicked(click, doubleClick);
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        if (!(this.wrapper.getConfig() instanceof BypassRowConfig row)) {
            super.render(ctx, mouseX, mouseY, selected);
            return;
        }
        BypassTarget target = row.target();
        ShaderBypassPanel panel = row.panel();
        if (panel.selected() == target) {
            RenderUtils.drawRect(ctx, this.getX(), this.getY(), this.getWidth(), this.getHeight() - 1, SELECTED_COLOR);
        } else if (this.isMouseOver(mouseX, mouseY)) {
            RenderUtils.drawRect(ctx, this.getX(), this.getY(), this.getWidth(), this.getHeight() - 1, HOVER_COLOR);
        }

        boolean installed = target.installed();
        int iconY = this.getY() + (this.getHeight() - ICON_SIZE) / 2;
        panel.icons().draw(ctx, panel.screen(), target, this.getX() + 2, iconY, ICON_SIZE);

        String state = ShaderBypassPanel.shortStateLabel(target);
        int stateWidth = this.getStringWidth(state);
        int stateColor = !installed ? MISSING_COLOR : target.enabled() ? ON_COLOR : OFF_COLOR;
        int textY = this.getY() + (this.getHeight() - this.fontHeight) / 2;
        this.drawString(ctx, this.getX() + this.getWidth() - stateWidth - 4, textY, stateColor, state);

        int nameX = this.getX() + ICON_SIZE + 8;
        String name = this.textRenderer.plainSubstrByWidth(target.displayName(), this.getX() + this.getWidth() - stateWidth - 10 - nameX);
        this.drawStringWithShadow(ctx, nameX, textY, installed ? NAME_COLOR : MISSING_COLOR, name);
    }
}
