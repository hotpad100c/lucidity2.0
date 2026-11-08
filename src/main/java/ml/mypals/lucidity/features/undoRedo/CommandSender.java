package ml.mypals.lucidity.features.undoRedo;

import ml.mypals.lucidity.Lucidity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class CommandSender {
    private static final int QUIET_TICKS = 40;
    private static final List<String> FEEDBACK = List.of(
            "commands.setblock.", "commands.fill.", "commands.summon.", "commands.kill.", "commands.data.",
            "argument.", "command.unknown.", "command.context.", "permissions.requires.");

    private static boolean bypass;
    private static int quietUntil = Integer.MIN_VALUE;
    private static int errors;
    private static @Nullable Component firstError;

    private CommandSender() {
    }

    public static boolean bypassing() {
        return bypass;
    }

    public static void send(String command) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        bypass = true;
        try {
            connection.sendCommand(command);
        } finally {
            bypass = false;
        }
    }

    public static void sendQuiet(String command) {
        send(command);
        quietUntil = UndoRedoManager.ticks() + QUIET_TICKS;
    }

    public static boolean swallow(Component message) {
        if (UndoRedoManager.ticks() > quietUntil) return false;
        String key = keyOf(message);
        if (key == null || FEEDBACK.stream().noneMatch(key::startsWith)) return false;
        if (!key.contains("success") && !key.equals("commands.data.entity.modified")) {
            errors++;
            if (firstError == null) firstError = message;
            Lucidity.LOGGER.info("[undo_redo] command failed: {}", message.getString());
        }
        return true;
    }

    public static void resetErrors() {
        errors = 0;
        firstError = null;
    }

    public static int errors() {
        return errors;
    }

    public static @Nullable Component firstError() {
        return firstError;
    }

    public static @Nullable String keyOf(Component message) {
        if (message.getContents() instanceof TranslatableContents translatable) {
            return translatable.getKey();
        }
        return message.getSiblings().isEmpty() ? null : keyOf(message.getSiblings().getFirst());
    }
}
