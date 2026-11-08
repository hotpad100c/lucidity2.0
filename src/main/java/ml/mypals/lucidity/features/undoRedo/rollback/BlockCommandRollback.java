package ml.mypals.lucidity.features.undoRedo.rollback;

import ml.mypals.lucidity.features.undoRedo.Rollback;
import ml.mypals.lucidity.features.undoRedo.RollbackTask;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import ml.mypals.lucidity.features.undoRedo.block.BlockChanges;
import ml.mypals.lucidity.features.undoRedo.block.BlockRestore;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

import java.util.List;

public final class BlockCommandRollback implements Rollback {
    public static final String KIND = "block_command";

    private final String dimension;
    private final String command;
    private final String redoCommand;
    private final BlockChanges changes;

    public BlockCommandRollback(String dimension, String command, String redoCommand, BlockChanges changes) {
        this.dimension = dimension;
        this.command = command;
        this.redoCommand = redoCommand;
        this.changes = changes;
    }

    @Override
    public String kind() {
        return KIND;
    }

    @Override
    public String dimension() {
        return dimension;
    }

    @Override
    public String summary() {
        String shown = command.length() > 80 ? command.substring(0, 77) + "..." : command;
        return UndoRedoManager.text("summary.command", "/" + shown, changes.size()).getString();
    }

    @Override
    public RollbackTask undo(Minecraft mc) {
        if (UndoRedoManager.canUseCommands(mc)) {
            RollbackTask task = BlockRestore.byCommands(changes, true, true);
            if (changes.partialNbt() > 0) {
                task.note(UndoRedoManager.text("partial_nbt", changes.partialNbt()));
            }
            return task;
        }
        return BlockRestore.byPackets(changes, true);
    }

    @Override
    public RollbackTask redo(Minecraft mc) {
        if (!UndoRedoManager.canUseCommands(mc)) {
            return BlockRestore.byPackets(changes, false);
        }
        RollbackTask task = new RollbackTask();
        task.commands(() -> List.of(redoCommand));
        BlockRestore.verify(task, changes, false);
        return task;
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putString("dimension", dimension);
        tag.putString("command", command);
        tag.putString("redo_command", redoCommand);
        CompoundTag changesTag = new CompoundTag();
        changes.save(changesTag);
        tag.put("changes", changesTag);
    }

    public static BlockCommandRollback load(CompoundTag tag) {
        return new BlockCommandRollback(
                tag.getStringOr("dimension", ""),
                tag.getStringOr("command", ""),
                tag.getStringOr("redo_command", ""),
                BlockChanges.load(tag.getCompoundOrEmpty("changes")));
    }
}
