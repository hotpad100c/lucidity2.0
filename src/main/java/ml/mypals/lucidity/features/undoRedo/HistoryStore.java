package ml.mypals.lucidity.features.undoRedo;

import ml.mypals.lucidity.Lucidity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.stream.Stream;

final class HistoryStore {
    record Entry(long id, String kind, String dimension, String summary) {
    }

    private static final Path ROOT = FabricLoader.getInstance().getGameDir().resolve("lucidity").resolve("undo_history");

    private @Nullable Path dir;

    boolean isOpen() {
        return dir != null;
    }

    void open(String worldKey) {
        dir = ROOT.resolve(worldKey.replaceAll("[^a-zA-Z0-9._-]", "_"));
    }

    void close() {
        dir = null;
    }

    void wipe() {
        if (dir == null || !Files.isDirectory(dir)) return;
        try (Stream<Path> files = Files.walk(dir)) {
            files.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    Lucidity.LOGGER.warn("Could not delete undo history file {}", path, e);
                }
            });
        } catch (IOException e) {
            Lucidity.LOGGER.warn("Could not clear undo history in {}", dir, e);
        }
    }

    void write(Entry entry, Rollback rollback) {
        CompoundTag tag = new CompoundTag();
        rollback.save(tag);
        writeFile(file(entry.id()), tag);
    }

    @Nullable Rollback read(Entry entry) {
        Path file = file(entry.id());
        if (!Files.isRegularFile(file)) return null;
        try {
            return Rollback.load(entry.kind(), NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()));
        } catch (IOException | RuntimeException e) {
            Lucidity.LOGGER.warn("Could not read undo history entry {}", file, e);
            return null;
        }
    }

    void delete(Entry entry) {
        try {
            Files.deleteIfExists(file(entry.id()));
        } catch (IOException e) {
            Lucidity.LOGGER.warn("Could not delete undo history entry {}", entry.id(), e);
        }
    }

    void saveIndex(long nextId, Collection<Entry> undo, Collection<Entry> redo) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("next_id", nextId);
        tag.put("undo", entries(undo));
        tag.put("redo", entries(redo));
        writeFile(dir.resolve("index.nbt"), tag);
    }

    long loadIndex(Deque<Entry> undo, Deque<Entry> redo) {
        Path file = dir.resolve("index.nbt");
        if (!Files.isRegularFile(file)) return 0;
        try {
            CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            readEntries(tag.getListOrEmpty("undo"), undo);
            readEntries(tag.getListOrEmpty("redo"), redo);
            return tag.getLongOr("next_id", 0L);
        } catch (IOException | RuntimeException e) {
            Lucidity.LOGGER.warn("Could not read undo history index {}", file, e);
            return 0;
        }
    }

    private Path file(long id) {
        return dir.resolve(id + ".nbt");
    }

    private static void writeFile(Path file, CompoundTag tag) {
        try {
            Files.createDirectories(file.getParent());
            NbtIo.writeCompressed(tag, file);
        } catch (IOException e) {
            Lucidity.LOGGER.warn("Could not write undo history file {}", file, e);
        }
    }

    private static ListTag entries(Collection<Entry> entries) {
        ListTag list = new ListTag();
        for (Entry entry : entries) {
            CompoundTag tag = new CompoundTag();
            tag.putLong("id", entry.id());
            tag.putString("kind", entry.kind());
            tag.putString("dimension", entry.dimension());
            tag.putString("summary", entry.summary());
            list.add(tag);
        }
        return list;
    }

    private static void readEntries(ListTag list, Deque<Entry> into) {
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompoundOrEmpty(i);
            into.addLast(new Entry(tag.getLongOr("id", 0L), tag.getStringOr("kind", ""), tag.getStringOr("dimension", ""), tag.getStringOr("summary", "")));
        }
    }
}
