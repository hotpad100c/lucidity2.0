package ml.mypals.lucidity.features.undoRedo;

import ml.mypals.lucidity.features.undoRedo.rollback.BlockCommandRollback;
import ml.mypals.lucidity.features.undoRedo.rollback.EntityKillRollback;
import ml.mypals.lucidity.features.undoRedo.rollback.EntitySpawnRollback;
import ml.mypals.lucidity.features.undoRedo.rollback.PlacementRollback;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public interface Rollback {
    String kind();

    String dimension();

    String summary();

    RollbackTask undo(Minecraft mc);

    RollbackTask redo(Minecraft mc);

    void save(CompoundTag tag);

    static @Nullable Rollback load(String kind, CompoundTag tag) {
        return switch (kind) {
            case BlockCommandRollback.KIND -> BlockCommandRollback.load(tag);
            case PlacementRollback.KIND -> PlacementRollback.load(tag);
            case EntitySpawnRollback.KIND -> EntitySpawnRollback.load(tag);
            case EntityKillRollback.KIND -> EntityKillRollback.load(tag);
            default -> null;
        };
    }
}
