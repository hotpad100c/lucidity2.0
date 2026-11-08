package ml.mypals.lucidity.features.undoRedo.block;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record BlockBox(BlockPos min, BlockPos max) {
    public static BlockBox of(BlockPos a, BlockPos b) {
        return new BlockBox(
                new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ())),
                new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ())));
    }

    public long volume() {
        return (long) (max.getX() - min.getX() + 1) * (max.getY() - min.getY() + 1) * (max.getZ() - min.getZ() + 1);
    }

    public Iterable<BlockPos> positions() {
        return BlockPos.betweenClosed(min, max);
    }

    public static List<BlockBox> pack(Collection<BlockPos> positions, int maxVolume) {
        Set<Long> remaining = new HashSet<>();
        positions.forEach(pos -> remaining.add(pos.asLong()));
        List<BlockPos> sorted = new ArrayList<>(positions);
        sorted.sort(Comparator.comparingInt((BlockPos pos) -> pos.getY()).thenComparingInt(pos -> pos.getZ()).thenComparingInt(pos -> pos.getX()));
        List<BlockBox> boxes = new ArrayList<>();
        for (BlockPos start : sorted) {
            if (!remaining.contains(start.asLong())) continue;
            int x0 = start.getX(), y0 = start.getY(), z0 = start.getZ();
            int x1 = x0, y1 = y0, z1 = z0;
            while (x1 - x0 + 2 <= maxVolume && remaining.contains(BlockPos.asLong(x1 + 1, y0, z0))) x1++;
            while ((long) (x1 - x0 + 1) * (z1 - z0 + 2) <= maxVolume && filled(remaining, x0, x1, y0, y0, z1 + 1, z1 + 1)) z1++;
            while ((long) (x1 - x0 + 1) * (z1 - z0 + 1) * (y1 - y0 + 2) <= maxVolume && filled(remaining, x0, x1, y1 + 1, y1 + 1, z0, z1)) y1++;
            BlockBox box = new BlockBox(new BlockPos(x0, y0, z0), new BlockPos(x1, y1, z1));
            box.positions().forEach(pos -> remaining.remove(pos.asLong()));
            boxes.add(box);
        }
        return boxes;
    }

    private static boolean filled(Set<Long> remaining, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    if (!remaining.contains(BlockPos.asLong(x, y, z))) return false;
                }
            }
        }
        return true;
    }
}
