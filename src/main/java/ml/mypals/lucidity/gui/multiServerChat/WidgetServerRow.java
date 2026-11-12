package ml.mypals.lucidity.gui.multiServerChat;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import ml.mypals.lucidity.features.multiServerChat.SideServer;
import net.minecraft.client.input.MouseButtonEvent;

final class WidgetServerRow extends WidgetConfigOption {
    private static final int SELECTED_COLOR = 0x50FFFFFF;
    private static final int HOVER_COLOR = 0x20FFFFFF;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int ADDRESS_COLOR = 0xFF808080;
    private static final int UNREAD_COLOR = 0xFFFFD040;

    WidgetServerRow(int x, int y, int width, int height, int labelWidth, int configWidth,
                    ConfigOptionWrapper wrapper, int listIndex, IKeybindConfigGui host,
                    WidgetListConfigOptionsBase<?, ?> parent) {
        super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
    }

    @Override
    protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
    }

    @Override
    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (this.wrapper.getConfig() instanceof ServerRowConfig row) {
            row.panel().select(row.server());
            return true;
        }
        return super.onMouseClicked(click, doubleClick);
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        if (!(this.wrapper.getConfig() instanceof ServerRowConfig row)) {
            super.render(ctx, mouseX, mouseY, selected);
            return;
        }
        SideServer server = row.server();
        if (row.panel().selected() == server) {
            RenderUtils.drawRect(ctx, this.getX(), this.getY(), this.getWidth(), this.getHeight() - 1, SELECTED_COLOR);
        } else if (this.isMouseOver(mouseX, mouseY)) {
            RenderUtils.drawRect(ctx, this.getX(), this.getY(), this.getWidth(), this.getHeight() - 1, HOVER_COLOR);
        }

        int textY = this.getY() + (this.getHeight() - this.fontHeight) / 2;
        String state = MultiServerChatPanel.statusLabel(server.status());
        String unread = server.unread() > 0 ? " " + server.unread() : "";
        int stateWidth = this.getStringWidth(state);
        int unreadWidth = this.getStringWidth(unread);
        int right = this.getX() + this.getWidth() - 4;
        this.drawString(ctx, right - unreadWidth, textY, UNREAD_COLOR, unread);
        this.drawString(ctx, right - unreadWidth - stateWidth, textY, MultiServerChatPanel.statusColor(server.status()), state);

        int nameX = this.getX() + 4;
        int room = right - unreadWidth - stateWidth - 6 - nameX;
        String name = this.textRenderer.plainSubstrByWidth(server.name(), room);
        this.drawStringWithShadow(ctx, nameX, textY, NAME_COLOR, name);
        int nameWidth = this.getStringWidth(name);
        if (!server.name().equals(server.address()) && nameWidth + 8 < room) {
            String address = this.textRenderer.plainSubstrByWidth(server.address(), room - nameWidth - 6);
            this.drawString(ctx, nameX + nameWidth + 6, textY, ADDRESS_COLOR, address);
        }
    }
}
