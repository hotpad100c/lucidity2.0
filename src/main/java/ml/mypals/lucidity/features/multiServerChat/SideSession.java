package ml.mypals.lucidity.features.multiServerChat;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelPipeline;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import ml.mypals.lucidity.Lucidity;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessagesTracker;
import net.minecraft.network.chat.LocalChatSession;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.CommonPacketTypes;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;
import net.minecraft.network.protocol.configuration.ClientboundCodeOfConductPacket;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;
import net.minecraft.network.protocol.configuration.ClientboundSelectKnownPacks;
import net.minecraft.network.protocol.configuration.ClientboundUpdateEnabledFeaturesPacket;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.configuration.ServerboundAcceptCodeOfConductPacket;
import net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.CookiePacketTypes;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundChatAckPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.Crypt;
import net.minecraft.util.Util;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.security.PublicKey;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

final class SideSession implements InvocationHandler {
    enum Phase {CONNECTING, LOGIN, CONFIGURATION, PLAY}

    private static final int MIN_VIEW_DISTANCE = 2;
    private static final int ACK_THRESHOLD = 64;
    private static final int PING_TIMEOUT_SECONDS = 10;
    private static final Object COMMAND_SOURCE = new Object();
    private static final Set<PacketType<?>> PLAY_PACKETS = Set.of(
            CommonPacketTypes.CLIENTBOUND_KEEP_ALIVE,
            CommonPacketTypes.CLIENTBOUND_PING,
            CommonPacketTypes.CLIENTBOUND_DISCONNECT,
            CommonPacketTypes.CLIENTBOUND_TRANSFER,
            CommonPacketTypes.CLIENTBOUND_RESOURCE_PACK_PUSH,
            CookiePacketTypes.CLIENTBOUND_COOKIE_REQUEST,
            GamePacketTypes.CLIENTBOUND_LOGIN,
            GamePacketTypes.CLIENTBOUND_SYSTEM_CHAT,
            GamePacketTypes.CLIENTBOUND_PLAYER_CHAT,
            GamePacketTypes.CLIENTBOUND_DISGUISED_CHAT,
            GamePacketTypes.CLIENTBOUND_COMMANDS,
            GamePacketTypes.CLIENTBOUND_COMMAND_SUGGESTIONS,
            GamePacketTypes.CLIENTBOUND_PLAYER_POSITION,
            GamePacketTypes.CLIENTBOUND_START_CONFIGURATION
    );
    private static final IntSet PLAY_PACKET_IDS = playPacketIds();
    private static final GameProtocols.Context PROTOCOL_CONTEXT = new GameProtocols.Context() {
        @Override
        public boolean hasInfiniteMaterials() {
            return false;
        }

        public boolean canUseCommandBlocks() {
            return false;
        }
    };

    final TrafficMeter traffic = new TrafficMeter();
    final PlayPacketFilter filter = new PlayPacketFilter();
    final SideWorld world;
    private final SideServer server;
    private final String address;
    private final boolean transferred;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final Object chatLock = new Object();
    private volatile Phase phase = Phase.CONNECTING;
    private volatile @Nullable Connection connection;
    private volatile boolean closing;
    private volatile boolean transferring;
    private volatile boolean encrypted;
    private volatile @Nullable String serverVersion;
    private volatile boolean translated;
    private volatile CommandDispatcher<Object> commands = new CommandDispatcher<>();
    private int suggestionsId = -1;
    private @Nullable CompletableFuture<Suggestions> pendingSuggestions;
    private final ClientboundCommandsPacket.NodeBuilder<Object> nodeBuilder = new ClientboundCommandsPacket.NodeBuilder<>() {
        @Override
        public ArgumentBuilder<Object, ?> createLiteral(String id) {
            return LiteralArgumentBuilder.literal(id);
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public ArgumentBuilder<Object, ?> createArgument(String id, ArgumentType<?> type, @Nullable Identifier suggestionId) {
            RequiredArgumentBuilder<Object, ?> argument = RequiredArgumentBuilder.argument(id, type);
            if (suggestionId != null) {
                SuggestionProvider<SharedSuggestionProvider> provider = SuggestionProviders.getProvider(suggestionId);
                argument.suggests(provider == SuggestionProviders.ASK_SERVER
                        ? (context, builder) -> SideSession.this.askServer(context)
                        : (SuggestionProvider) provider);
            }
            return argument;
        }

        @Override
        public ArgumentBuilder<Object, ?> configure(ArgumentBuilder<Object, ?> builder, boolean executable, boolean restricted) {
            if (executable) {
                builder.executes(context -> 0);
            }
            return builder;
        }
    };
    private @Nullable GameProfile profile;
    private SideRegistries registryData = new SideRegistries();
    private FeatureFlagSet enabledFeatures = FeatureFlags.DEFAULT_FLAGS;
    private RegistryAccess.@Nullable Frozen registries;
    private PositionMoveRotation position = new PositionMoveRotation(Vec3.ZERO, Vec3.ZERO, 0, 0);
    private LastSeenMessagesTracker lastSeen = new LastSeenMessagesTracker(20);
    private @Nullable CompletableFuture<Optional<ProfileKeyPair>> keyPairFuture;
    private @Nullable LocalChatSession chatSession;
    private SignedMessageChain.Encoder encoder = SignedMessageChain.Encoder.UNSIGNED;

    SideSession(SideServer server, String address, boolean transferred) {
        this.server = server;
        this.world = new SideWorld(server, this::send, () -> new float[]{this.position.yRot(), this.position.xRot()});
        this.address = address;
        this.transferred = transferred;
    }

    private static IntSet playPacketIds() {
        IntSet ids = new IntOpenHashSet();
        GameProtocols.CLIENTBOUND_TEMPLATE.details().listPackets((type, id) -> {
            if (PLAY_PACKETS.contains(type) || SideWorld.PACKETS.contains(type)) {
                ids.add(id);
            }
        });
        return ids;
    }

    Phase phase() {
        return this.phase;
    }

    boolean online() {
        return this.phase == Phase.PLAY && this.connection != null && this.connection.isConnected();
    }

    void start() {
        Thread thread = new Thread(this::connect, "Lucidity Side Connector " + this.address);
        thread.setDaemon(true);
        thread.start();
    }

    private void connect() {
        try {
            Optional<InetSocketAddress> resolved = ServerNameResolver.DEFAULT.resolveAddress(ServerAddress.parseString(this.address))
                    .map(ResolvedServerAddress::asInetSocketAddress);
            if (resolved.isEmpty()) {
                this.fail(Component.translatable("lucidity.multi_server_chat.unknown_host"));
                return;
            }
            InetSocketAddress target = resolved.get();
            ServerStatus.@Nullable Version reported = this.ping(target);
            ViaFabricPlusBridge.@Nullable Version translation = null;
            if (reported != null) {
                if (reported.protocol() != SharedConstants.getProtocolVersion()) {
                    translation = ViaFabricPlusBridge.version(reported.protocol());
                    if (translation == null) {
                        this.fail(Component.translatable(ViaFabricPlusBridge.installed()
                                ? "lucidity.multi_server_chat.unsupported_version"
                                : "lucidity.multi_server_chat.version_mismatch", reported.name()));
                        return;
                    }
                    String name = translation.name();
                    this.minecraft.execute(() -> this.server.warnTranslated(this, name));
                }
                this.translated = translation != null;
                this.serverVersion = translation != null ? translation.name() : reported.name();
            }
            if (this.closing) {
                return;
            }
            Connection connection = new Connection(PacketFlow.CLIENTBOUND);
            ViaFabricPlusBridge.target(connection, translation);
            ChannelFuture future = Connection.connect(target, EventLoopGroupHolder.remote(this.minecraft.options.useNativeTransport()), connection);
            future.syncUninterruptibly();
            ChannelPipeline pipeline = future.channel().pipeline();
            pipeline.addFirst("lucidity_traffic", this.traffic);
            pipeline.addBefore("inbound_config", "lucidity_filter", this.filter);
            this.connection = connection;
            if (this.closing) {
                connection.disconnect(Component.translatable("lucidity.multi_server_chat.closed"));
                return;
            }
            this.phase = Phase.LOGIN;
            connection.initiateServerboundPlayConnection(target.getHostName(), target.getPort(),
                    LoginProtocols.SERVERBOUND, LoginProtocols.CLIENTBOUND, this.listener(ClientLoginPacketListener.class), this.transferred);
            User user = this.minecraft.getUser();
            connection.send(new ServerboundHelloPacket(user.getName(), user.getProfileId()));
        } catch (Exception e) {
            Lucidity.LOGGER.warn("Couldn't connect side chat to {}", this.address, e);
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            this.fail(Component.translatable("disconnect.genericReason", String.valueOf(cause.getMessage())));
        }
    }

    private ServerStatus.@Nullable Version ping(InetSocketAddress target) {
        CompletableFuture<ServerStatus> status = new CompletableFuture<>();
        Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        ViaFabricPlusBridge.target(connection, null);
        Connection.connect(target, EventLoopGroupHolder.remote(this.minecraft.options.useNativeTransport()), connection).syncUninterruptibly();
        try {
            connection.initiateServerboundStatusConnection(target.getHostName(), target.getPort(), statusListener(status));
            connection.send(ServerboundStatusRequestPacket.INSTANCE);
            return status.get(PING_TIMEOUT_SECONDS, TimeUnit.SECONDS).version().orElse(null);
        } catch (Exception e) {
            Lucidity.LOGGER.warn("Couldn't read the version of side chat server {}", this.address, e);
            return null;
        } finally {
            connection.disconnect(Component.empty());
        }
    }

    private static ClientStatusPacketListener statusListener(CompletableFuture<ServerStatus> status) {
        return (ClientStatusPacketListener) Proxy.newProxyInstance(ClientStatusPacketListener.class.getClassLoader(),
                new Class<?>[]{ClientStatusPacketListener.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "handleStatusResponse" -> {
                        status.complete(((ClientboundStatusResponsePacket) args[0]).status());
                        yield null;
                    }
                    case "isAcceptingMessages" -> true;
                    case "onDisconnect", "onPacketError" -> {
                        status.completeExceptionally(new IllegalStateException("Status ping ended without a response"));
                        yield null;
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "LucidityStatusListener";
                    default -> method.isDefault() ? InvocationHandler.invokeDefault(proxy, method, args) : null;
                });
    }

    @Nullable String serverVersion() {
        return this.serverVersion;
    }

    boolean translated() {
        return this.translated;
    }

    private void fail(Component reason) {
        this.closing = true;
        this.minecraft.execute(() -> this.server.onSessionEnded(this, reason));
    }

    void close() {
        this.closing = true;
        Connection connection = this.connection;
        if (connection != null) {
            connection.disconnect(Component.translatable("lucidity.multi_server_chat.closed"));
        } else {
            this.server.onSessionEnded(this, Component.translatable("lucidity.multi_server_chat.closed"));
        }
    }

    void tick() {
        Connection connection = this.connection;
        if (connection == null) {
            return;
        }
        long start = System.nanoTime();
        if (connection.isConnected()) {
            connection.tick();
        } else {
            connection.handleDisconnection();
        }
        this.tickChatSession();
        if (this.online()) {
            this.send(ServerboundClientTickEndPacket.INSTANCE);
        }
        this.traffic.mainThreadNanos.add(System.nanoTime() - start);
    }

    private void tickChatSession() {
        if (this.phase != Phase.PLAY) {
            return;
        }
        ProfileKeyPairManager keys = this.minecraft.getProfileKeyPairManager();
        if (this.chatSession != null && this.keyPairFuture == null && keys.shouldRefreshKeyPair()) {
            this.keyPairFuture = keys.prepareKeyPair();
        }
        if (this.keyPairFuture != null && this.keyPairFuture.isDone()) {
            this.keyPairFuture.join().ifPresent(this::setKeyPair);
            this.keyPairFuture = null;
        }
    }

    private void setKeyPair(ProfileKeyPair keyPair) {
        if (this.profile == null || !this.minecraft.isLocalPlayer(this.profile.id())) {
            return;
        }
        if (this.chatSession != null && this.chatSession.keyPair().equals(keyPair)) {
            return;
        }
        this.chatSession = LocalChatSession.create(keyPair);
        this.encoder = this.chatSession.createMessageEncoder(this.profile.id());
        this.send(new ServerboundChatSessionUpdatePacket(this.chatSession.asRemote().asData()));
    }

    void move(Vec3 position, float yaw, float pitch, boolean onGround, boolean horizontalCollision) {
        this.position = new PositionMoveRotation(position, Vec3.ZERO, yaw, pitch);
        this.world.moveSelf(position);
        this.world.rotate(yaw, pitch);
        this.send(new ServerboundMovePlayerPacket.PosRot(position.x, position.y, position.z, yaw, pitch, onGround, horizontalCollision));
    }

    void sendPacket(Packet<?> packet) {
        this.send(packet);
    }

    void input(Input input) {
        this.send(new ServerboundPlayerInputPacket(input));
    }

    CommandDispatcher<Object> commands() {
        return this.commands;
    }

    private CompletableFuture<Suggestions> askServer(CommandContext<Object> context) {
        if (this.pendingSuggestions != null) {
            this.pendingSuggestions.cancel(false);
        }
        CompletableFuture<Suggestions> future = new CompletableFuture<>();
        this.pendingSuggestions = future;
        this.send(new ServerboundCommandSuggestionPacket(++this.suggestionsId, context.getInput()));
        return future;
    }

    private void completeSuggestions(ClientboundCommandSuggestionsPacket packet) {
        Suggestions suggestions = packet.toSuggestions();
        this.minecraft.execute(() -> {
            if (packet.id() == this.suggestionsId && this.pendingSuggestions != null) {
                this.pendingSuggestions.complete(suggestions);
                this.pendingSuggestions = null;
            }
        });
    }

    void respawn() {
        this.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
    }

    void sendChat(String content) {
        Instant timeStamp = Instant.now();
        long salt = Crypt.SaltSupplier.getLong();
        LastSeenMessagesTracker.Update update;
        synchronized (this.chatLock) {
            update = this.lastSeen.generateAndApplyUpdate();
        }
        MessageSignature signature = this.encoder.pack(new SignedMessageBody(content, timeStamp, salt, update.lastSeen()));
        //? if >=26.3 {
        /*this.send(new ServerboundChatPacket(content, timeStamp, salt, Optional.ofNullable(signature), update.update()));
        *///?} else {
        this.send(new ServerboundChatPacket(content, timeStamp, salt, signature, update.update()));
        //?}
    }

    void sendCommand(String command) {
        SignableCommand<Object> signable = SignableCommand.of(this.commands.parse(command, COMMAND_SOURCE));
        if (signable.arguments().isEmpty()) {
            this.send(new ServerboundChatCommandPacket(command));
            return;
        }
        Instant timeStamp = Instant.now();
        long salt = Crypt.SaltSupplier.getLong();
        LastSeenMessagesTracker.Update update;
        synchronized (this.chatLock) {
            update = this.lastSeen.generateAndApplyUpdate();
        }
        ArgumentSignatures signatures = ArgumentSignatures.signCommand(signable,
                argument -> this.encoder.pack(new SignedMessageBody(argument, timeStamp, salt, update.lastSeen())));
        this.send(new ServerboundChatCommandSignedPacket(command, timeStamp, salt, signatures, update.update()));
    }

    private void send(Packet<?> packet) {
        Connection connection = this.connection;
        if (connection != null && connection.isConnected()) {
            connection.send(packet);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T listener(Class<T> type) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, this);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        switch (method.getName()) {
            case "isAcceptingMessages":
                return this.connection != null && this.connection.isConnected();
            case "onDisconnect":
                this.onDisconnect((DisconnectionDetails) args[0]);
                return null;
            case "onPacketError":
                Lucidity.LOGGER.warn("Side chat {} failed to handle {}", this.address, args[0], (Throwable) args[1]);
                this.connection.disconnect(Component.translatable("disconnect.packetError"));
                return null;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "toString":
                return "LuciditySideListener[" + this.address + "]";
            default:
                break;
        }
        if (args != null && args.length == 1 && args[0] instanceof Packet<?> packet && method.getName().startsWith("handle")) {
            this.traffic.handledPackets.increment();
            this.handle(packet);
            return null;
        }
        if (method.isDefault()) {
            return InvocationHandler.invokeDefault(proxy, method, args);
        }
        return null;
    }

    private void onDisconnect(DisconnectionDetails details) {
        this.closing = true;
        if (!this.transferring) {
            this.server.onSessionEnded(this, details.reason());
        }
    }

    private void handle(Packet<?> packet) {
        Connection connection = this.connection;
        switch (packet) {
            case ClientboundKeepAlivePacket p -> connection.send(new ServerboundKeepAlivePacket(p.getId()));
            case ClientboundPingPacket p -> connection.send(new ServerboundPongPacket(p.getId()));
            case ClientboundDisconnectPacket p -> connection.disconnect(p.reason());
            case ClientboundLoginDisconnectPacket p -> connection.disconnect(p.reason());
            case ClientboundCookieRequestPacket p -> connection.send(new ServerboundCookieResponsePacket(p.key(), null));
            case ClientboundResourcePackPushPacket p ->
                    connection.send(new ServerboundResourcePackPacket(p.id(), ServerboundResourcePackPacket.Action.DECLINED));
            case ClientboundTransferPacket p -> this.transfer(p.host(), p.port());
            case ClientboundHelloPacket p -> this.handleHello(p);
            case ClientboundLoginCompressionPacket p -> connection.setupCompression(p.getCompressionThreshold(), false);
            case ClientboundCustomQueryPacket p -> connection.send(new ServerboundCustomQueryAnswerPacket(p.transactionId(), null));
            case ClientboundLoginFinishedPacket p -> this.handleLoginFinished(p);
            case ClientboundSelectKnownPacks p -> connection.send(new ServerboundSelectKnownPacks(List.of()));
            case ClientboundRegistryDataPacket p -> this.registryData.appendContents(p.registry(), p.entries());
            case ClientboundUpdateTagsPacket p -> {
                if (this.phase == Phase.CONFIGURATION) {
                    //? if >=26.3 {
                    /*this.registryData.appendTags(p.tags());
                    *///?} else {
                    this.registryData.appendTags(p.getTags());
                    //?}
                }
            }
            case ClientboundUpdateEnabledFeaturesPacket p -> this.enabledFeatures = FeatureFlags.REGISTRY.fromNames(p.features());
            case ClientboundCodeOfConductPacket p -> this.handleCodeOfConduct(p.codeOfConduct());
            case ClientboundFinishConfigurationPacket p -> this.finishConfiguration();
            case ClientboundLoginPacket p -> this.handleLogin(p);
            case ClientboundSystemChatPacket p -> {
                if (!p.overlay()) {
                    this.deliver(p.content(), false);
                }
            }
            case ClientboundPlayerChatPacket p -> this.handlePlayerChat(p);
            case ClientboundDisguisedChatPacket p -> this.deliver(p.chatType().decorate(p.message()), true);
            case ClientboundCommandsPacket p -> this.handleCommands(p);
            case ClientboundCommandSuggestionsPacket p -> this.completeSuggestions(p);
            case ClientboundPlayerPositionPacket p -> this.handleTeleport(p);
            case ClientboundStartConfigurationPacket p -> this.startConfiguration();
            default -> {
                this.world.handle(packet);
                if (packet instanceof ClientboundRespawnPacket) {
                    this.send(new ServerboundPlayerLoadedPacket());
                }
            }
        }
    }

    private void handleHello(ClientboundHelloPacket packet) {
        Cipher decrypt;
        Cipher encrypt;
        String digest;
        ServerboundKeyPacket keyPacket;
        try {
            SecretKey secretKey = Crypt.generateSecretKey();
            PublicKey publicKey = packet.getPublicKey();
            digest = new BigInteger(Crypt.digestData(packet.getServerId(), publicKey, secretKey)).toString(16);
            decrypt = Crypt.getCipher(Cipher.DECRYPT_MODE, secretKey);
            encrypt = Crypt.getCipher(Cipher.ENCRYPT_MODE, secretKey);
            keyPacket = new ServerboundKeyPacket(secretKey, publicKey, packet.getChallenge());
        } catch (Exception e) {
            throw new IllegalStateException("Protocol error", e);
        }

        if (!packet.shouldAuthenticate()) {
            this.enableEncryption(keyPacket, decrypt, encrypt);
            return;
        }
        Util.ioPool().execute(() -> {
            User user = this.minecraft.getUser();
            try {
                this.minecraft.services().sessionService().joinServer(user.getProfileId(), user.getAccessToken(), digest);
            } catch (AuthenticationException e) {
                this.connection.disconnect(Component.translatable("disconnect.loginFailedInfo", String.valueOf(e.getMessage())));
                return;
            }
            this.enableEncryption(keyPacket, decrypt, encrypt);
        });
    }

    private void enableEncryption(ServerboundKeyPacket keyPacket, Cipher decrypt, Cipher encrypt) {
        Connection connection = this.connection;
        this.encrypted = true;
        connection.send(keyPacket, PacketSendListener.thenRun(() -> connection.setEncryptionKey(decrypt, encrypt)));
    }

    private void handleLoginFinished(ClientboundLoginFinishedPacket packet) {
        Connection connection = this.connection;
        this.profile = packet.gameProfile();
        this.enterConfiguration();
        connection.send(ServerboundLoginAcknowledgedPacket.INSTANCE);
        connection.setupOutboundProtocol(ConfigurationProtocols.SERVERBOUND);
        connection.send(new ServerboundCustomPayloadPacket(new BrandPayload(ClientBrandRetriever.getClientModName())));
        connection.send(new ServerboundClientInformationPacket(this.clientInformation()));
    }

    private ClientInformation clientInformation() {
        ClientInformation base = this.minecraft.options.buildPlayerInformation();
        return new ClientInformation(base.language(), MIN_VIEW_DISTANCE, base.chatVisibility(), base.chatColors(),
                base.modelCustomisation(), base.mainHand(), base.textFilteringEnabled(), base.allowsListing(), base.particleStatus());
    }

    private void enterConfiguration() {
        this.phase = Phase.CONFIGURATION;
        this.registryData = new SideRegistries();
        this.filter.allow(null);
        this.connection.setupInboundProtocol(ConfigurationProtocols.CLIENTBOUND, this.listener(ClientConfigurationPacketListener.class));
    }

    private void handleCodeOfConduct(String codeOfConduct) {
        this.minecraft.execute(() -> {
            if (this.server.hasAcceptedCodeOfConduct(codeOfConduct)) {
                this.send(ServerboundAcceptCodeOfConductPacket.INSTANCE);
            } else {
                this.connection.disconnect(Component.translatable("lucidity.multi_server_chat.code_of_conduct"));
            }
        });
    }

    private void finishConfiguration() {
        Connection connection = this.connection;
        SideRegistries collected = this.registryData;
        Util.ioPool().execute(() -> {
            try {
                RegistryAccess.Frozen registries = collected.load();
                this.registries = registries;
                this.filter.allow(PLAY_PACKET_IDS);
                connection.setupInboundProtocol(GameProtocols.CLIENTBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(registries)),
                        this.listener(ClientGamePacketListener.class));
                connection.send(ServerboundFinishConfigurationPacket.INSTANCE);
                connection.setupOutboundProtocol(GameProtocols.SERVERBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(registries), PROTOCOL_CONTEXT));
            } catch (Exception e) {
                Lucidity.LOGGER.warn("Side chat {} couldn't load the server's registries", this.address, e);
                connection.disconnect(Component.translatable("disconnect.genericReason", String.valueOf(e.getMessage())));
            }
        });
    }

    private void startConfiguration() {
        this.sendChatAcknowledgement();
        this.enterConfiguration();
        this.connection.send(ServerboundConfigurationAcknowledgedPacket.INSTANCE);
        this.connection.setupOutboundProtocol(ConfigurationProtocols.SERVERBOUND);
    }

    private void handleLogin(ClientboundLoginPacket packet) {
        this.world.login(packet, this.registries);
        this.send(new ServerboundPlayerLoadedPacket());
        synchronized (this.chatLock) {
            this.lastSeen = new LastSeenMessagesTracker(20);
        }
        this.phase = Phase.PLAY;
        boolean encrypted = this.encrypted;
        this.minecraft.execute(() -> {
            this.chatSession = null;
            this.encoder = SignedMessageChain.Encoder.UNSIGNED;
            this.keyPairFuture = encrypted ? this.minecraft.getProfileKeyPairManager().prepareKeyPair() : null;
            this.server.onOnline(this);
        });
    }

    private void handlePlayerChat(ClientboundPlayerChatPacket packet) {
        //? if >=26.3 {
        /*Component content = packet.unsignedContent().orElseGet(() -> Component.literal(packet.body().content()));
        MessageSignature signature = packet.signature().orElse(null);
        *///?} else {
        Component content = packet.unsignedContent() != null ? packet.unsignedContent() : Component.literal(packet.body().content());
        MessageSignature signature = packet.signature();
        //?}
        this.deliver(packet.chatType().decorate(content), true);
        if (signature == null) {
            return;
        }
        synchronized (this.chatLock) {
            if (this.lastSeen.addPending(signature, true) && this.lastSeen.offset() > ACK_THRESHOLD) {
                this.sendChatAcknowledgement();
            }
        }
    }

    private void sendChatAcknowledgement() {
        synchronized (this.chatLock) {
            int offset = this.lastSeen.getAndClearOffset();
            if (offset > 0) {
                this.send(new ServerboundChatAckPacket(offset));
            }
        }
    }

    private void handleCommands(ClientboundCommandsPacket packet) {
        RegistryAccess.Frozen registries = this.registries;
        if (registries == null) {
            return;
        }
        try {
            this.commands = new CommandDispatcher<>(packet.getRoot(CommandBuildContext.simple(registries, this.enabledFeatures), this.nodeBuilder));
        } catch (RuntimeException e) {
            Lucidity.LOGGER.warn("Side chat {} sent a command tree that couldn't be read", this.address, e);
        }
    }

    private void handleTeleport(ClientboundPlayerPositionPacket packet) {
        this.position = PositionMoveRotation.calculateAbsolute(this.position, packet.change(), packet.relatives());
        this.world.teleported(this.position.position(), this.position.yRot(), this.position.xRot());
        //? if >=26.3 {
        /*Vec3 at = this.position.position();
        this.send(new ServerboundAcceptTeleportationPacket(packet.id(), at.x, at.y, at.z, this.position.yRot(), this.position.xRot()));
        *///?} else {
        this.send(new ServerboundAcceptTeleportationPacket(packet.id()));
        //?}
    }

    private void transfer(String host, int port) {
        this.transferring = true;
        this.closing = true;
        this.minecraft.execute(() -> this.server.transfer(this, host + ":" + port));
        this.connection.disconnect(Component.translatable("lucidity.multi_server_chat.transferring"));
    }

    private void deliver(Component message, boolean player) {
        this.minecraft.execute(() -> {
            long start = System.nanoTime();
            this.server.receive(this, message, player);
            this.traffic.mainThreadNanos.add(System.nanoTime() - start);
        });
    }
}
