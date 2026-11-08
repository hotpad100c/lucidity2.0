package ml.mypals.lucidity.features.undoRedo.recorder;

import ml.mypals.lucidity.features.commandHelper.CommandCoordinates;
import ml.mypals.lucidity.features.undoRedo.CommandSender;
import ml.mypals.lucidity.features.undoRedo.TagQueries;
import ml.mypals.lucidity.features.undoRedo.UndoRedoManager;
import ml.mypals.lucidity.features.undoRedo.block.BlockBox;
import ml.mypals.lucidity.features.undoRedo.block.BlockChanges;
import ml.mypals.lucidity.features.undoRedo.rollback.BlockCommandRollback;
import ml.mypals.lucidity.features.undoRedo.rollback.EntityCommands;
import ml.mypals.lucidity.features.undoRedo.rollback.EntityKillRollback;
import ml.mypals.lucidity.features.undoRedo.rollback.EntitySpawnRollback;
import ml.mypals.lucidity.features.undoRedo.rollback.PlacementRollback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static ml.mypals.lucidity.config.FeatureToggle.UNDO_REDO;
import static ml.mypals.lucidity.features.undoRedo.UndoRedoManager.text;

public final class ActionRecorder {
    private static final int RESULT_TICKS = 10;
    private static final int QUERY_TIMEOUT = 40;
    private static final int KILL_RESULT_TICKS = 30;
    private static final int SPAWN_WATCH_TICKS = 40;
    private static final int SUMMON_WATCH_TICKS = 80;
    private static final long MAX_VOLUME = 1 << 20;
    private static final int MAX_KILL_CANDIDATES = 512;
    private static final double DEFAULT_KILL_RADIUS = 512;
    private static final Pattern SELECTOR_TYPE = Pattern.compile("type=([a-z0-9_.:/-]+)");
    private static final Pattern SELECTOR_DISTANCE = Pattern.compile("distance=[0-9.]*\\.\\.([0-9.]+)");

    private record Outgoing(String command, @Nullable Pending pending) {
    }

    private record SpawnWatch(@Nullable String type, @Nullable Item item, Vec3 pos, double radius, int until, String dimension) {
        boolean matches(Entity entity) {
            if (entity.position().distanceTo(pos) > radius) return false;
            if (type != null) return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString().equals(type);
            ItemStack pick = entity.getPickResult();
            return pick != null && pick.is(item);
        }
    }

    private record PlacementStart(BlockHitResult hit, String item, String dimension, Map<Long, BlockState> before) {
    }

    private record PendingPlacement(PlacementStart start, Map<Long, BlockState> predicted, List<Long> placed, int finishAt) {
    }

    private abstract static class Pending {
        final String dimension;
        final int createdAt = UndoRedoManager.ticks();
        int finishAt;

        Pending(String dimension) {
            this.dimension = dimension;
        }

        abstract int outstanding();

        abstract void sent();

        abstract void finish(Minecraft mc);
    }

    private static boolean replaying;
    private static final ArrayDeque<Outgoing> outgoing = new ArrayDeque<>();
    private static final List<Pending> awaiting = new ArrayList<>();
    private static final List<SpawnWatch> watches = new ArrayList<>();
    private static final List<PendingPlacement> placements = new ArrayList<>();
    private static @Nullable PlacementStart placing;

    private ActionRecorder() {
    }

    public static void replaying(Runnable action) {
        replaying = true;
        try {
            action.run();
        } finally {
            replaying = false;
        }
    }

    private static boolean recording(Minecraft mc) {
        return UNDO_REDO.getBooleanValue() && !replaying && !CommandSender.bypassing() && mc.player != null && mc.level != null;
    }

    public static void clear() {
        outgoing.clear();
        awaiting.clear();
        watches.clear();
        placements.clear();
        placing = null;
    }

    public static boolean onSendCommand(String command) {
        if (CommandSender.bypassing()) return false;
        Minecraft mc = Minecraft.getInstance();
        Pending pending = recording(mc) ? capture(mc, new ParsedCommand(command.trim())) : null;
        if (outgoing.isEmpty() && (pending == null || pending.outstanding() <= 0)) {
            if (pending != null) {
                pending.sent();
                awaiting.add(pending);
            }
            return false;
        }
        outgoing.addLast(new Outgoing(command, pending));
        return true;
    }

    public static void tick(Minecraft mc) {
        int now = UndoRedoManager.ticks();
        while (!outgoing.isEmpty()) {
            Outgoing head = outgoing.peekFirst();
            Pending pending = head.pending();
            if (pending != null && pending.outstanding() > 0 && now - pending.createdAt < QUERY_TIMEOUT) break;
            outgoing.pollFirst();
            CommandSender.send(head.command());
            if (pending != null) {
                pending.sent();
                awaiting.add(pending);
            }
        }
        String dimension = UndoRedoManager.dimensionOf(mc);
        for (Iterator<Pending> it = awaiting.iterator(); it.hasNext(); ) {
            Pending pending = it.next();
            if (now < pending.finishAt) continue;
            it.remove();
            if (pending.dimension.equals(dimension)) pending.finish(mc);
        }
        for (Iterator<PendingPlacement> it = placements.iterator(); it.hasNext(); ) {
            PendingPlacement placement = it.next();
            if (now < placement.finishAt()) continue;
            it.remove();
            if (placement.start().dimension().equals(dimension)) finishPlacement(mc.level, placement);
        }
        watches.removeIf(watch -> now > watch.until());
    }

    private static @Nullable Pending capture(Minecraft mc, ParsedCommand command) {
        return switch (command.name()) {
            case "setblock" -> setblock(mc, command);
            case "fill" -> fill(mc, command);
            case "clone" -> clone(mc, command);
            case "kill" -> kill(mc, command);
            case "summon" -> {
                summon(mc, command);
                yield null;
            }
            default -> null;
        };
    }

    private static @Nullable Pending setblock(Minecraft mc, ParsedCommand command) {
        BlockPos pos = CommandCoordinates.blockPos(command.texts(), 1, mc.player);
        if (pos == null || command.size() < 5) return null;
        command.pin(1, pos);
        BlockCommandPending pending = new BlockCommandPending(mc, command);
        pending.capture.add(mc.level, new BlockBox(pos, pos), !command.hasAfter(5, "keep"), UndoRedoManager.canUseCommands(mc));
        return pending;
    }

    private static @Nullable Pending fill(Minecraft mc, ParsedCommand command) {
        String[] tokens = command.texts();
        BlockPos from = CommandCoordinates.blockPos(tokens, 1, mc.player);
        BlockPos to = CommandCoordinates.blockPos(tokens, 4, mc.player);
        if (from == null || to == null || command.size() < 8) return null;
        BlockBox box = BlockBox.of(from, to);
        if (box.volume() > MAX_VOLUME) {
            UndoRedoManager.warn(text("too_large", box.volume(), MAX_VOLUME));
            return null;
        }
        command.pin(1, from);
        command.pin(4, to);
        int replace = command.indexAfter(8, "replace");
        boolean overwritesAll = !command.hasAfter(8, "keep") && !command.hasAfter(8, "outline") && !command.hasAfter(8, "hollow")
                && (replace < 0 || replace == command.size() - 1);
        BlockCommandPending pending = new BlockCommandPending(mc, command);
        pending.capture.add(mc.level, box, overwritesAll, UndoRedoManager.canUseCommands(mc));
        return pending;
    }

    private static @Nullable Pending clone(Minecraft mc, ParsedCommand command) {
        String[] tokens = command.texts();
        int i = 1;
        String sourceLevel = null;
        if (command.token(i).equals("from")) {
            sourceLevel = command.token(i + 1);
            i += 2;
        }
        int begin = i;
        BlockPos first = CommandCoordinates.blockPos(tokens, i, mc.player);
        BlockPos second = CommandCoordinates.blockPos(tokens, i + 3, mc.player);
        if (first == null || second == null) return null;
        i += 6;
        String destinationLevel = sourceLevel;
        if (command.token(i).equals("to")) {
            destinationLevel = command.token(i + 1);
            i += 2;
        }
        int destinationIndex = i;
        BlockPos destination = CommandCoordinates.blockPos(tokens, i, mc.player);
        if (destination == null) return null;
        if (!isCurrentLevel(destinationLevel, mc.level)) {
            UndoRedoManager.warn(text("other_dimension"));
            return null;
        }
        BlockBox source = BlockBox.of(first, second);
        BlockPos size = source.max().subtract(source.min());
        BlockBox target = new BlockBox(destination, destination.offset(size));
        if (source.volume() > MAX_VOLUME) {
            UndoRedoManager.warn(text("too_large", source.volume(), MAX_VOLUME));
            return null;
        }
        command.pin(begin, first);
        command.pin(begin + 3, second);
        command.pin(destinationIndex, destination);
        boolean query = UndoRedoManager.canUseCommands(mc);
        boolean masked = command.hasAfter(i + 3, "masked") || command.hasAfter(i + 3, "filtered");
        BlockCommandPending pending = new BlockCommandPending(mc, command);
        pending.capture.add(mc.level, target, !masked, query);
        if (command.hasAfter(i + 3, "move") && isCurrentLevel(sourceLevel, mc.level)) {
            pending.capture.add(mc.level, source, true, query);
        }
        return pending;
    }

    private static boolean isCurrentLevel(@Nullable String name, ClientLevel level) {
        if (name == null) return true;
        Identifier id = Identifier.tryParse(name);
        return level.dimension().identifier().equals(id);
    }

    private static final class BlockCommandPending extends Pending {
        final AreaCapture capture = new AreaCapture();
        final String name;
        final String command;
        final String redoCommand;
        boolean succeeded;

        BlockCommandPending(Minecraft mc, ParsedCommand command) {
            super(UndoRedoManager.dimensionOf(mc));
            this.name = command.name();
            this.command = command.raw();
            this.redoCommand = command.pinned();
        }

        @Override
        int outstanding() {
            return capture.outstanding();
        }

        @Override
        void sent() {
            finishAt = UndoRedoManager.ticks() + RESULT_TICKS;
        }

        @Override
        void finish(Minecraft mc) {
            BlockChanges changes = capture.diff(mc.level, succeeded);
            if (capture.unloaded() > 0) {
                UndoRedoManager.warn(text("unloaded", capture.unloaded()));
            }
            if (changes.size() == 0) return;
            if (changes.partialNbt() > 0) {
                UndoRedoManager.warn(text("partial_nbt", changes.partialNbt()));
            }
            UndoRedoManager.record(new BlockCommandRollback(dimension, command, redoCommand, changes));
        }
    }

    private static @Nullable Pending kill(Minecraft mc, ParsedCommand command) {
        if (command.size() < 2 || !UndoRedoManager.canUseCommands(mc)) return null;
        String target = command.from(1);
        List<Entity> candidates = new ArrayList<>();
        UUID uuid = parseUuid(command.token(1));
        if (uuid != null) {
            Entity entity = EntityCommands.find(mc.level, uuid);
            if (entity != null && !(entity instanceof Player)) candidates.add(entity);
        } else if (target.startsWith("@e") || target.startsWith("@n")) {
            Matcher typeMatch = SELECTOR_TYPE.matcher(target);
            String type = typeMatch.find() ? withNamespace(typeMatch.group(1)) : null;
            Matcher distanceMatch = SELECTOR_DISTANCE.matcher(target);
            double radius = distanceMatch.find() ? Double.parseDouble(distanceMatch.group(1)) + 1 : DEFAULT_KILL_RADIUS;
            Vec3 origin = mc.player.position();
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity instanceof Player || entity.position().distanceTo(origin) > radius) continue;
                if (type != null && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString().equals(type)) continue;
                candidates.add(entity);
            }
            candidates.sort(Comparator.comparingDouble(entity -> entity.position().distanceToSqr(origin)));
            if (candidates.size() > MAX_KILL_CANDIDATES) candidates = new ArrayList<>(candidates.subList(0, MAX_KILL_CANDIDATES));
        }
        if (candidates.isEmpty()) return null;
        return new KillPending(mc, command.raw(), candidates);
    }

    private static @Nullable UUID parseUuid(String text) {
        try {
            return text.length() == 36 ? UUID.fromString(text) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String withNamespace(String id) {
        return id.contains(":") ? id : "minecraft:" + id;
    }

    private static final class KillPending extends Pending {
        record Candidate(UUID uuid, String type) {
        }

        final String command;
        final Map<UUID, Candidate> candidates = new LinkedHashMap<>();
        final Map<UUID, CompoundTag> nbt = new HashMap<>();
        int outstanding;
        int serverCount = -1;

        KillPending(Minecraft mc, String command, List<Entity> entities) {
            super(UndoRedoManager.dimensionOf(mc));
            this.command = command;
            for (Entity entity : entities) {
                UUID uuid = entity.getUUID();
                candidates.put(uuid, new Candidate(uuid, BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString()));
                if (TagQueries.entity(entity.getId(), tag -> {
                    outstanding--;
                    if (tag != null) nbt.put(uuid, tag);
                })) {
                    outstanding++;
                }
            }
        }

        @Override
        int outstanding() {
            return outstanding;
        }

        @Override
        void sent() {
            finishAt = UndoRedoManager.ticks() + KILL_RESULT_TICKS;
        }

        @Override
        void finish(Minecraft mc) {
            List<EntityKillRollback.Victim> victims = new ArrayList<>();
            Set<UUID> riders = new HashSet<>();
            int withoutNbt = 0;
            for (Candidate candidate : candidates.values()) {
                if (EntityCommands.alive(mc.level, candidate.uuid())) continue;
                CompoundTag tag = nbt.get(candidate.uuid());
                if (tag == null) {
                    withoutNbt++;
                    continue;
                }
                collectRiders(tag, riders);
                victims.add(new EntityKillRollback.Victim(candidate.uuid(), candidate.type(), tag));
            }
            victims.removeIf(victim -> riders.contains(victim.uuid()));
            if (withoutNbt > 0) {
                UndoRedoManager.warn(text("entity_no_nbt", withoutNbt));
            }
            int seen = victims.size() + withoutNbt + riders.size();
            if (serverCount > seen) {
                UndoRedoManager.warn(text("entity_unseen", serverCount, serverCount - seen));
            }
            if (!victims.isEmpty()) {
                UndoRedoManager.record(new EntityKillRollback(dimension, command, victims));
            }
        }

        private static void collectRiders(CompoundTag tag, Set<UUID> into) {
            ListTag passengers = tag.getListOrEmpty("Passengers");
            for (int i = 0; i < passengers.size(); i++) {
                CompoundTag passenger = passengers.getCompoundOrEmpty(i);
                passenger.getIntArray("UUID").ifPresent(ints -> into.add(UUIDUtil.uuidFromIntArray(ints)));
                collectRiders(passenger, into);
            }
        }
    }

    public static void onSystemMessage(Component message) {
        if (!(message.getContents() instanceof TranslatableContents translatable)) return;
        if (translatable.getKey().startsWith("commands.") && translatable.getKey().contains(".success")) {
            for (Pending pending : awaiting) {
                if (pending instanceof BlockCommandPending block && !block.succeeded && translatable.getKey().startsWith("commands." + block.name + ".")) {
                    block.succeeded = true;
                    break;
                }
            }
        }
        int count = switch (translatable.getKey()) {
            case "commands.kill.success.single" -> 1;
            case "commands.kill.success.multiple" -> translatable.getArgs().length > 0 ? parseCount(translatable.getArgs()[0]) : -1;
            default -> -1;
        };
        if (count < 0) return;
        for (int i = awaiting.size() - 1; i >= 0; i--) {
            if (awaiting.get(i) instanceof KillPending kill && kill.serverCount < 0) {
                kill.serverCount = count;
                return;
            }
        }
    }

    private static int parseCount(Object arg) {
        try {
            return Integer.parseInt(arg instanceof Component component ? component.getString() : String.valueOf(arg));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void summon(Minecraft mc, ParsedCommand command) {
        if (command.size() < 2) return;
        String type = withNamespace(command.token(1));
        Vec3 pos = command.size() >= 5 ? CommandCoordinates.vec3(command.texts(), 2, mc.player, true) : mc.player.position();
        if (pos == null) return;
        watches.add(new SpawnWatch(type, null, pos, 2.5, UndoRedoManager.ticks() + SUMMON_WATCH_TICKS, UndoRedoManager.dimensionOf(mc)));
    }

    public static void onEntityAdded(Entity entity) {
        if (watches.isEmpty() || entity instanceof Player) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        String dimension = UndoRedoManager.dimensionOf(mc);
        for (Iterator<SpawnWatch> it = watches.iterator(); it.hasNext(); ) {
            SpawnWatch watch = it.next();
            if (!watch.dimension().equals(dimension) || !watch.matches(entity)) continue;
            it.remove();
            String type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
            UndoRedoManager.record(new EntitySpawnRollback(dimension, entity.getUUID(), type, entity.position(), new CompoundTag()));
            return;
        }
    }

    private static boolean building(Minecraft mc) {
        GameType mode = mc.gameMode.getPlayerMode();
        return mode == GameType.SURVIVAL || mode == GameType.CREATIVE;
    }

    public static void beforeUseItemOn(LocalPlayer player, InteractionHand hand, BlockHitResult hit) {
        Minecraft mc = Minecraft.getInstance();
        placing = null;
        if (!recording(mc) || !building(mc)) return;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) return;
        String dimension = UndoRedoManager.dimensionOf(mc);
        if (!(stack.getItem() instanceof BlockItem)) {
            watches.add(new SpawnWatch(null, stack.getItem(), hit.getLocation(), 4, UndoRedoManager.ticks() + SPAWN_WATCH_TICKS, dimension));
            return;
        }
        BlockPos clicked = hit.getBlockPos();
        BlockBox around = BlockBox.of(clicked, clicked.relative(hit.getDirection()));
        BlockBox box = new BlockBox(around.min().offset(-1, -1, -1), around.max().offset(1, 1, 1));
        Map<Long, BlockState> before = new LinkedHashMap<>();
        for (BlockPos pos : box.positions()) {
            if (mc.level.hasChunkAt(pos)) before.put(pos.asLong(), mc.level.getBlockState(pos));
        }
        placing = new PlacementStart(hit, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), dimension, before);
    }

    public static void afterUseItemOn() {
        PlacementStart start = placing;
        placing = null;
        ClientLevel level = Minecraft.getInstance().level;
        if (start == null || level == null) return;
        Map<Long, BlockState> predicted = new LinkedHashMap<>();
        List<Long> placed = new ArrayList<>();
        start.before().forEach((key, before) -> {
            BlockState now = level.getBlockState(BlockPos.of(key));
            if (now.equals(before)) return;
            predicted.put(key, now);
            if (before.canBeReplaced() && !now.isAir() && !now.is(before.getBlock())) placed.add(key);
        });
        if (placed.isEmpty()) return;
        placements.add(new PendingPlacement(start, predicted, placed, UndoRedoManager.ticks() + RESULT_TICKS));
    }

    private static void finishPlacement(ClientLevel level, PendingPlacement placement) {
        BlockChanges.Builder changes = new BlockChanges.Builder();
        placement.predicted().forEach((key, predicted) -> {
            BlockPos pos = BlockPos.of(key);
            BlockState before = placement.start().before().get(key);
            BlockState now = level.getBlockState(pos);
            if (now.equals(before)) return;
            changes.add(pos, before, now.is(predicted.getBlock()) ? predicted : now, null);
        });
        long[] placed = placement.placed().stream()
                .filter(key -> !level.getBlockState(BlockPos.of(key)).equals(placement.start().before().get(key)))
                .mapToLong(Long::longValue)
                .toArray();
        if (placed.length == 0 || changes.isEmpty()) return;
        PlacementStart start = placement.start();
        UndoRedoManager.record(new PlacementRollback(start.dimension(), start.item(), start.hit(), changes.build(), placed));
    }

    public static void beforeUseItem(Player player, InteractionHand hand) {
        Minecraft mc = Minecraft.getInstance();
        if (!recording(mc) || !building(mc)) return;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || stack.getItem() instanceof BlockItem) return;
        watches.add(new SpawnWatch(null, stack.getItem(), player.getEyePosition(), 8, UndoRedoManager.ticks() + SPAWN_WATCH_TICKS, UndoRedoManager.dimensionOf(mc)));
    }
}
