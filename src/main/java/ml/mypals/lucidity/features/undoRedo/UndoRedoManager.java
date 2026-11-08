package ml.mypals.lucidity.features.undoRedo;

import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.features.undoRedo.recorder.ActionRecorder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.UNDO_REDO;

public final class UndoRedoManager {
    private record Running(HistoryStore.Entry entry, Rollback rollback, RollbackTask task, boolean undoing) {
    }

    private static final HistoryStore store = new HistoryStore();
    private static final Deque<HistoryStore.Entry> undo = new ArrayDeque<>();
    private static final Deque<HistoryStore.Entry> redo = new ArrayDeque<>();
    private static long nextId;
    private static int ticks;
    private static @Nullable Running running;
    private static List<String> lastReport = List.of();

    private UndoRedoManager() {
    }

    public static MutableComponent text(String key, Object... args) {
        return Component.translatable(MOD_ID + ".undo_redo." + key, args);
    }

    public static int ticks() {
        return ticks;
    }

    public static boolean busy() {
        return running != null;
    }

    public static int undoSize() {
        return undo.size();
    }

    public static int redoSize() {
        return redo.size();
    }

    public static List<String> lastReport() {
        return lastReport;
    }

    public static boolean canUseCommands(Minecraft mc) {
        return mc.player != null && mc.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public static String dimensionOf(Minecraft mc) {
        return mc.level.dimension().identifier().toString();
    }

    public static void tick(Minecraft mc) {
        ticks++;
        if (mc.level == null || mc.player == null) return;
        ActionRecorder.tick(mc);
        if (running != null && running.task().tick(mc)) {
            finish();
        }
    }

    public static void onEnterWorld(Minecraft mc) {
        store.open(worldKey(mc));
        undo.clear();
        redo.clear();
        if (LucidityConfigs.Generic.UNDO_REDO_CLEAR_ON_LEAVE.getBooleanValue()) {
            store.wipe();
            nextId = 0;
        } else {
            nextId = store.loadIndex(undo, redo);
        }
    }

    public static void onLeaveWorld() {
        running = null;
        ActionRecorder.clear();
        TagQueries.clear();
        if (store.isOpen() && LucidityConfigs.Generic.UNDO_REDO_CLEAR_ON_LEAVE.getBooleanValue()) {
            store.wipe();
        }
        store.close();
        undo.clear();
        redo.clear();
    }

    private static String worldKey(Minecraft mc) {
        if (mc.getSingleplayerServer() != null) {
            return "singleplayer_" + mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
        }
        ServerData server = mc.getCurrentServer();
        return server != null ? "server_" + server.ip : "unknown";
    }

    public static void record(Rollback rollback) {
        if (!store.isOpen()) return;
        HistoryStore.Entry entry = new HistoryStore.Entry(nextId++, rollback.kind(), rollback.dimension(), rollback.summary());
        store.write(entry, rollback);
        undo.addLast(entry);
        redo.forEach(store::delete);
        redo.clear();
        while (undo.size() > LucidityConfigs.Generic.UNDO_REDO_MAX_ENTRIES.getIntegerValue()) {
            store.delete(undo.pollFirst());
        }
        saveIndex();
        Lucidity.LOGGER.info("[undo_redo] recorded {}", entry.summary());
    }

    public static void warn(Component message) {
        Minecraft mc = Minecraft.getInstance();
        Lucidity.LOGGER.info("[undo_redo] {}", message.getString());
        if (mc.player != null) {
            mc.player.sendSystemMessage(prefix().append(message.copy().withStyle(ChatFormatting.YELLOW)));
        }
    }

    public static boolean undo() {
        return start(true);
    }

    public static boolean redo() {
        return start(false);
    }

    private static boolean start(boolean undoing) {
        Minecraft mc = Minecraft.getInstance();
        if (!UNDO_REDO.getBooleanValue() || mc.player == null || mc.level == null || !store.isOpen()) return false;
        if (running != null) {
            report(List.of(text("busy")));
            return false;
        }
        Deque<HistoryStore.Entry> from = undoing ? undo : redo;
        HistoryStore.Entry entry = from.peekLast();
        if (entry == null) {
            report(List.of(text(undoing ? "nothing_to_undo" : "nothing_to_redo")));
            return false;
        }
        if (!entry.dimension().equals(dimensionOf(mc))) {
            report(List.of(text("wrong_dimension", entry.summary(), entry.dimension())));
            return false;
        }
        Rollback rollback = store.read(entry);
        if (rollback == null) {
            from.pollLast();
            saveIndex();
            report(List.of(text("missing_file", entry.summary())));
            return false;
        }
        RollbackTask task = undoing ? rollback.undo(mc) : rollback.redo(mc);
        if (task.refusal() != null) {
            report(List.of(task.refusal()));
            return false;
        }
        from.pollLast();
        saveIndex();
        CommandSender.resetErrors();
        running = new Running(entry, rollback, task, undoing);
        if (task.tick(mc)) {
            finish();
        }
        return true;
    }

    private static void finish() {
        Running done = running;
        running = null;
        store.write(done.entry(), done.rollback());
        boolean failed = done.task().failedEntirely();
        (done.undoing() != failed ? redo : undo).addLast(done.entry());
        saveIndex();
        List<Component> lines = new ArrayList<>();
        String title = failed ? (done.undoing() ? "undo_failed" : "redo_failed") : (done.undoing() ? "undone" : "redone");
        lines.add(text(title, done.entry().summary()));
        lines.addAll(done.task().notes());
        if (CommandSender.errors() > 0) {
            Component first = CommandSender.firstError();
            lines.add(text("command_errors", CommandSender.errors(), first == null ? "" : first.getString()));
        }
        report(lines);
    }

    private static void report(List<Component> lines) {
        Minecraft mc = Minecraft.getInstance();
        lastReport = lines.stream().map(Component::getString).toList();
        for (int i = 0; i < lines.size(); i++) {
            Lucidity.LOGGER.info("[undo_redo] {}", lastReport.get(i));
            if (mc.player != null) {
                MutableComponent line = lines.get(i).copy();
                mc.player.sendSystemMessage(prefix().append(i == 0 ? line : line.withStyle(ChatFormatting.YELLOW)));
            }
        }
    }

    private static MutableComponent prefix() {
        return Component.literal("[Lucidity] ").withStyle(ChatFormatting.GRAY);
    }

    private static void saveIndex() {
        if (store.isOpen()) {
            store.saveIndex(nextId, undo, redo);
        }
    }
}
