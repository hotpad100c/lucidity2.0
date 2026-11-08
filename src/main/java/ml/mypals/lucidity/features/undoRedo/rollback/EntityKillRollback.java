package ml.mypals.lucidity.features.undoRedo.rollback;

import ml.mypals.lucidity.features.undoRedo.Rollback;
import ml.mypals.lucidity.features.undoRedo.RollbackTask;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static ml.mypals.lucidity.features.undoRedo.UndoRedoManager.text;

public final class EntityKillRollback implements Rollback {
    public static final String KIND = "entity_kill";

    public record Victim(UUID uuid, String type, CompoundTag nbt) {
    }

    private final String dimension;
    private final String command;
    private final List<Victim> victims;

    public EntityKillRollback(String dimension, String command, List<Victim> victims) {
        this.dimension = dimension;
        this.command = command;
        this.victims = victims;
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
        return text("summary.kill", "/" + command, victims.size()).getString();
    }

    @Override
    public RollbackTask undo(Minecraft mc) {
        if (!UndoRedoManager.canUseCommands(mc)) {
            return RollbackTask.refuse(text("no_permission", summary()));
        }
        RollbackTask task = new RollbackTask();
        List<String> commands = new ArrayList<>();
        for (Victim victim : victims) {
            String summon = EntityCommands.summon(victim.type(), victim.uuid(), victim.nbt(), 0, 0, 0);
            if (summon == null) {
                task.note(text("command_too_long", victim.type()));
            } else {
                commands.add(summon);
            }
        }
        task.waitUntil(m -> victims.stream().allMatch(victim -> EntityCommands.gone(m.level, victim.uuid())), EntityCommands.VERIFY_TICKS);
        task.commands(() -> commands);
        task.waitUntil(m -> missing(m).isEmpty(), EntityCommands.VERIFY_TICKS);
        task.run(() -> missing(mc).forEach(victim -> task.note(text("entity_missing", victim.type()))));
        return task;
    }

    @Override
    public RollbackTask redo(Minecraft mc) {
        if (!UndoRedoManager.canUseCommands(mc)) {
            return RollbackTask.refuse(text("no_permission", summary()));
        }
        RollbackTask task = new RollbackTask();
        task.commands(() -> {
            List<String> commands = new ArrayList<>();
            victims.forEach(victim -> commands.addAll(EntityCommands.kill(mc.level, victim.uuid())));
            return commands;
        });
        task.waitUntil(m -> victims.stream().noneMatch(victim -> EntityCommands.alive(m.level, victim.uuid())), EntityCommands.VERIFY_TICKS);
        task.run(() -> victims.stream()
                .filter(victim -> EntityCommands.alive(mc.level, victim.uuid()))
                .forEach(victim -> task.note(text("entity_still_alive", victim.type()))));
        return task;
    }

    private List<Victim> missing(Minecraft mc) {
        return victims.stream().filter(victim -> !EntityCommands.alive(mc.level, victim.uuid())).toList();
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putString("dimension", dimension);
        tag.putString("command", command);
        ListTag list = new ListTag();
        for (Victim victim : victims) {
            CompoundTag entry = new CompoundTag();
            entry.putIntArray("uuid", UUIDUtil.uuidToIntArray(victim.uuid()));
            entry.putString("type", victim.type());
            entry.put("nbt", victim.nbt());
            list.add(entry);
        }
        tag.put("victims", list);
    }

    public static EntityKillRollback load(CompoundTag tag) {
        List<Victim> victims = new ArrayList<>();
        ListTag list = tag.getListOrEmpty("victims");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompoundOrEmpty(i);
            victims.add(new Victim(
                    UUIDUtil.uuidFromIntArray(entry.getIntArray("uuid").orElse(new int[4])),
                    entry.getStringOr("type", ""),
                    entry.getCompoundOrEmpty("nbt")));
        }
        return new EntityKillRollback(tag.getStringOr("dimension", ""), tag.getStringOr("command", ""), victims);
    }
}
