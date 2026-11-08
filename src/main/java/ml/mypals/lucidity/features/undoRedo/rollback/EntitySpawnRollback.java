package ml.mypals.lucidity.features.undoRedo.rollback;

import ml.mypals.lucidity.features.undoRedo.Rollback;
import ml.mypals.lucidity.features.undoRedo.RollbackTask;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static ml.mypals.lucidity.features.undoRedo.UndoRedoManager.text;

public final class EntitySpawnRollback implements Rollback {
    public static final String KIND = "entity_spawn";

    private final String dimension;
    private final UUID uuid;
    private final String type;
    private final Vec3 pos;
    private CompoundTag nbt;

    public EntitySpawnRollback(String dimension, UUID uuid, String type, Vec3 pos, CompoundTag nbt) {
        this.dimension = dimension;
        this.uuid = uuid;
        this.type = type;
        this.pos = pos;
        this.nbt = nbt;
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
        return text("summary.spawn", type, String.format(Locale.ROOT, "%.1f, %.1f, %.1f", pos.x, pos.y, pos.z)).getString();
    }

    @Override
    public RollbackTask undo(Minecraft mc) {
        if (!UndoRedoManager.canUseCommands(mc)) {
            return RollbackTask.refuse(text("no_permission", summary()));
        }
        RollbackTask task = new RollbackTask();
        Entity entity = EntityCommands.find(mc.level, uuid);
        if (entity != null) {
            task.then(EntityCommands.query(entity.getId(), tag -> nbt = tag));
        }
        task.commands(() -> EntityCommands.kill(mc.level, uuid));
        task.waitUntil(m -> !EntityCommands.alive(m.level, uuid), EntityCommands.VERIFY_TICKS);
        task.run(() -> {
            if (entity == null) {
                task.note(text("entity_not_loaded"));
            } else if (EntityCommands.alive(mc.level, uuid)) {
                task.note(text("entity_still_alive", type));
            }
        });
        return task;
    }

    @Override
    public RollbackTask redo(Minecraft mc) {
        if (!UndoRedoManager.canUseCommands(mc)) {
            return RollbackTask.refuse(text("no_permission", summary()));
        }
        String summon = EntityCommands.summon(type, uuid, nbt, pos.x, pos.y, pos.z);
        if (summon == null) {
            return RollbackTask.refuse(text("command_too_long", type));
        }
        RollbackTask task = new RollbackTask();
        task.waitUntil(m -> EntityCommands.gone(m.level, uuid), EntityCommands.VERIFY_TICKS);
        task.commands(() -> List.of(summon));
        task.waitUntil(m -> EntityCommands.alive(m.level, uuid), EntityCommands.VERIFY_TICKS);
        task.run(() -> {
            if (!EntityCommands.alive(mc.level, uuid)) {
                task.note(text("entity_missing", type));
            }
        });
        return task;
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putString("dimension", dimension);
        tag.putIntArray("uuid", UUIDUtil.uuidToIntArray(uuid));
        tag.putString("type", type);
        tag.putDouble("x", pos.x);
        tag.putDouble("y", pos.y);
        tag.putDouble("z", pos.z);
        tag.put("nbt", nbt);
    }

    public static EntitySpawnRollback load(CompoundTag tag) {
        return new EntitySpawnRollback(
                tag.getStringOr("dimension", ""),
                UUIDUtil.uuidFromIntArray(tag.getIntArray("uuid").orElse(new int[4])),
                tag.getStringOr("type", ""),
                new Vec3(tag.getDoubleOr("x", 0), tag.getDoubleOr("y", 0), tag.getDoubleOr("z", 0)),
                tag.getCompoundOrEmpty("nbt"));
    }
}
