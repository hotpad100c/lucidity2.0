package ml.mypals.lucidity.features.multiServerChat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SideServer {
    public enum Status {OFFLINE, CONNECTING, LOGGING_IN, CONFIGURING, ONLINE}

    public record Stats(double bytesInPerSecond, double bytesOutPerSecond, double packetsPerSecond, double droppedPerSecond,
                        double networkMillisPerSecond, double mainMillisPerSecond, long totalBytesIn, long totalBytesOut,
                        long totalDropped, long totalDroppedBytes) {
        static final Stats EMPTY = new Stats(0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    private static final int SAMPLE_TICKS = 20;
    static final int MAX_MESSAGES = 100;

    private final String address;
    private final String name;
    final List<GuiMessage> messages = new ArrayList<>();
    private @Nullable SideSession session;
    private @Nullable Component lastDisconnect;
    private int unread;
    private long onlineSince;
    private Stats stats = Stats.EMPTY;
    private int sampleTicks;
    private long[] lastSample = new long[6];
    private long lastSampleNanos;

    SideServer(String address, String name) {
        this.address = address;
        this.name = name;
    }

    public String address() {
        return this.address;
    }

    public String name() {
        return this.name;
    }

    public Status status() {
        SideSession session = this.session;
        if (session == null) {
            return Status.OFFLINE;
        }
        return switch (session.phase()) {
            case CONNECTING -> Status.CONNECTING;
            case LOGIN -> Status.LOGGING_IN;
            case CONFIGURATION -> Status.CONFIGURING;
            case PLAY -> session.online() ? Status.ONLINE : Status.CONFIGURING;
        };
    }

    public boolean connected() {
        return this.session != null;
    }

    public @Nullable String version() {
        SideSession session = this.session;
        return session != null ? session.serverVersion() : null;
    }

    public boolean translated() {
        SideSession session = this.session;
        return session != null && session.translated();
    }

    public @Nullable SideWorld world() {
        SideSession session = this.session;
        return session != null && session.phase() == SideSession.Phase.PLAY ? session.world : null;
    }

    public void move(Vec3 position, float yaw, float pitch, boolean onGround, boolean horizontalCollision) {
        SideSession session = this.session;
        if (session != null && session.online()) {
            session.move(position, yaw, pitch, onGround, horizontalCollision);
        }
    }

    public @Nullable CommandDispatcher<Object> commands() {
        SideSession session = this.session;
        return session != null && session.online() ? session.commands() : null;
    }

    public void send(Packet<?> packet) {
        SideSession session = this.session;
        if (session != null && session.online()) {
            session.sendPacket(packet);
        }
    }

    public void input(Input input) {
        SideSession session = this.session;
        if (session != null && session.online()) {
            session.input(input);
        }
    }

    public void respawn() {
        SideSession session = this.session;
        if (session != null && session.online()) {
            session.respawn();
        }
    }

    public @Nullable Component lastDisconnect() {
        return this.lastDisconnect;
    }

    public int unread() {
        return this.unread;
    }

    public List<GuiMessage> history() {
        return Collections.unmodifiableList(this.messages);
    }

    void clearUnread() {
        this.unread = 0;
    }

    public long onlineMillis() {
        return this.status() == Status.ONLINE ? System.currentTimeMillis() - this.onlineSince : 0;
    }

    public Stats stats() {
        return this.stats;
    }

    public void connect() {
        if (this.session != null) {
            return;
        }
        this.startSession(this.address, false);
    }

    public void disconnect() {
        SideSession session = this.session;
        if (session != null) {
            session.close();
        }
    }

    private void startSession(String address, boolean transferred) {
        this.lastDisconnect = null;
        this.stats = Stats.EMPTY;
        this.lastSample = new long[6];
        this.lastSampleNanos = System.nanoTime();
        this.sampleTicks = 0;
        this.session = new SideSession(this, address, transferred);
        this.session.start();
    }

    void transfer(SideSession from, String address) {
        if (this.session == from) {
            this.session = null;
            this.startSession(address, true);
        }
    }

    void onSessionEnded(SideSession ended, Component reason) {
        if (this.session != ended) {
            return;
        }
        this.session = null;
        this.lastDisconnect = reason;
        this.stats = Stats.EMPTY;
        MultiServerChat.onSessionEnded(this, reason);
    }

    void onOnline(SideSession online) {
        if (this.session == online) {
            this.onlineSince = System.currentTimeMillis();
        }
    }

    void receive(SideSession from, Component message, boolean player) {
        if (this.session == from) {
            MultiServerChat.receive(this, message, player);
        }
    }

    void warnTranslated(SideSession from, String version) {
        if (this.session == from) {
            MultiServerChat.warnTranslated(this, version);
        }
    }

    void addUnread() {
        this.unread++;
    }

    boolean hasAcceptedCodeOfConduct(String codeOfConduct) {
        ServerList list = new ServerList(Minecraft.getInstance());
        list.load();
        ServerData data = list.get(this.address);
        return data != null && data.hasAcceptedCodeOfConduct(codeOfConduct);
    }

    public void send(String message) {
        SideSession session = this.session;
        if (session == null || !session.online()) {
            MultiServerChat.notConnected(this);
            return;
        }
        if (message.startsWith("/")) {
            session.sendCommand(message.substring(1));
        } else {
            session.sendChat(message);
        }
    }

    void tick() {
        SideSession session = this.session;
        if (session == null) {
            return;
        }
        session.tick();
        if (++this.sampleTicks >= SAMPLE_TICKS) {
            this.sample(session);
        }
    }

    private void sample(SideSession session) {
        long now = System.nanoTime();
        double seconds = Math.max(1e-3, (now - this.lastSampleNanos) / 1e9);
        long[] current = {
                session.traffic.bytesIn.sum(),
                session.traffic.bytesOut.sum(),
                session.traffic.handledPackets.sum(),
                session.filter.dropped.sum(),
                session.traffic.networkNanos.sum(),
                session.traffic.mainThreadNanos.sum()
        };
        long[] last = this.lastSample;
        this.stats = new Stats(
                (current[0] - last[0]) / seconds,
                (current[1] - last[1]) / seconds,
                (current[2] - last[2]) / seconds,
                (current[3] - last[3]) / seconds,
                (current[4] - last[4]) / 1e6 / seconds,
                (current[5] - last[5]) / 1e6 / seconds,
                current[0],
                current[1],
                current[3],
                session.filter.droppedBytes.sum()
        );
        this.lastSample = current;
        this.lastSampleNanos = now;
        this.sampleTicks = 0;
    }
}
