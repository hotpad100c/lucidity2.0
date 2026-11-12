package ml.mypals.lucidity.features.multiServerChat;

import ml.mypals.lucidity.Lucidity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundChunkBatchFinishedPacket;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class SideTerrain {
    static final Set<PacketType<?>> PACKETS = Set.of(
            GamePacketTypes.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT,
            GamePacketTypes.CLIENTBOUND_FORGET_LEVEL_CHUNK,
            GamePacketTypes.CLIENTBOUND_BLOCK_UPDATE,
            GamePacketTypes.CLIENTBOUND_SECTION_BLOCKS_UPDATE,
            GamePacketTypes.CLIENTBOUND_CHUNK_BATCH_FINISHED,
            GamePacketTypes.CLIENTBOUND_BLOCK_ENTITY_DATA
    );
    private static final float DESIRED_CHUNKS_PER_TICK = 5;
    private static final int UNKNOWN_HEIGHT = Integer.MIN_VALUE;

    private static final class Chunk {
        private final LevelChunkSection[] sections;
        private final int[] revisions;
        private final MapColor[] colors = new MapColor[256];
        private final int[] heights = new int[256];

        private Chunk(LevelChunkSection[] sections) {
            this.sections = sections;
            this.revisions = new int[sections.length];
        }
    }

    public record BlockEntityData(BlockPos pos, @Nullable BlockEntityType<?> type, @Nullable CompoundTag tag, int revision) {
    }

    @FunctionalInterface
    public interface SectionVisitor {
        void visit(int chunkX, int sectionY, int chunkZ, int revision);
    }

    private final Consumer<Packet<?>> sender;
    private final Map<Long, Chunk> chunks = new ConcurrentHashMap<>();
    private @Nullable PalettedContainerFactory factory;
    private int minY;
    private int sectionCount;
    private final AtomicInteger revision = new AtomicInteger();
    private final Map<Long, BlockEntityData> blockEntities = new ConcurrentHashMap<>();
    private @Nullable RegistryAccess registries;

    SideTerrain(Consumer<Packet<?>> sender) {
        this.sender = sender;
    }

    void reset(DimensionType dimension, @Nullable RegistryAccess registries) {
        this.chunks.clear();
        this.minY = dimension.minY();
        this.sectionCount = dimension.height() >> 4;
        this.blockEntities.clear();
        if (registries != null) {
            this.factory = PalettedContainerFactory.create(registries);
            this.registries = registries;
        }
    }

    public boolean empty() {
        return this.chunks.isEmpty();
    }

    public @Nullable RegistryAccess registries() {
        return this.registries;
    }

    public Collection<BlockEntityData> blockEntities() {
        return this.blockEntities.values();
    }

    private void putBlockEntity(BlockPos pos, @Nullable BlockEntityType<?> type, @Nullable CompoundTag tag) {
        this.blockEntities.put(pos.asLong(), new BlockEntityData(pos.immutable(), type, tag, this.revision.incrementAndGet()));
    }

    private void forgetBlockEntities(int chunkX, int chunkZ) {
        this.blockEntities.values().removeIf(data -> data.pos().getX() >> 4 == chunkX && data.pos().getZ() >> 4 == chunkZ);
    }

    public boolean loaded(int x, int z) {
        return this.chunks.containsKey(ChunkPos.pack(x >> 4, z >> 4));
    }

    public int minY() {
        return this.minY;
    }

    public void forEachSection(SectionVisitor visitor) {
        for (Map.Entry<Long, Chunk> entry : this.chunks.entrySet()) {
            int chunkX = ChunkPos.getX(entry.getKey());
            int chunkZ = ChunkPos.getZ(entry.getKey());
            Chunk chunk = entry.getValue();
            for (int index = 0; index < chunk.sections.length; index++) {
                if (!chunk.sections[index].hasOnlyAir()) {
                    visitor.visit(chunkX, (this.minY >> 4) + index, chunkZ, chunk.revisions[index]);
                }
            }
        }
    }

    public BlockState blockState(int x, int y, int z) {
        LevelChunkSection section = this.section(x, y, z);
        return section == null ? Blocks.AIR.defaultBlockState() : section.getBlockState(x & 15, y & 15, z & 15);
    }

    public @Nullable Holder<Biome> biome(int x, int y, int z) {
        LevelChunkSection section = this.section(x, y, z);
        return section == null ? null : section.getNoiseBiome((x & 15) >> 2, (y & 15) >> 2, (z & 15) >> 2);
    }

    private @Nullable LevelChunkSection section(int x, int y, int z) {
        Chunk chunk = this.chunks.get(ChunkPos.pack(x >> 4, z >> 4));
        int index = (y >> 4) - (this.minY >> 4);
        return chunk == null || index < 0 || index >= chunk.sections.length ? null : chunk.sections[index];
    }

    private void touch(int chunkX, int sectionIndex, int chunkZ) {
        Chunk chunk = this.chunks.get(ChunkPos.pack(chunkX, chunkZ));
        if (chunk != null && sectionIndex >= 0 && sectionIndex < chunk.revisions.length) {
            chunk.revisions[sectionIndex] = this.revision.incrementAndGet();
        }
    }

    private void touchNeighbours(int chunkX, int chunkZ) {
        for (int index = 0; index < this.sectionCount; index++) {
            this.touch(chunkX - 1, index, chunkZ);
            this.touch(chunkX + 1, index, chunkZ);
            this.touch(chunkX, index, chunkZ - 1);
            this.touch(chunkX, index, chunkZ + 1);
        }
    }

    boolean handle(Packet<?> packet) {
        switch (packet) {
            case ClientboundLevelChunkWithLightPacket p -> this.load(p);
            case ClientboundBlockEntityDataPacket p -> this.putBlockEntity(p.getPos(), p.getType(), p.getTag());
            case ClientboundForgetLevelChunkPacket p -> {
                this.forgetBlockEntities(p.pos().x(), p.pos().z());
                this.chunks.remove(p.pos().pack());
                this.touchNeighbours(p.pos().x(), p.pos().z());
            }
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
        java.util.Arrays.fill(chunk.revisions, this.revision.incrementAndGet());
        this.chunks.put(ChunkPos.pack(chunkX, chunkZ), chunk);
        this.forgetBlockEntities(chunkX, chunkZ);
        //? if >=26.3 {
        /*packet.chunkData().forEachBlockEntityTag(chunkX, chunkZ, this::putBlockEntity);
        *///?} else {
        packet.getChunkData().getBlockEntitiesTagsConsumer(chunkX, chunkZ).accept(this::putBlockEntity);
        //?}
        this.touchNeighbours(chunkX, chunkZ);
    }

    private void setBlock(BlockPos pos, BlockState state) {
        Chunk chunk = this.chunks.get(ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4));
        int section = (pos.getY() >> 4) - (this.minY >> 4);
        if (chunk == null || section < 0 || section >= chunk.sections.length) {
            return;
        }
        chunk.sections[section].setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, state, false);
        BlockEntityData existing = this.blockEntities.get(pos.asLong());
        if (!state.hasBlockEntity()) {
            if (existing != null) {
                this.blockEntities.remove(pos.asLong());
            }
        } else if (existing == null || existing.type() != null && !existing.type().isValid(state)) {
            this.putBlockEntity(pos, null, null);
        }
        this.updateColumn(chunk, pos.getX() & 15, pos.getZ() & 15);
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        int localX = pos.getX() & 15;
        int localY = pos.getY() & 15;
        int localZ = pos.getZ() & 15;
        this.touch(chunkX, section, chunkZ);
        if (localX == 0) this.touch(chunkX - 1, section, chunkZ);
        if (localX == 15) this.touch(chunkX + 1, section, chunkZ);
        if (localZ == 0) this.touch(chunkX, section, chunkZ - 1);
        if (localZ == 15) this.touch(chunkX, section, chunkZ + 1);
        if (localY == 0) this.touch(chunkX, section - 1, chunkZ);
        if (localY == 15) this.touch(chunkX, section + 1, chunkZ);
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
