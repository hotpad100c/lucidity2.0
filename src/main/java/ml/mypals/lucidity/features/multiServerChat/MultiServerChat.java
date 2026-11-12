package ml.mypals.lucidity.features.multiServerChat;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.InfoUtils;
import ml.mypals.lucidity.LucidityModInfo;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.mixin.features.multiServerChat.ChatComponentAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class MultiServerChat {
    private static final String KEY = LucidityModInfo.MOD_ID + ".config.multi_server_chat";
    public static final ConfigStringList SERVERS = new ConfigStringList("multi_server_chat_servers", ImmutableList.of()).apply(KEY);
    public static final ImmutableList<IConfigBase> CONFIGS = ImmutableList.of(SERVERS);

    private static final int TAG_COLOR = 0x55AAFF;
    private static final int TOAST_MILLIS = 5000;
    private static final int TOAST_TEXT_LENGTH = 80;
    private static final int RECONNECT_DELAY_TICKS = 40;

    private static final List<SideServer> SERVER_LIST = new ArrayList<>();
    private static final List<GuiMessage> MAIN_MESSAGES = new ArrayList<>();
    private static @Nullable SideServer viewing;
    private static @Nullable SideServer openInPanel;
    private static boolean delivering;
    private static @Nullable SideServer pendingConnect;
    private static int pendingTicks;

    private MultiServerChat() {
    }

    public static List<SideServer> servers() {
        return SERVER_LIST;
    }

    public static void onConfigLoaded() {
        List<SideServer> previous = new ArrayList<>(SERVER_LIST);
        SERVER_LIST.clear();
        for (String entry : SERVERS.getStrings()) {
            int split = entry.indexOf('|');
            String address = (split < 0 ? entry : entry.substring(0, split)).trim();
            String name = split < 0 ? address : entry.substring(split + 1).trim();
            if (address.isEmpty() || find(address) != null) {
                continue;
            }
            SideServer existing = previous.stream().filter(server -> server.address().equals(address)).findFirst().orElse(null);
            SERVER_LIST.add(existing != null ? existing : new SideServer(address, name.isEmpty() ? address : name));
        }
        previous.stream().filter(server -> !SERVER_LIST.contains(server)).forEach(SideServer::disconnect);
    }

    public static @Nullable SideServer find(String address) {
        for (SideServer server : SERVER_LIST) {
            if (server.address().equalsIgnoreCase(address)) {
                return server;
            }
        }
        return null;
    }

    public static boolean add(String address, String name) {
        address = address.trim();
        name = name.trim();
        if (address.isEmpty() || address.contains("|") || find(address) != null) {
            return false;
        }
        List<String> entries = new ArrayList<>(SERVERS.getStrings());
        entries.add(name.isEmpty() || name.equals(address) ? address : address + "|" + name);
        SERVERS.setStrings(entries);
        LucidityConfigs.saveToFile();
        onConfigLoaded();
        return true;
    }

    public static void remove(SideServer server) {
        server.disconnect();
        if (viewing == server) {
            showMain();
        }
        List<String> entries = new ArrayList<>(SERVERS.getStrings());
        entries.removeIf(entry -> {
            int split = entry.indexOf('|');
            return (split < 0 ? entry : entry.substring(0, split)).trim().equalsIgnoreCase(server.address());
        });
        SERVERS.setStrings(entries);
        LucidityConfigs.saveToFile();
        onConfigLoaded();
    }

    public static void tick() {
        if (pendingConnect != null && --pendingTicks <= 0) {
            pendingConnect.connect();
            pendingConnect = null;
        }
        for (SideServer server : List.copyOf(SERVER_LIST)) {
            server.tick();
        }
    }

    public static void disconnectAll() {
        SERVER_LIST.forEach(SideServer::disconnect);
    }

    public static List<SideServer> chatTabs() {
        return SERVER_LIST.stream().filter(server -> server.connected() || !server.messages.isEmpty() || server == viewing).toList();
    }

    public static void openInPanel(@Nullable SideServer server) {
        openInPanel = server;
        if (server != null) {
            server.clearUnread();
        }
    }

    public static @Nullable SideServer viewing() {
        return viewing;
    }

    public static void showMain() {
        view(null);
    }

    public static void view(@Nullable SideServer target) {
        if (target == viewing) {
            return;
        }
        ChatComponent chat = chat();
        List<GuiMessage> shown = ((ChatComponentAccessor) chat).lucidity$allMessages();
        List<GuiMessage> leaving = viewing == null ? MAIN_MESSAGES : viewing.messages;
        leaving.clear();
        leaving.addAll(shown);
        shown.clear();
        List<GuiMessage> entering = target == null ? MAIN_MESSAGES : target.messages;
        shown.addAll(entering);
        entering.clear();
        viewing = target;
        if (target != null) {
            target.clearUnread();
        }
        chat.rescaleChat();
    }

    public static boolean divertMainMessage(Component contents, @Nullable MessageSignature signature, GuiMessageSource source, @Nullable GuiMessageTag tag) {
        if (viewing == null || delivering) {
            return false;
        }
        push(MAIN_MESSAGES, new GuiMessage(guiTicks(), contents, signature, source, tag));
        return true;
    }

    static void receive(SideServer server, Component message, boolean player) {
        if (!append(server, message, player) || server == openInPanel) {
            return;
        }
        server.addUnread();
        String text = message.getString();
        if (text.length() > TOAST_TEXT_LENGTH) {
            text = text.substring(0, TOAST_TEXT_LENGTH) + "…";
        }
        InfoUtils.showInGameMessage(Message.MessageType.INFO, TOAST_MILLIS, "lucidity.multi_server_chat.toast", server.name(), text);
    }

    private static boolean append(SideServer server, Component message, boolean player) {
        GuiMessageTag tag = new GuiMessageTag(TAG_COLOR, null, Component.literal(server.name()), "Lucidity " + server.name());
        if (viewing == server) {
            delivering = true;
            try {
                chat().addPlayerMessage(message, null, tag);
            } finally {
                delivering = false;
            }
            return false;
        }
        push(server.messages, new GuiMessage(guiTicks(), message, null, player ? GuiMessageSource.PLAYER : GuiMessageSource.SYSTEM_SERVER, tag));
        return true;
    }

    static void warnTranslated(SideServer server, String version) {
        alert(server, Message.MessageType.WARNING, "lucidity.multi_server_chat.via_warning", version);
    }

    static void alert(SideServer server, Message.MessageType type, String key, Object... args) {
        Component text = Component.translatable(key, args).withStyle(type == Message.MessageType.ERROR ? ChatFormatting.RED : ChatFormatting.GOLD);
        append(server, text, false);
        InfoUtils.showInGameMessage(type, TOAST_MILLIS, "lucidity.multi_server_chat.toast", server.name(), text.getString());
    }

    public static void switchTo(SideServer target) {
        Minecraft minecraft = Minecraft.getInstance();
        ServerData current = minecraft.level != null && !minecraft.isLocalServer() ? minecraft.getCurrentServer() : null;
        target.disconnect();
        if (minecraft.level != null) {
            minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        }
        if (current != null && !current.isRealm() && !current.ip.equalsIgnoreCase(target.address())) {
            add(current.ip, current.name);
            pendingConnect = find(current.ip);
            pendingTicks = RECONNECT_DELAY_TICKS;
        }
        ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), minecraft,
                ServerAddress.parseString(target.address()), serverData(target), false, null);
    }

    private static ServerData serverData(SideServer server) {
        ServerList list = new ServerList(Minecraft.getInstance());
        list.load();
        ServerData data = list.get(server.address());
        return data != null ? data : new ServerData(server.name(), server.address(), ServerData.Type.OTHER);
    }

    static void onSessionEnded(SideServer server, Component reason) {
        InfoUtils.showInGameMessage(Message.MessageType.WARNING, TOAST_MILLIS, "lucidity.multi_server_chat.disconnected",
                server.name(), reason.getString());
    }

    static void notConnected(SideServer server) {
        InfoUtils.showInGameMessage(Message.MessageType.WARNING, TOAST_MILLIS, "lucidity.multi_server_chat.not_connected", server.name());
    }

    public static void sendFromChat(String message) {
        if (viewing != null) {
            viewing.send(message);
        }
    }

    public static void onChatClosed() {
        showMain();
    }

    private static void push(List<GuiMessage> messages, GuiMessage message) {
        messages.addFirst(message);
        while (messages.size() > SideServer.MAX_MESSAGES) {
            messages.removeLast();
        }
    }

    public static ChatComponent chat() {
        //? if >=26.2 {
        /*return Minecraft.getInstance().gui.hud.getChat();
        *///?} else {
        return Minecraft.getInstance().gui.getChat();
        //?}
    }

    private static int guiTicks() {
        //? if >=26.2 {
        /*return Minecraft.getInstance().gui.hud.getGuiTicks();
        *///?} else {
        return Minecraft.getInstance().gui.getGuiTicks();
        //?}
    }
}
