package ml.mypals.lucidity.features.undoRedo;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class RollbackTask {
    public interface Step {
        boolean tick(Minecraft mc);
    }

    private static final int COMMANDS_PER_TICK = 64;

    private final Deque<Step> steps = new ArrayDeque<>();
    private final List<Component> notes = new ArrayList<>();
    private @Nullable Step current;
    private @Nullable Component refusal;
    private int succeeded;
    private int failed;

    public static RollbackTask refuse(Component reason) {
        RollbackTask task = new RollbackTask();
        task.refusal = reason;
        return task;
    }

    public RollbackTask then(Step step) {
        steps.addLast(step);
        return this;
    }

    public RollbackTask next(Step step) {
        steps.addFirst(step);
        return this;
    }

    public RollbackTask run(Runnable action) {
        return then(mc -> {
            action.run();
            return true;
        });
    }

    public RollbackTask waitUntil(Predicate<Minecraft> done, int timeout) {
        int[] waited = {0};
        return then(mc -> done.test(mc) || ++waited[0] >= timeout);
    }

    public RollbackTask commands(Supplier<List<String>> commands) {
        return then(new Step() {
            private @Nullable List<String> pending;
            private int sent;

            @Override
            public boolean tick(Minecraft mc) {
                if (pending == null) {
                    pending = commands.get();
                }
                int end = Math.min(pending.size(), sent + COMMANDS_PER_TICK);
                for (; sent < end; sent++) {
                    CommandSender.sendQuiet(pending.get(sent));
                }
                return sent >= pending.size();
            }
        });
    }

    public void note(Component note) {
        notes.add(note);
    }

    public void succeeded() {
        succeeded++;
    }

    public void failed(Component note) {
        failed++;
        notes.add(note);
    }

    public boolean failedEntirely() {
        return failed > 0 && succeeded == 0;
    }

    public @Nullable Component refusal() {
        return refusal;
    }

    public List<Component> notes() {
        return notes;
    }

    public boolean tick(Minecraft mc) {
        while (true) {
            if (current == null) {
                current = steps.pollFirst();
                if (current == null) {
                    return true;
                }
            }
            if (!current.tick(mc)) {
                return false;
            }
            current = null;
        }
    }
}
