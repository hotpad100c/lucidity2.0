package ml.mypals.lucidity.features.undoRedo.recorder;

import ml.mypals.lucidity.features.undoRedo.TagQueries;
import ml.mypals.lucidity.features.undoRedo.block.BlockBox;
import ml.mypals.lucidity.features.undoRedo.block.BlockChanges;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

final class AreaCapture {
    static final int MAX_QUERIES = 1024;

    private final Map<Long, BlockState> before = new LinkedHashMap<>();
    private final Set<Long> overwritten = new HashSet<>();
    private final Map<Long, CompoundTag> nbt = new HashMap<>();
    private final Map<Long, CompoundTag> clientNbt = new HashMap<>();
    private int unloaded;
    private int outstanding;

    void add(ClientLevel level, BlockBox box, boolean overwritesAll, boolean query) {
        for (BlockPos pos : box.positions()) {
            if (level.isOutsideBuildHeight(pos)) continue;
            if (!level.hasChunkAt(pos)) {
                unloaded++;
                continue;
            }
            long key = pos.asLong();
            if (overwritesAll) overwritten.add(key);
            if (before.containsKey(key)) continue;
            before.put(key, level.getBlockState(pos));
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity == null) continue;
            clientNbt.put(key, blockEntity.saveWithoutMetadata(level.registryAccess()));
            BlockPos immutable = pos.immutable();
            if (query && nbt.size() + outstanding < MAX_QUERIES && TagQueries.blockEntity(immutable, tag -> {
                outstanding--;
                if (tag != null) nbt.put(key, tag);
            })) {
                outstanding++;
            }
        }
    }

    int outstanding() {
        return outstanding;
    }

    int unloaded() {
        return unloaded;
    }

    BlockChanges diff(ClientLevel level, boolean succeeded) {
        BlockChanges.Builder changes = new BlockChanges.Builder();
        int partial = 0;
        for (Map.Entry<Long, BlockState> entry : before.entrySet()) {
            BlockPos pos = BlockPos.of(entry.getKey());
            BlockState now = level.getBlockState(pos);
            boolean hadBlockEntity = clientNbt.containsKey(entry.getKey());
            boolean changed = !now.equals(entry.getValue()) || succeeded && hadBlockEntity && overwritten.contains(entry.getKey());
            if (!changed) continue;
            CompoundTag tag = null;
            if (hadBlockEntity) {
                tag = nbt.get(entry.getKey());
                if (tag == null) {
                    tag = clientNbt.get(entry.getKey());
                    partial++;
                }
            }
            changes.add(pos, entry.getValue(), now, tag);
        }
        return changes.partialNbt(partial).build();
    }
}
