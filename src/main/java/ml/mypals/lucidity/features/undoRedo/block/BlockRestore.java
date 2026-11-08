package ml.mypals.lucidity.features.undoRedo.block;

import ml.mypals.lucidity.features.undoRedo.RollbackTask;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static ml.mypals.lucidity.features.undoRedo.UndoRedoManager.text;

public final class BlockRestore {
    public static final int FILL_LIMIT = 32768;
    public static final int MAX_COMMAND_LENGTH = 32000;
    private static final int VERIFY_TICKS = 60;

    private BlockRestore() {
    }

    public static RollbackTask byCommands(BlockChanges changes, boolean toBefore, boolean withNbt) {
        RollbackTask task = new RollbackTask();
        task.commands(() -> commands(task, changes, toBefore, withNbt));
        verify(task, changes, toBefore);
        return task;
    }

    public static RollbackTask byPackets(BlockChanges changes, boolean toBefore) {
        RollbackTask task = new RollbackTask();
        ClientLevel level = Minecraft.getInstance().level;
        int unrestorable = 0;
        for (int i = 0; i < changes.size(); i++) {
            BlockPos pos = changes.pos(i);
            BlockState target = changes.state(i, toBefore);
            if (level.getBlockState(pos).equals(target)) continue;
            if (target.canBeReplaced()) {
                task.then(breakBlock(task, pos));
            } else {
                unrestorable++;
            }
        }
        if (unrestorable > 0) {
            task.note(text("packet_unrestorable", unrestorable));
        }
        return task;
    }

    private static List<String> commands(RollbackTask task, BlockChanges changes, boolean toBefore, boolean withNbt) {
        ClientLevel level = Minecraft.getInstance().level;
        Map<BlockState, List<BlockPos>> plain = new LinkedHashMap<>();
        List<String> blockEntities = new ArrayList<>();
        for (int i = 0; i < changes.size(); i++) {
            BlockPos pos = changes.pos(i);
            BlockState target = changes.state(i, toBefore);
            CompoundTag nbt = withNbt && toBefore ? changes.beforeNbt(i) : null;
            if (nbt != null) {
                String command = setblock(pos, target, nbt);
                if (command.length() > MAX_COMMAND_LENGTH) {
                    task.note(text("command_too_long", pos.toShortString()));
                } else {
                    blockEntities.add(command);
                }
                continue;
            }
            if (level.hasChunkAt(pos) && level.getBlockState(pos).equals(target)) continue;
            plain.computeIfAbsent(target, key -> new ArrayList<>()).add(pos);
        }
        List<String> commands = new ArrayList<>();
        plain.forEach((state, positions) -> {
            for (BlockBox box : BlockBox.pack(positions, FILL_LIMIT)) {
                commands.add(box.volume() == 1 ? setblock(box.min(), state, null) : fill(box, state));
            }
        });
        commands.addAll(blockEntities);
        return commands;
    }

    public static String setblock(BlockPos pos, BlockState state, @Nullable CompoundTag nbt) {
        return "setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " "
                + BlockStateParser.serialize(state) + (nbt == null ? "" : nbt.toString()) + " strict";
    }

    private static String fill(BlockBox box, BlockState state) {
        BlockPos min = box.min();
        BlockPos max = box.max();
        return "fill " + min.getX() + " " + min.getY() + " " + min.getZ() + " " + max.getX() + " " + max.getY() + " " + max.getZ() + " "
                + BlockStateParser.serialize(state) + " strict";
    }

    public static void verify(RollbackTask task, BlockChanges changes, boolean toBefore) {
        task.waitUntil(mc -> mismatches(mc.level, changes, toBefore)[0] == 0, VERIFY_TICKS);
        task.run(() -> {
            int[] result = mismatches(Minecraft.getInstance().level, changes, toBefore);
            if (result[0] > 0) task.note(text("mismatch", result[0], changes.size()));
            if (result[1] > 0) task.note(text("unverified", result[1]));
        });
    }

    private static int[] mismatches(ClientLevel level, BlockChanges changes, boolean toBefore) {
        int mismatched = 0;
        int unloaded = 0;
        for (int i = 0; i < changes.size(); i++) {
            BlockPos pos = changes.pos(i);
            if (!level.hasChunkAt(pos)) {
                unloaded++;
            } else if (!level.getBlockState(pos).equals(changes.state(i, toBefore))) {
                mismatched++;
            }
        }
        return new int[]{mismatched, unloaded};
    }

    public static RollbackTask.Step breakBlock(RollbackTask task, BlockPos pos) {
        return new RollbackTask.Step() {
            private int started = -1;
            private int timeout;
            private @Nullable BlockState original;

            @Override
            public boolean tick(Minecraft mc) {
                ClientLevel level = mc.level;
                if (started < 0) {
                    original = level.getBlockState(pos);
                    if (original.canBeReplaced()) return true;
                    boolean instant = mc.player.getAbilities().instabuild;
                    float progress = instant ? 1 : original.getDestroyProgress(mc.player, level, pos);
                    if (progress <= 0) {
                        task.note(text("unbreakable", pos.toShortString()));
                        return true;
                    }
                    ClientPacketListener connection = mc.getConnection();
                    connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, pos, Direction.UP, 0));
                    if (!instant) {
                        // The server keeps mining a stopped block on its own ("delayed destroy") until it breaks.
                        connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, pos, Direction.UP, 0));
                    }
                    timeout = (int) Math.ceil(1 / progress) + 40;
                    started = UndoRedoManager.ticks();
                    return false;
                }
                if (!level.getBlockState(pos).equals(original)) {
                    task.succeeded();
                    return true;
                }
                if (UndoRedoManager.ticks() - started >= timeout) {
                    task.failed(text("not_broken", pos.toShortString()));
                    return true;
                }
                return false;
            }
        };
    }
}
