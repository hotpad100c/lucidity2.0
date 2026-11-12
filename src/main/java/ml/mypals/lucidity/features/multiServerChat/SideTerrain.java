package ml.mypals.lucidity.features.multiServerChat;

import ml.mypals.lucidity.Lucidity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class SideTerrain {
    static final Set<PacketType<?>> PACKETS = Set.of(
            GamePacketTypes.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT,
            GamePacketTypes.CLIENTBOUND_FORGET_LEVEL_CHUNK,
            GamePacketTypes.CLIENTBOUND_BLOCK_UPDATE,
            GamePacketTypes.CLIENTBOUND_SECTION_BLOCKS_UPDATE,
            GamePacketTypes.CLIENTBOUND_CHUNK_BATCH_FINISHED
    );
    private static final float DESIRED_CHUNKS_PER_TICK = 5;
    private static final int UNKNOWN_HEIGHT = Integer.MIN_VALUE;

    private static final class Chunk {
        private final LevelChunkSection[] sections;
        private final MapColor[] colors = new MapColor[256];
        private final int[] heights = new int[256];

        private Chunk(LevelChunkSection[] sections) {
            this.sections = sections;
        }
    }

    private final Consumer<Packet<?>> sender;
    private final Map<Long, Chunk> chunks = new ConcurrentHashMap<>();
    private @Nullable PalettedContainerFactory factory;
    private int minY;
    private int sectionCount;

    SideTerrain(Consumer<Packet<?>> sender) {
        this.sender = sender;
    }

    void reset(DimensionType dimension, @Nullable RegistryAccess registries) {
        this.chunks.clear();
        this.minY = dimension.minY();
        this.sectionCount = dimension.height() >> 4;
        if (registries != null) {
            this.factory = PalettedContainerFactory.create(registries);
        }
    }

    public boolean empty() {
        return this.chunks.isEmpty();
    }

    boolean handle(Packet<?> packet) {
        switch (packet) {
            case ClientboundLevelChunkWithLightPacket p -> this.load(p);
            case ClientboundForgetLevelChunkPacket p -> this.chunks.remove(p.pos().pack());
            case ClientboundBlockUpdatePacket p -> this.setBlock(p.getPos(), p.getBlockState());
            case ClientboundSectionBlocksUpdatePacket p -> p.runUpdates(this::setBlock);
            case ClientboundChunkBatchFinishedPacket p -> this.sender.accept(new ServerboundChunkBatchReceivedPacket(DESIRED_CHUNKS_PER_TICK));
            default -> {
                return false;
            }
        }
        return true;
    }

    private void load(ClientboundLevelChunkWithLightPacket packet) {
        PalettedContainerFactory factory = this.factory;
        if (factory == null) {
            return;
        }
        //? if >=26.3 {
        /*int chunkX = packet.x();
        int chunkZ = packet.z();
        FriendlyByteBuf buffer = packet.chunkData().getReadBuffer();
        *///?} else {
        int chunkX = packet.getX();
        int chunkZ = packet.getZ();
        FriendlyByteBuf buffer = packet.getChunkData().getReadBuffer();
        //?}
        LevelChunkSection[] sections = new LevelChunkSection[this.sectionCount];
        try {
            for (int index = 0; index < sections.length; index++) {
                sections[index] = new LevelChunkSection(factory);
                sections[index].read(buffer);
            }
        } catch (RuntimeException e) {
            Lucidity.LOGGER.warn("Side chat couldn't read chunk {}, {}", chunkX, chunkZ, e);
            return;
        }
        Chunk chunk = new Chunk(sections);
        for (int column = 0; column < 256; column++) {
            this.updateColumn(chunk, column & 15, column >> 4);
        }
        this.chunks.put(ChunkPos.pack(chunkX, chunkZ), chunk);
    }

    private void setBlock(BlockPos pos, BlockState state) {
        Chunk chunk = this.chunks.get(ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4));
        int section = (pos.getY() >> 4) - (this.minY >> 4);
        if (chunk == null || section < 0 || section >= chunk.sections.length) {
            return;
        }
        chunk.sections[section].setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, state, false);
        this.updateColumn(chunk, pos.getX() & 15, pos.getZ() & 15);
    }

    private void updateColumn(Chunk chunk, int x, int z) {
        int column = z * 16 + x;
        for (int section = chunk.sections.length - 1; section >= 0; section--) {
            LevelChunkSection blocks = chunk.sections[section];
            if (blocks.hasOnlyAir()) {
                continue;
            }
            for (int y = 15; y >= 0; y--) {
                BlockState state = blocks.getBlockState(x, y, z);
                if (state.isAir()) {
                    continue;
                }
                MapColor color = state.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                if (color != MapColor.NONE) {
                    chunk.colors[column] = color;
                    chunk.heights[column] = this.minY + section * 16 + y;
                    return;
                }
            }
        }
        chunk.colors[column] = null;
        chunk.heights[column] = UNKNOWN_HEIGHT;
    }

    private int height(int x, int z) {
        Chunk chunk = this.chunks.get(ChunkPos.pack(x >> 4, z >> 4));
        return chunk == null ? UNKNOWN_HEIGHT : chunk.heights[(z & 15) * 16 + (x & 15)];
    }

    public int color(int x, int z) {
        Chunk chunk = this.chunks.get(ChunkPos.pack(x >> 4, z >> 4));
        if (chunk == null) {
            return 0;
        }
        int column = (z & 15) * 16 + (x & 15);
        MapColor color = chunk.colors[column];
        if (color == null) {
            return 0;
        }
        int height = chunk.heights[column];
        int north = this.height(x, z - 1);
        MapColor.Brightness brightness = north == UNKNOWN_HEIGHT || color == MapColor.WATER || height == north
                ? MapColor.Brightness.NORMAL
                : height > north ? MapColor.Brightness.HIGH : MapColor.Brightness.LOW;
        return color.calculateARGBColor(brightness);
    }
}
