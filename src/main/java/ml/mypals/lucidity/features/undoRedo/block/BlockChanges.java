package ml.mypals.lucidity.features.undoRedo.block;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BlockChanges {
    private final long[] positions;
    private final List<BlockState> palette;
    private final int[] before;
    private final int[] after;
    private final Map<Long, CompoundTag> beforeNbt;
    private final int partialNbt;

    private BlockChanges(long[] positions, List<BlockState> palette, int[] before, int[] after, Map<Long, CompoundTag> beforeNbt, int partialNbt) {
        this.positions = positions;
        this.palette = palette;
        this.before = before;
        this.after = after;
        this.beforeNbt = beforeNbt;
        this.partialNbt = partialNbt;
    }

    public int size() {
        return positions.length;
    }

    public BlockPos pos(int i) {
        return BlockPos.of(positions[i]);
    }

    public BlockState state(int i, boolean before) {
        return palette.get(before ? this.before[i] : this.after[i]);
    }

    public @Nullable CompoundTag beforeNbt(int i) {
        return beforeNbt.get(positions[i]);
    }

    public int partialNbt() {
        return partialNbt;
    }

    public void save(CompoundTag tag) {
        tag.putLongArray("positions", positions);
        ListTag paletteTag = new ListTag();
        palette.forEach(state -> paletteTag.add(NbtUtils.writeBlockState(state)));
        tag.put("palette", paletteTag);
        tag.putIntArray("before", before);
        tag.putIntArray("after", after);
        ListTag blockEntities = new ListTag();
        beforeNbt.forEach((pos, nbt) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("pos", pos);
            entry.put("tag", nbt);
            blockEntities.add(entry);
        });
        tag.put("block_entities", blockEntities);
        tag.putInt("partial_nbt", partialNbt);
    }

    public static BlockChanges load(CompoundTag tag) {
        ListTag paletteTag = tag.getListOrEmpty("palette");
        List<BlockState> palette = new ArrayList<>();
        for (int i = 0; i < paletteTag.size(); i++) {
            palette.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK, paletteTag.getCompoundOrEmpty(i)));
        }
        Map<Long, CompoundTag> beforeNbt = new HashMap<>();
        ListTag blockEntities = tag.getListOrEmpty("block_entities");
        for (int i = 0; i < blockEntities.size(); i++) {
            CompoundTag entry = blockEntities.getCompoundOrEmpty(i);
            beforeNbt.put(entry.getLongOr("pos", 0L), entry.getCompoundOrEmpty("tag"));
        }
        return new BlockChanges(
                tag.getLongArray("positions").orElse(new long[0]),
                palette,
                tag.getIntArray("before").orElse(new int[0]),
                tag.getIntArray("after").orElse(new int[0]),
                beforeNbt,
                tag.getIntOr("partial_nbt", 0));
    }

    public static final class Builder {
        private final LongArrayList positions = new LongArrayList();
        private final List<BlockState> palette = new ArrayList<>();
        private final Map<BlockState, Integer> index = new HashMap<>();
        private final IntArrayList before = new IntArrayList();
        private final IntArrayList after = new IntArrayList();
        private final Map<Long, CompoundTag> beforeNbt = new HashMap<>();
        private int partialNbt;

        public Builder add(BlockPos pos, BlockState before, BlockState after, @Nullable CompoundTag nbt) {
            positions.add(pos.asLong());
            this.before.add(indexOf(before));
            this.after.add(indexOf(after));
            if (nbt != null) {
                beforeNbt.put(pos.asLong(), nbt);
            }
            return this;
        }

        public Builder partialNbt(int count) {
            partialNbt = count;
            return this;
        }

        public boolean isEmpty() {
            return positions.isEmpty();
        }

        private int indexOf(BlockState state) {
            return index.computeIfAbsent(state, key -> {
                palette.add(key);
                return palette.size() - 1;
            });
        }

        public BlockChanges build() {
            return new BlockChanges(positions.toLongArray(), List.copyOf(palette), before.toIntArray(), after.toIntArray(), beforeNbt, partialNbt);
        }
    }
}
