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
import ml.mypals.lucidity.features.multiServerChat.SideWorld;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MultiServerChatPanel {
    private static final String KEY = "lucidity.multi_server_chat.gui.";
    private static final int LINE = 11;
    private static final int BUTTON_HEIGHT = 16;
    private static final int FIELD_HEIGHT = 16;
    private static final int MESSAGE_TIME = 4000;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xFF808080;
    private static final int TEXT_COLOR = 0xFFC0C0C0;
    private static final int MESSAGE_COLOR = 0xFFFFFFFF;
    private static final int ERROR_COLOR = 0xFFE07070;
    private static final int SEPARATOR_COLOR = 0xFF3A3A3A;
    private static final int MESSAGE_BACKGROUND = 0x60000000;
    private static final int RADAR_MAX_SIZE = 96;
    private static final int RADAR_RANGE = 32;
    private static final int RADAR_GRID_COLOR = 0x40FFFFFF;
    private static final int RADAR_PLAYER_COLOR = 0xFFFFD040;
    private static final int RADAR_HOSTILE_COLOR = 0xFFE05050;
    private static final int RADAR_OTHER_COLOR = 0xFF909090;
    private static final float LOW_HEALTH = 6;

    private static @Nullable String selectedAddress;
    private static String addDraft = "";
    private static String messageDraft = "";

    private final GuiBase screen;
    private final Runnable refreshList;
    private @Nullable TextFieldWrapper<GuiTextFieldGeneric> field;
    private @Nullable ButtonGeneric toggle;
    private @Nullable ButtonGeneric respawn;
    private int vitalsY;
    private int radarSize;
    private @Nullable SideServer shown;
    private boolean active;
    private int x;
    private int y;
    private int width;
    private int height;
    private int messagesTop;
    private int messagesBottom;
    private int scroll;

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
        return selectedAddress == null ? null : MultiServerChat.find(selectedAddress);
    }

    void select(@Nullable SideServer server) {
        if (server == this.selected()) {
            return;
        }
        this.saveDraft();
        selectedAddress = server == null ? null : server.address();
        this.scroll = 0;
        this.screen.initGui();
    }

    public void init(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true;
        this.shown = this.selected();
        MultiServerChat.openInPanel(this.shown);
        if (this.shown != null) {
            this.initChat(this.shown);
        } else {
            this.initAdd();
        }
    }

    private void initChat(SideServer server) {
        String remove = text("remove");
        int removeWidth = this.screen.getStringWidth(remove) + 10;
        int toggleWidth = Math.max(this.screen.getStringWidth(text("connect")), this.screen.getStringWidth(text("disconnect"))) + 10;
        int right = this.x + this.width;
        this.toggle = new ButtonGeneric(right - removeWidth - toggleWidth - 2, this.y, toggleWidth, BUTTON_HEIGHT, this.toggleLabel(server));
        this.screen.addButton(this.toggle, (button, mouseButton) -> {
            if (server.connected()) {
                server.disconnect();
            } else {
                server.connect();
            }
        });
        this.screen.addButton(new ButtonGeneric(right - removeWidth, this.y, removeWidth, BUTTON_HEIGHT, remove), (button, mouseButton) -> {
            MultiServerChat.remove(server);
            selectedAddress = null;
            this.refresh();
        });

        String switchLabel = text("switch");
        int switchWidth = this.screen.getStringWidth(switchLabel) + 10;
        this.screen.addButton(new ButtonGeneric(this.toggle.getX() - switchWidth - 2, this.y, switchWidth, BUTTON_HEIGHT, switchLabel, text("switch_hint")),
                (button, mouseButton) -> MultiServerChat.switchTo(server));

        this.vitalsY = this.y + BUTTON_HEIGHT + 4 + LINE * 3;
        String respawnLabel = text("respawn");
        int respawnWidth = this.screen.getStringWidth(respawnLabel) + 10;
        this.respawn = new ButtonGeneric(right - respawnWidth, this.vitalsY - 2, respawnWidth, LINE + 1, respawnLabel);
        this.screen.addButton(this.respawn, (button, mouseButton) -> server.respawn());

        this.messagesTop = this.vitalsY + LINE + 2;
        int inputY = this.y + this.height - FIELD_HEIGHT - 2;
        this.messagesBottom = inputY - 4;
        this.radarSize = Math.max(0, Math.min(RADAR_MAX_SIZE, Math.min(this.messagesBottom - this.messagesTop, this.width / 3)));
        String send = text("send");
        int sendWidth = this.screen.getStringWidth(send) + 10;
        GuiTextFieldGeneric input = new GuiTextFieldGeneric(this.x, inputY + 1, this.width - sendWidth - 2, FIELD_HEIGHT, this.screen.font);
        input.setMaxLength(256);
        input.setValue(messageDraft);
        input.setHint(Component.literal(this.fit(text("message_hint"), this.width - sendWidth - 10)).withStyle(ChatFormatting.DARK_GRAY));
        this.field = this.screen.addTextField(input, null);
        this.field.setFocused(true);
        this.screen.addButton(new ButtonGeneric(right - sendWidth, inputY, sendWidth, FIELD_HEIGHT + 2, send),
                (button, mouseButton) -> this.sendTyped());
    }

    private void initAdd() {
        int top = this.y + LINE * 2;
        String add = text("add");
        int addWidth = this.screen.getStringWidth(add) + 10;
        GuiTextFieldGeneric input = new GuiTextFieldGeneric(this.x, top + LINE + 1, this.width - addWidth - 2, FIELD_HEIGHT, this.screen.font);
        input.setMaxLength(255);
        input.setValue(addDraft);
        input.setHint(Component.literal(this.fit(text("address_hint"), this.width - addWidth - 10)).withStyle(ChatFormatting.DARK_GRAY));
        this.field = this.screen.addTextField(input, null);
        this.screen.addButton(new ButtonGeneric(this.x + this.width - addWidth, top + LINE, addWidth, FIELD_HEIGHT + 2, add),
                (button, mouseButton) -> this.addTyped());

        int buttonX = this.x;
        int buttonY = top + LINE * 2 + FIELD_HEIGHT + 9;
        int bottom = this.y + this.height;
        ServerList list = new ServerList(Minecraft.getInstance());
        list.load();
        for (int index = 0; index < list.size(); index++) {
            ServerData data = list.get(index);
            String label = this.fit(data.name, this.width - 10);
            int buttonWidth = Math.min(this.width, this.screen.getStringWidth(label) + 10);
            if (buttonX + buttonWidth > this.x + this.width) {
                buttonX = this.x;
                buttonY += BUTTON_HEIGHT + 2;
            }
            if (buttonY + BUTTON_HEIGHT > bottom) {
                break;
            }
            ButtonGeneric button = new ButtonGeneric(buttonX, buttonY, buttonWidth, BUTTON_HEIGHT, label, data.ip);
            button.setEnabled(MultiServerChat.find(data.ip) == null);
            this.screen.addButton(button, (b, mouseButton) -> this.add(data.ip, data.name));
            buttonX += buttonWidth + 2;
        }
    }

    public void close() {
        if (this.active) {
            this.saveDraft();
            MultiServerChat.openInPanel(null);
        }
        this.active = false;
        this.field = null;
        this.toggle = null;
        this.respawn = null;
        this.radarSize = 0;
        this.shown = null;
    }

    private void saveDraft() {
        if (this.field == null) {
            return;
        }
        if (this.shown != null) {
            messageDraft = this.field.textField().getValue();
        } else {
            addDraft = this.field.textField().getValue();
        }
    }

    private String toggleLabel(SideServer server) {
        return text(server.connected() ? "disconnect" : "connect");
    }

    private void sendTyped() {
        if (this.field == null || this.shown == null) {
            return;
        }
        String message = this.field.textField().getValue().trim();
        if (message.isEmpty()) {
            return;
        }
        this.shown.send(message);
        this.field.textField().setValue("");
        messageDraft = "";
        this.scroll = 0;
    }

    private void addTyped() {
        if (this.field == null) {
            return;
        }
        String address = this.field.textField().getValue().trim();
        if (this.add(address, address)) {
            addDraft = "";
        }
    }

    private boolean add(String address, String name) {
        if (!MultiServerChat.add(address, name)) {
            this.screen.addMessage(Message.MessageType.WARNING, MESSAGE_TIME, KEY + "add_failed", address);
            return false;
        }
        if (this.field != null) {
            this.field.textField().setValue("");
        }
        addDraft = "";
        selectedAddress = address.trim();
        this.refresh();
        return true;
    }

    private void refresh() {
        this.saveDraft();
        this.refreshList.run();
        this.screen.initGui();
    }

    public void draw(GuiContext ctx) {
        if (!this.active) {
            return;
        }
        if (this.shown != null) {
            this.drawChat(ctx, this.shown);
        } else {
            this.drawAdd(ctx);
        }
    }

    private void drawAdd(GuiContext ctx) {
        this.screen.drawString(ctx, this.fit(text("select_hint"), this.width), this.x, this.y + 1, MUTED_COLOR);
        int top = this.y + LINE * 2;
        this.screen.drawString(ctx, text("add_title"), this.x, top + 1, TITLE_COLOR);
        this.screen.drawString(ctx, this.fit(text("from_server_list"), this.width), this.x, top + LINE + FIELD_HEIGHT + 8, MUTED_COLOR);
    }

    private void drawChat(GuiContext ctx, SideServer server) {
        if (this.toggle != null) {
            this.toggle.setDisplayString(this.toggleLabel(server));
        }
        int buttonsLeft = this.toggle != null ? this.toggle.getX() - 4 : this.x + this.width;
        this.screen.drawString(ctx, this.fit(server.name(), buttonsLeft - this.x), this.x, this.y + 4, TITLE_COLOR);

        SideServer.Status status = server.status();
        String state = statusLabel(status);
        if (status == SideServer.Status.ONLINE) {
            state += "  " + text("online_for", duration(server.onlineMillis()));
        }
        String version = server.version();
        if (version != null) {
            state += "  " + text(server.translated() ? "version_via" : "version", version);
        }
        int stateWidth = this.screen.getStringWidth(state);
        int statusY = this.y + BUTTON_HEIGHT + 4;
        this.screen.drawString(ctx, this.fit(state, this.width), this.x, statusY, statusColor(status));
        if (!server.name().equals(server.address()) && stateWidth + 12 < this.width) {
            this.screen.drawString(ctx, this.fit(server.address(), this.width - stateWidth - 8), this.x + stateWidth + 8, statusY, MUTED_COLOR);
        }
        if (server.connected()) {
            SideServer.Stats stats = server.stats();
            this.line(ctx, statusY + LINE, text("stats.rates", bytes(stats.bytesInPerSecond()), bytes(stats.bytesOutPerSecond()),
                    decimal(stats.droppedPerSecond()), decimal(stats.networkMillisPerSecond()), decimal(stats.mainMillisPerSecond())));
            this.line(ctx, statusY + LINE * 2, text("stats.totals", bytes(stats.totalBytesIn()), bytes(stats.totalBytesOut()),
                    stats.totalDropped(), bytes(stats.totalDroppedBytes())));
        }

        SideWorld world = server.world();
        if (this.respawn != null) {
            this.respawn.setEnabled(world != null && world.dead());
        }
        if (world != null) {
            this.drawVitals(ctx, world);
        }
        if (this.radarSize > 0) {
            this.drawRadar(ctx, world, this.x + this.width - this.radarSize, this.messagesTop);
        }

        RenderUtils.drawRect(ctx, this.x, this.messagesTop, this.messagesWidth(), this.messagesBottom - this.messagesTop, MESSAGE_BACKGROUND);
        List<Line> lines = this.messageLines(server);
        int visible = Math.max(1, (this.messagesBottom - this.messagesTop - 4) / LINE);
        this.scroll = Math.clamp(this.scroll, 0, Math.max(0, lines.size() - visible));
        int lineY = this.messagesBottom - 2 - LINE;
        for (int index = lines.size() - 1 - this.scroll; index >= 0 && lineY >= this.messagesTop + 2; index--) {
            Line line = lines.get(index);
            ctx.getGuiGraphics().text(this.screen.font, line.text(), this.x + 3, lineY + 1, line.color());
            lineY -= LINE;
        }
    }

    private record Line(FormattedCharSequence text, int color) {
    }

    private int messagesWidth() {
        return this.radarSize > 0 ? this.width - this.radarSize - 4 : this.width;
    }

    private void drawVitals(GuiContext ctx, SideWorld world) {
        int room = this.respawn != null ? this.respawn.getX() - 4 - this.x : this.width;
        if (world.dead()) {
            Component message = world.deathMessage();
            String text = text("dead", message != null ? message.getString() : "");
            this.screen.drawString(ctx, this.fit(text, room), this.x, this.vitalsY, ERROR_COLOR);
            return;
        }
        Vec3 at = world.self();
        String dimension = world.dimension() != null ? world.dimension().identifier().getPath() : "?";
        String text = text("vitals", decimal(world.health()), world.food(),
                String.format(Locale.ROOT, "%.0f, %.0f, %.0f", at.x, at.y, at.z), dimension);
        this.screen.drawString(ctx, this.fit(text, room), this.x, this.vitalsY, world.health() <= LOW_HEALTH ? ERROR_COLOR : TEXT_COLOR);
    }

    private void drawRadar(GuiContext ctx, @Nullable SideWorld world, int left, int top) {
        int size = this.radarSize;
        RenderUtils.drawRect(ctx, left, top, size, size, MESSAGE_BACKGROUND);
        int center = size / 2;
        RenderUtils.drawRect(ctx, left + center, top + 2, 1, size - 4, RADAR_GRID_COLOR);
        RenderUtils.drawRect(ctx, left + 2, top + center, size - 4, 1, RADAR_GRID_COLOR);
        this.screen.drawString(ctx, "N", left + center + 3, top + 2, MUTED_COLOR);
        this.screen.drawString(ctx, RADAR_RANGE + "m", left + 3, top + size - LINE, MUTED_COLOR);
        if (world == null) {
            return;
        }
        double scale = (center - 3) / (double) RADAR_RANGE;
        Vec3 self = world.self();
        List<String> labels = new ArrayList<>();
        for (SideWorld.Tracked tracked : world.entities()) {
            double dx = tracked.position().x - self.x;
            double dz = tracked.position().z - self.z;
            if (Math.abs(dx) > RADAR_RANGE || Math.abs(dz) > RADAR_RANGE) {
                continue;
            }
            int px = left + center + (int) Math.round(dx * scale);
            int pz = top + center + (int) Math.round(dz * scale);
            int color = tracked.player() ? RADAR_PLAYER_COLOR : tracked.hostile() ? RADAR_HOSTILE_COLOR : RADAR_OTHER_COLOR;
            RenderUtils.drawRect(ctx, px - 1, pz - 1, 3, 3, color);
            if (tracked.player()) {
                String name = world.name(tracked);
                if (name != null && !labels.contains(name)) {
                    labels.add(name);
                    this.screen.drawString(ctx, this.fit(name, size / 2), Math.min(px + 3, left + size - 10), pz - 4, RADAR_PLAYER_COLOR);
                }
            }
        }
        RenderUtils.drawRect(ctx, left + center - 1, top + center - 1, 3, 3, TITLE_COLOR);
    }

    private List<Line> messageLines(SideServer server) {
        int wrap = Math.max(20, this.messagesWidth() - 6);
        List<Line> lines = new ArrayList<>();
        List<GuiMessage> history = server.history();
        for (int index = history.size() - 1; index >= 0; index--) {
            for (FormattedCharSequence part : this.screen.font.split(history.get(index).content(), wrap)) {
                lines.add(new Line(part, MESSAGE_COLOR));
            }
        }
        if (history.isEmpty()) {
            lines.add(new Line(Component.literal(text("no_messages")).getVisualOrderText(), MUTED_COLOR));
        }
        Component reason = server.lastDisconnect();
        if (reason != null && !server.connected()) {
            for (FormattedCharSequence part : this.screen.font.split(Component.literal(text("last_disconnect", reason.getString())), wrap)) {
                lines.add(new Line(part, ERROR_COLOR));
            }
        }
        return lines;
    }

    private void line(GuiContext ctx, int y, String text) {
        this.screen.drawString(ctx, this.fit(text, this.width), this.x, y, TEXT_COLOR);
    }

    public boolean onMouseScrolled(double mouseX, double mouseY, double amount) {
        if (!this.active || this.shown == null || amount == 0 || mouseX < this.x || mouseX >= this.x + this.messagesWidth()
                || mouseY < this.messagesTop || mouseY >= this.messagesBottom) {
            return false;
        }
        this.scroll = Math.max(0, this.scroll + (int) Math.signum(amount) * 3);
        return true;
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
            if (this.shown != null) {
                this.sendTyped();
            } else {
                this.addTyped();
            }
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
