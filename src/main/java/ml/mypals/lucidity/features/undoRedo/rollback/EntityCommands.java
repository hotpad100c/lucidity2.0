package ml.mypals.lucidity.features.undoRedo.rollback;

import ml.mypals.lucidity.features.undoRedo.RollbackTask;
import ml.mypals.lucidity.features.undoRedo.TagQueries;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import ml.mypals.lucidity.features.undoRedo.block.BlockRestore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;

public final class EntityCommands {
    public static final int QUERY_TIMEOUT = 40;
    public static final int VERIFY_TICKS = 60;

    private EntityCommands() {
    }

    public static @Nullable Entity find(ClientLevel level, UUID uuid) {
        for (Entity entity : level.entitiesForRendering()) {
            if (entity.getUUID().equals(uuid)) return entity;
        }
        return null;
    }

    public static boolean alive(ClientLevel level, UUID uuid) {
        Entity entity = find(level, uuid);
        return entity != null && !entity.isRemoved() && !(entity instanceof LivingEntity living && living.isDeadOrDying());
    }

    public static boolean gone(ClientLevel level, UUID uuid) {
        return find(level, uuid) == null;
    }

    public static List<String> kill(ClientLevel level, UUID uuid) {
        String kill = "kill " + uuid;
        // Keeps an undone spawn (or a redone kill) from dropping loot a second time.
        return find(level, uuid) instanceof Mob
                ? List.of("data merge entity " + uuid + " {DeathLootTable:\"minecraft:empty\"}", kill)
                : List.of(kill);
    }

    public static @Nullable String summon(String type, UUID uuid, CompoundTag nbt, double x, double y, double z) {
        CompoundTag tag = nbt.copy();
        tag.put("UUID", new IntArrayTag(UUIDUtil.uuidToIntArray(uuid)));
        ListTag pos = tag.getListOrEmpty("Pos");
        if (pos.size() == 3) {
            x = pos.getDoubleOr(0, x);
            y = pos.getDoubleOr(1, y);
            z = pos.getDoubleOr(2, z);
        }
        String command = "summon " + type + " " + coordinate(x) + " " + coordinate(y) + " " + coordinate(z) + " " + tag;
        return command.length() > BlockRestore.MAX_COMMAND_LENGTH ? null : command;
    }

    public static RollbackTask.Step query(int entityId, Consumer<CompoundTag> into) {
        return new RollbackTask.Step() {
            private int sentAt = -1;
            private boolean answered;

            @Override
            public boolean tick(Minecraft mc) {
                if (sentAt < 0) {
                    sentAt = UndoRedoManager.ticks();
                    if (!TagQueries.entity(entityId, tag -> {
                        answered = true;
                        if (tag != null) into.accept(tag);
                    })) return true;
                }
                return answered || UndoRedoManager.ticks() - sentAt >= QUERY_TIMEOUT;
            }
        };
    }

    private static String coordinate(double value) {
        return String.format(Locale.ROOT, "%.5f", value);
    }
}
