package ml.mypals.lucidity.features.undoRedo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundBlockEntityTagQueryPacket;
import net.minecraft.network.protocol.game.ServerboundEntityTagQueryPacket;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntFunction;

public final class TagQueries {
    // Far above DebugQueryHandler's own counter so F3+I answers never land here.
    private static int nextId = 0x4C550000;
    private static final Map<Integer, Consumer<@Nullable CompoundTag>> waiting = new HashMap<>();

    private TagQueries() {
    }

    public static boolean entity(int entityId, Consumer<@Nullable CompoundTag> callback) {
        return send(callback, id -> new ServerboundEntityTagQueryPacket(id, entityId));
    }

    public static boolean blockEntity(BlockPos pos, Consumer<@Nullable CompoundTag> callback) {
        return send(callback, id -> new ServerboundBlockEntityTagQueryPacket(id, pos));
    }

    private static boolean send(Consumer<@Nullable CompoundTag> callback, IntFunction<Packet<ServerGamePacketListener>> packet) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return false;
        int id = nextId++;
        waiting.put(id, callback);
        connection.send(packet.apply(id));
        return true;
    }

    public static boolean handle(int transactionId, @Nullable CompoundTag tag) {
        Consumer<@Nullable CompoundTag> callback = waiting.remove(transactionId);
        if (callback == null) return false;
        callback.accept(tag);
        return true;
    }

    public static void clear() {
        waiting.clear();
    }
}
