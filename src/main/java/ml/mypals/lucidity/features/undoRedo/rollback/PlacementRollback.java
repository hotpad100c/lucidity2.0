package ml.mypals.lucidity.features.undoRedo.rollback;

import ml.mypals.lucidity.features.undoRedo.Rollback;
import ml.mypals.lucidity.features.undoRedo.RollbackTask;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import ml.mypals.lucidity.features.undoRedo.block.BlockChanges;
import ml.mypals.lucidity.features.undoRedo.block.BlockRestore;
import ml.mypals.lucidity.features.undoRedo.recorder.ActionRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class PlacementRollback implements Rollback {
    public static final String KIND = "placement";
    private static final int PLACE_TIMEOUT = 40;

    private final String dimension;
    private final String item;
    private final BlockHitResult hit;
    private final BlockChanges changes;
    private final long[] placed;

    public PlacementRollback(String dimension, String item, BlockHitResult hit, BlockChanges changes, long[] placed) {
        this.dimension = dimension;
        this.item = item;
        this.hit = hit;
        this.changes = changes;
        this.placed = placed;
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
        return UndoRedoManager.text("summary.placement", item, BlockPos.of(placed[0]).toShortString()).getString();
    }

    private static boolean byCommands(Minecraft mc) {
        return mc.player.isCreative() && UndoRedoManager.canUseCommands(mc);
    }

    @Override
    public RollbackTask undo(Minecraft mc) {
        if (byCommands(mc)) {
            return BlockRestore.byCommands(changes, true, false);
        }
        RollbackTask task = new RollbackTask();
        for (long pos : placed) {
            task.then(BlockRestore.breakBlock(task, BlockPos.of(pos)));
        }
        return task;
    }

    @Override
    public RollbackTask redo(Minecraft mc) {
        if (byCommands(mc)) {
            return BlockRestore.byCommands(changes, false, false);
        }
        InteractionHand hand = handHolding(mc);
        if (hand == null) {
            return RollbackTask.refuse(UndoRedoManager.text("no_item", item));
        }
        RollbackTask task = new RollbackTask();
        task.run(() -> ActionRecorder.replaying(() -> mc.gameMode.useItemOn(mc.player, hand, hit)));
        task.waitUntil(this::placedAgain, PLACE_TIMEOUT);
        task.run(() -> {
            if (placedAgain(mc)) {
                task.succeeded();
            } else {
                task.failed(UndoRedoManager.text("not_placed", BlockPos.of(placed[0]).toShortString()));
            }
        });
        return task;
    }

    private boolean placedAgain(Minecraft mc) {
        for (int i = 0; i < changes.size(); i++) {
            BlockPos pos = changes.pos(i);
            if (contains(pos.asLong())) {
                BlockState now = mc.level.getBlockState(pos);
                if (!now.is(changes.state(i, false).getBlock())) return false;
            }
        }
        return true;
    }

    private boolean contains(long pos) {
        for (long p : placed) {
            if (p == pos) return true;
        }
        return false;
    }

    private @Nullable InteractionHand handHolding(Minecraft mc) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (BuiltInRegistries.ITEM.getKey(mc.player.getItemInHand(hand).getItem()).toString().equals(item)) {
                return hand;
            }
        }
        return null;
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putString("dimension", dimension);
        tag.putString("item", item);
        tag.putLong("hit_pos", hit.getBlockPos().asLong());
        tag.putInt("hit_face", hit.getDirection().get3DDataValue());
        tag.putDouble("hit_x", hit.getLocation().x);
        tag.putDouble("hit_y", hit.getLocation().y);
        tag.putDouble("hit_z", hit.getLocation().z);
        tag.putBoolean("hit_inside", hit.isInside());
        CompoundTag changesTag = new CompoundTag();
        changes.save(changesTag);
        tag.put("changes", changesTag);
        tag.putLongArray("placed", placed);
    }

    public static PlacementRollback load(CompoundTag tag) {
        BlockHitResult hit = new BlockHitResult(
                new Vec3(tag.getDoubleOr("hit_x", 0), tag.getDoubleOr("hit_y", 0), tag.getDoubleOr("hit_z", 0)),
                Direction.from3DDataValue(tag.getIntOr("hit_face", 1)),
                BlockPos.of(tag.getLongOr("hit_pos", 0L)),
                tag.getBooleanOr("hit_inside", false));
        return new PlacementRollback(
                tag.getStringOr("dimension", ""),
                tag.getStringOr("item", ""),
                hit,
                BlockChanges.load(tag.getCompoundOrEmpty("changes")),
                tag.getLongArray("placed").orElse(new long[]{0L}));
    }
}
