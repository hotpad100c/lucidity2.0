package ml.mypals.lucidity.features.multiServerChat;

import fi.dy.masa.malilib.gui.Message;
import ml.mypals.lucidity.mixin.features.multiServerChat.ClientboundMoveEntityPacketAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class SideWorld {
    private static final Set<PacketType<?>> WORLD_PACKETS = Set.of(
            GamePacketTypes.CLIENTBOUND_SET_HEALTH,
            GamePacketTypes.CLIENTBOUND_GAME_EVENT,
            GamePacketTypes.CLIENTBOUND_PLAYER_ABILITIES,
            GamePacketTypes.CLIENTBOUND_PLAYER_COMBAT_KILL,
            GamePacketTypes.CLIENTBOUND_RESPAWN,
            GamePacketTypes.CLIENTBOUND_PLAYER_INFO_UPDATE,
            GamePacketTypes.CLIENTBOUND_PLAYER_INFO_REMOVE,
            GamePacketTypes.CLIENTBOUND_ADD_ENTITY,
            GamePacketTypes.CLIENTBOUND_REMOVE_ENTITIES,
            GamePacketTypes.CLIENTBOUND_TELEPORT_ENTITY,
            GamePacketTypes.CLIENTBOUND_ENTITY_POSITION_SYNC,
            GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_POS,
            GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_POS_ROT,
            GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_ROT
    );
    static final Set<PacketType<?>> PACKETS = Stream.of(WORLD_PACKETS, SideInventory.PACKETS, SideTerrain.PACKETS)
            .flatMap(Set::stream).collect(Collectors.toUnmodifiableSet());
    private static final long DAMAGE_ALERT_MILLIS = 3000;
    private static final long INTERPOLATION_NANOS = 100_000_000L;

    public static final class Tracked {
        private final int id;
        private final @Nullable UUID uuid;
        private final EntityType<?> type;
        private final VecDeltaCodec codec = new VecDeltaCodec();
        private volatile Vec3 position;
        private volatile Vec3 previous;
        private volatile float yaw;
        private volatile float previousYaw;
        private volatile float pitch;
        private volatile long movedAt;

        private Tracked(int id, @Nullable UUID uuid, EntityType<?> type, Vec3 position, float yaw, float pitch) {
            this.id = id;
            this.uuid = uuid;
            this.type = type;
            this.yaw = yaw;
            this.previousYaw = yaw;
            this.pitch = pitch;
            this.previous = position;
            this.move(position);
        }

        private float progress() {
            return Math.min(1.0F, (System.nanoTime() - this.movedAt) / (float) INTERPOLATION_NANOS);
        }

        public Vec3 renderPosition() {
            return this.previous.lerp(this.position, this.progress());
        }

        public float renderYaw() {
            return Mth.rotLerp(this.progress(), this.previousYaw, this.yaw);
        }

        private void rotate(float yaw, float pitch) {
            this.previousYaw = this.renderYaw();
            this.yaw = yaw;
            this.pitch = pitch;
        }

        public float yaw() {
            return this.yaw;
        }

        public float pitch() {
            return this.pitch;
        }

        private void move(Vec3 position) {
            this.codec.setBase(position);
            this.previous = this.position == null ? position : this.renderPosition();
            this.position = position;
            this.movedAt = System.nanoTime();
        }

        public int id() {
            return this.id;
        }

        public EntityType<?> type() {
            return this.type;
        }

        public Vec3 position() {
            return this.position;
        }

        public boolean player() {
            //? if >=26.2 {
            /*return this.type == net.minecraft.world.entity.EntityTypes.PLAYER;
            *///?} else {
            return this.type == EntityType.PLAYER;
            //?}
        }

        public boolean hostile() {
            return this.type.getCategory() == MobCategory.MONSTER;
        }
    }

    private final SideServer server;
    private final SideInventory inventory;
    private final SideTerrain terrain;
    private final Map<Integer, Tracked> entities = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerNames = new ConcurrentHashMap<>();
    private volatile int playerId = -1;
    private volatile float health = 20;
    private volatile int food = 20;
    private volatile boolean dead;
    private volatile @Nullable Component deathMessage;
    private volatile @Nullable ResourceKey<Level> dimension;
    private volatile GameType gameType = GameType.SURVIVAL;
    private volatile boolean mayFly;
    private volatile boolean flying;
    private volatile float flyingSpeed = 0.05F;
    private volatile float walkingSpeed = 0.1F;
    private volatile Vec3 self = Vec3.ZERO;
    private volatile float yaw;
    private volatile float pitch;
    private volatile int corrections;
    private long lastDamageAlert;

    SideWorld(SideServer server, Consumer<Packet<?>> sender, Supplier<float[]> rotation) {
        this.server = server;
        this.inventory = new SideInventory(sender, rotation);
        this.terrain = new SideTerrain(sender);
    }

    public SideTerrain terrain() {
        return this.terrain;
    }

    public SideInventory inventory() {
        return this.inventory;
    }

    public float health() {
        return this.health;
    }

    public int food() {
        return this.food;
    }

    public boolean dead() {
        return this.dead;
    }

    public @Nullable Component deathMessage() {
        return this.deathMessage;
    }

    public GameType gameType() {
        return this.gameType;
    }

    public boolean mayFly() {
        return this.mayFly;
    }

    public boolean flying() {
        return this.flying;
    }

    public void setFlying(boolean flying) {
        this.flying = flying;
    }

    public float flyingSpeed() {
        return this.flyingSpeed;
    }

    public float walkingSpeed() {
        return this.walkingSpeed;
    }

    public @Nullable ResourceKey<Level> dimension() {
        return this.dimension;
    }

    public Vec3 self() {
        return this.self;
    }

    public Collection<Tracked> entities() {
        return this.entities.values();
    }

    public @Nullable String name(Tracked tracked) {
        return tracked.uuid == null ? null : this.playerNames.get(tracked.uuid);
    }

    void login(ClientboundLoginPacket packet, @Nullable RegistryAccess registries) {
        this.terrain.reset(packet.commonPlayerSpawnInfo().dimensionType().value(), registries);
        this.playerId = packet.playerId();
        this.dimension = packet.commonPlayerSpawnInfo().dimension();
        this.gameType = packet.commonPlayerSpawnInfo().gameType();
        this.entities.clear();
        this.dead = false;
    }

    void moveSelf(Vec3 position) {
        this.self = position;
    }

    void teleported(Vec3 position, float yaw, float pitch) {
        this.self = position;
        this.rotate(yaw, pitch);
        this.corrections++;
    }

    public int corrections() {
        return this.corrections;
    }

    void rotate(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public float yaw() {
        return this.yaw;
    }

    public float pitch() {
        return this.pitch;
    }

    void handle(Packet<?> packet) {
        switch (packet) {
            case ClientboundSetHealthPacket p -> this.setHealth(p.getHealth(), p.getFood());
            case ClientboundPlayerAbilitiesPacket p -> {
                this.mayFly = p.canFly();
                this.flying = p.isFlying();
                this.flyingSpeed = p.getFlyingSpeed();
                this.walkingSpeed = p.getWalkingSpeed();
            }
            case ClientboundGameEventPacket p -> {
                if (p.getEvent() == ClientboundGameEventPacket.CHANGE_GAME_MODE) {
                    this.gameType = GameType.byId((int) p.getParam());
                }
            }
            case ClientboundPlayerCombatKillPacket p -> {
                if (p.playerId() == this.playerId) {
                    this.dead = true;
                    this.deathMessage = p.message();
                    this.alert(Message.MessageType.ERROR, "death", p.message().getString());
                }
            }
            case ClientboundRespawnPacket p -> {
                this.dimension = p.commonPlayerSpawnInfo().dimension();
                this.gameType = p.commonPlayerSpawnInfo().gameType();
                this.terrain.reset(p.commonPlayerSpawnInfo().dimensionType().value(), null);
                this.entities.clear();
                this.dead = false;
            }
            case ClientboundPlayerInfoUpdatePacket p -> {
                for (ClientboundPlayerInfoUpdatePacket.Entry entry : p.newEntries()) {
                    if (entry.profile() != null) {
                        this.playerNames.put(entry.profileId(), entry.profile().name());
                    }
                }
            }
            case ClientboundPlayerInfoRemovePacket p -> p.profileIds().forEach(this.playerNames::remove);
            case ClientboundAddEntityPacket p -> this.addEntity(p);
            case ClientboundRemoveEntitiesPacket p -> {
                //? if >=26.3 {
                /*p.entityIds().forEach(this.entities::remove);
                *///?} else {
                p.getEntityIds().forEach(this.entities::remove);
                //?}
            }
            case ClientboundTeleportEntityPacket p -> {
                Tracked tracked = this.entities.get(p.id());
                if (tracked != null) {
                    PositionMoveRotation current = new PositionMoveRotation(tracked.position, Vec3.ZERO, tracked.yaw, tracked.pitch);
                    PositionMoveRotation moved = PositionMoveRotation.calculateAbsolute(current, p.change(), p.relatives());
                    tracked.move(moved.position());
                    tracked.rotate(moved.yRot(), moved.xRot());
                }
            }
            case ClientboundEntityPositionSyncPacket p -> {
                Tracked tracked = this.entities.get(p.id());
                if (tracked != null) {
                    //? if >=26.3 {
                    /*tracked.move(p.position().endPosition());
                    *///?} else {
                    tracked.move(p.values().position());
                    //?}
                }
            }
            case ClientboundMoveEntityPacket p -> {
                Tracked tracked = this.entities.get(((ClientboundMoveEntityPacketAccessor) p).lucidity$entityId());
                if (tracked != null && p.hasRotation()) {
                    tracked.rotate(p.getYRot(), p.getXRot());
                }
                if (tracked != null && p.hasPosition()) {
                    //? if >=26.3 {
                    /*tracked.move(p.getPositionDelta().decode(tracked.codec).endPosition());
                    *///?} else {
                    tracked.move(tracked.codec.decode(p.getXa(), p.getYa(), p.getZa()));
                    //?}
                }
            }
            default -> {
                if (!this.inventory.handle(packet)) {
                    this.terrain.handle(packet);
                }
            }
        }
    }

    private void setHealth(float health, int food) {
        float previous = this.health;
        this.health = health;
        this.food = food;
        if (health > 0) {
            this.dead = false;
        }
        long now = System.currentTimeMillis();
        if (health < previous && health > 0 && now - this.lastDamageAlert >= DAMAGE_ALERT_MILLIS) {
            this.lastDamageAlert = now;
            this.alert(Message.MessageType.WARNING, "damage", format(previous), format(health));
        }
    }

    private void addEntity(ClientboundAddEntityPacket packet) {
        if (packet.getId() == this.playerId) {
            return;
        }
        Vec3 position = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        Tracked tracked = new Tracked(packet.getId(), packet.getUUID(), packet.getType(), position, packet.getYRot(), packet.getXRot());
        this.entities.put(packet.getId(), tracked);
        if (tracked.player()) {
            String name = this.playerNames.getOrDefault(packet.getUUID(), packet.getUUID().toString());
            this.alert(Message.MessageType.WARNING, "player", name, format(position.distanceTo(this.self)));
        }
    }

    private void alert(Message.MessageType type, String key, Object... args) {
        Minecraft.getInstance().execute(() -> MultiServerChat.alert(this.server, type, "lucidity.multi_server_chat.alert." + key, args));
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
