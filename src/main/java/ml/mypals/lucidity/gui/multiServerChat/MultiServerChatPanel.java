package ml.mypals.lucidity.gui.multiServerChat;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.features.multiServerChat.MultiServerChat;
import ml.mypals.lucidity.features.multiServerChat.SideServer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public final class MultiServerChatPanel {
    private static final String KEY = "lucidity.multi_server_chat.gui.";
    private static final int LINE = 11;
    private static final int BUTTON_HEIGHT = 20;
    private static final int FIELD_HEIGHT = 16;
    private static final int SMALL_BUTTON_HEIGHT = 16;
    private static final int MESSAGE_TIME = 4000;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xFF808080;
    private static final int TEXT_COLOR = 0xFFC0C0C0;
    private static final int ERROR_COLOR = 0xFFE07070;
    private static final int SEPARATOR_COLOR = 0xFF3A3A3A;

    private static @Nullable String selectedAddress;
    private static String draft = "";

    private final GuiBase screen;
    private final Runnable refreshList;
    private @Nullable TextFieldWrapper<GuiTextFieldGeneric> field;
    private @Nullable ButtonGeneric toggle;
    private boolean active;
    private int x;
    private int y;
    private int width;
    private int statsTop;
    private int addTop;

    public MultiServerChatPanel(GuiBase screen, Runnable refreshList) {
        this.screen = screen;
        this.refreshList = refreshList;
    }

    static String text(String key, Object... args) {
        return StringUtils.translate(KEY + key, args);
    }

    static String statusLabel(SideServer.Status status) {
        return text("status." + status.name().toLowerCase(Locale.ROOT));
    }

    static int statusColor(SideServer.Status status) {
        return switch (status) {
            case ONLINE -> 0xFF8EC28B;
            case OFFLINE -> 0xFF808080;
            default -> 0xFFE0C060;
        };
    }

    public List<ConfigOptionWrapper> listEntries() {
        return MultiServerChat.servers().stream().map(server -> new ConfigOptionWrapper(new ServerRowConfig(server, this))).toList();
    }

    @Nullable SideServer selected() {
        if (selectedAddress != null) {
            SideServer server = MultiServerChat.find(selectedAddress);
            if (server != null) {
                return server;
            }
        }
        List<SideServer> servers = MultiServerChat.servers();
        return servers.isEmpty() ? null : servers.getFirst();
    }

    void select(SideServer server) {
        if (server == this.selected()) {
            return;
        }
        selectedAddress = server.address();
        this.screen.initGui();
    }

    public void init(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.active = true;
        int bottom = y + height;

        SideServer server = this.selected();
        int top = y;
        if (server != null) {
            int buttonY = y + LINE * 3 + 2;
            int half = (width - 4) / 2;
            this.toggle = new ButtonGeneric(x, buttonY, half, BUTTON_HEIGHT, this.toggleLabel(server));
            this.screen.addButton(this.toggle, (button, mouseButton) -> {
                if (server.connected()) {
                    server.disconnect();
                } else {
                    server.connect();
                }
            });
            this.screen.addButton(new ButtonGeneric(x + half + 4, buttonY, width - half - 4, BUTTON_HEIGHT, text("remove")),
                    (button, mouseButton) -> {
                        MultiServerChat.remove(server);
                        selectedAddress = null;
                        this.refresh();
                    });
            this.statsTop = buttonY + BUTTON_HEIGHT + 6;
            top = this.statsTop + LINE * 7 + 8;
        }

        this.addTop = top;
        String add = text("add");
        int addWidth = this.screen.getStringWidth(add) + 10;
        GuiTextFieldGeneric input = new GuiTextFieldGeneric(x, top + LINE + 1, width - addWidth - 2, FIELD_HEIGHT, this.screen.font);
        input.setMaxLength(255);
        input.setValue(draft);
        input.setHint(Component.literal(this.fit(text("address_hint"), width - addWidth - 10)).withStyle(ChatFormatting.DARK_GRAY));
        this.field = this.screen.addTextField(input, null);
        this.screen.addButton(new ButtonGeneric(x + width - addWidth, top + LINE, addWidth, FIELD_HEIGHT + 2, add),
                (button, mouseButton) -> this.addTyped());

        int buttonX = x;
        int buttonY = top + LINE * 2 + FIELD_HEIGHT + 9;
        ServerList list = new ServerList(Minecraft.getInstance());
        list.load();
        for (int index = 0; index < list.size(); index++) {
            ServerData data = list.get(index);
            String label = this.fit(data.name, width - 10);
            int buttonWidth = Math.min(width, this.screen.getStringWidth(label) + 10);
            if (buttonX + buttonWidth > x + width) {
                buttonX = x;
                buttonY += SMALL_BUTTON_HEIGHT + 2;
            }
            if (buttonY + SMALL_BUTTON_HEIGHT > bottom) {
                break;
            }
            ButtonGeneric button = new ButtonGeneric(buttonX, buttonY, buttonWidth, SMALL_BUTTON_HEIGHT, label, data.ip);
            button.setEnabled(MultiServerChat.find(data.ip) == null);
            this.screen.addButton(button, (b, mouseButton) -> this.add(data.ip, data.name));
            buttonX += buttonWidth + 2;
        }
    }

    public void close() {
        if (this.field != null) {
            draft = this.field.textField().getValue();
        }
        this.active = false;
        this.field = null;
        this.toggle = null;
    }

    private String toggleLabel(SideServer server) {
        return text(server.connected() ? "disconnect" : "connect");
    }

    private void addTyped() {
        if (this.field == null) {
            return;
        }
        String address = this.field.textField().getValue().trim();
        if (this.add(address, address)) {
            this.field.textField().setValue("");
            draft = "";
        }
    }

    private boolean add(String address, String name) {
        if (!MultiServerChat.add(address, name)) {
            this.screen.addMessage(Message.MessageType.WARNING, MESSAGE_TIME, KEY + "add_failed", address);
            return false;
        }
        selectedAddress = address.trim();
        this.refresh();
        return true;
    }

    private void refresh() {
        if (this.field != null) {
            draft = this.field.textField().getValue();
        }
        this.refreshList.run();
        this.screen.initGui();
    }

    public void draw(GuiContext ctx) {
        if (!this.active) {
            return;
        }
        SideServer server = this.selected();
        if (server != null) {
            this.drawServer(ctx, server);
        }
        this.screen.drawString(ctx, text("add_title"), this.x, this.addTop + 1, TITLE_COLOR);
        int listLabelY = this.addTop + LINE + FIELD_HEIGHT + 8;
        this.screen.drawString(ctx, this.fit(text("from_server_list"), this.width), this.x, listLabelY, MUTED_COLOR);
    }

    private void drawServer(GuiContext ctx, SideServer server) {
        if (this.toggle != null) {
            this.toggle.setDisplayString(this.toggleLabel(server));
        }
        SideServer.Status status = server.status();
        this.screen.drawString(ctx, this.fit(server.name(), this.width), this.x, this.y + 1, TITLE_COLOR);
        this.screen.drawString(ctx, this.fit(server.address(), this.width), this.x, this.y + 1 + LINE, MUTED_COLOR);
        String state = statusLabel(status);
        if (status == SideServer.Status.ONLINE) {
            state += "  " + text("online_for", duration(server.onlineMillis()));
        }
        this.screen.drawString(ctx, this.fit(state, this.width), this.x, this.y + 1 + LINE * 2, statusColor(status));

        int lineY = this.statsTop;
        SideServer.Stats stats = server.stats();
        if (server.connected()) {
            this.line(ctx, lineY, text("stats.rate", bytes(stats.bytesInPerSecond()), bytes(stats.bytesOutPerSecond())));
            this.line(ctx, lineY + LINE, text("stats.packets", decimal(stats.packetsPerSecond()), decimal(stats.droppedPerSecond())));
            this.line(ctx, lineY + LINE * 2, text("stats.cpu", decimal(stats.networkMillisPerSecond()), decimal(stats.mainMillisPerSecond())));
            this.line(ctx, lineY + LINE * 3, text("stats.total", bytes(stats.totalBytesIn()), bytes(stats.totalBytesOut())));
            this.line(ctx, lineY + LINE * 4, text("stats.dropped", stats.totalDropped(), bytes(stats.totalDroppedBytes())));
        }
        Component reason = server.lastDisconnect();
        if (reason != null && !server.connected()) {
            List<FormattedCharSequence> lines = this.screen.font.split(Component.literal(text("last_disconnect", reason.getString())), this.width);
            int reasonY = lineY;
            for (FormattedCharSequence line : lines) {
                if (reasonY + LINE > this.addTop - 4) {
                    break;
                }
                ctx.getGuiGraphics().text(this.screen.font, line, this.x, reasonY, ERROR_COLOR);
                reasonY += LINE;
            }
        }
        RenderUtils.drawRect(ctx, this.x, this.addTop - 5, this.width, 1, SEPARATOR_COLOR);
    }

    private void line(GuiContext ctx, int y, String text) {
        this.screen.drawString(ctx, this.fit(text, this.width), this.x, y, TEXT_COLOR);
    }

    public boolean onKeyTyped(KeyEvent input) {
        if (this.field == null || !this.field.isFocused()) {
            return false;
        }
        int key = input.key();
        if (key == InputConstants.KEY_ESCAPE) {
            return false;
        }
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
            this.addTyped();
            return true;
        }
        return this.field.onKeyTyped(input);
    }

    public boolean onCharTyped(CharacterEvent input) {
        return this.field != null && this.field.isFocused() && this.field.onCharTyped(input);
    }

    private String fit(String line, int width) {
        return this.screen.font.plainSubstrByWidth(line, Math.max(0, width));
    }

    private static String bytes(double bytes) {
        if (bytes < 1024) {
            return String.format(Locale.ROOT, "%.0f B", bytes);
        }
        if (bytes < 1024 * 1024) {
            return String.format(Locale.ROOT, "%.1f KB", bytes / 1024);
        }
        return String.format(Locale.ROOT, "%.2f MB", bytes / 1024 / 1024);
    }

    private static String decimal(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static String duration(long millis) {
        long seconds = millis / 1000;
        return String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }
}
