package ml.mypals.lucidity.features.specialStructureDisplays;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.regex.Pattern;

//? if <26.3 {
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
//?} else {
/*import net.minecraft.world.level.levelgen.feature.Feature;
*///?}

public class FeatureSimulator {
    public static final int SEEDS = 32;
    private static final long BUDGET_NANOS = 8_000_000L;
    private static final int CACHE_SIZE = 256;
    private static final Pattern MUTATOR = Pattern.compile("set|add|remove|destroy|schedule|spawn|explode|update|send|broadcast");
    private static final Map<Method, Boolean> INHERITS_DEFAULT = new ConcurrentHashMap<>();
    private static final Map<CacheKey, Simulation> CACHE = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<CacheKey, Simulation> eldest) {
            return size() > CACHE_SIZE;
        }
    };
    private static long deadline;

    public record Simulation(int successes, int runs, int minHeight, int maxHeight, List<AABB> shape, Map<BlockPos, BlockState> reads) {
        public double chance() {
            return runs == 0 ? 0 : (double) successes / runs;
        }
    }

    private record CacheKey(BlockPos origin, ResourceKey<?> feature) {
    }

    private interface Placer {
        boolean place(WorldGenLevel level, RandomSource random, BlockPos origin);
    }

    public static void startScan() {
        deadline = System.nanoTime() + BUDGET_NANOS;
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public static @Nullable Simulation simulate(Level level, HolderLookup.Provider registries, ResourceKey<?> feature, BlockPos origin, Set<BlockPos> removed) {
        CacheKey key = new CacheKey(origin, feature);
        Simulation cached = CACHE.get(key);
        if (cached != null && stillValid(level, cached)) {
            return cached;
        }
        if (System.nanoTime() > deadline) {
            return null;
        }
        Placer placer = resolve(registries, feature);
        if (placer == null) {
            return null;
        }

        Map<BlockPos, BlockState> reads = new HashMap<>();
        Set<BlockPos> cells = new HashSet<>();
        int successes = 0;
        int minHeight = Integer.MAX_VALUE;
        int maxHeight = 0;
        for (int seed = 0; seed < SEEDS; seed++) {
            Map<BlockPos, BlockState> overlay = new HashMap<>();
            for (BlockPos pos : removed) {
                overlay.put(pos, level.getFluidState(pos).createLegacyBlock());
            }
            boolean placed;
            try {
                placed = placer.place(level(level, overlay, reads), RandomSource.create(seed), origin);
            } catch (Throwable t) {
                placed = false;
            }
            if (!placed) {
                continue;
            }
            successes++;
            int top = origin.getY();
            for (Map.Entry<BlockPos, BlockState> entry : overlay.entrySet()) {
                BlockPos pos = entry.getKey();
                BlockState now = entry.getValue();
                BlockState before = level.getBlockState(pos);
                if (removed.contains(pos) || now.isAir() || now.is(before.getBlock()) || now.is(BlockTags.DIRT) && before.is(BlockTags.DIRT)) {
                    continue;
                }
                cells.add(pos);
                top = Math.max(top, pos.getY());
            }
            minHeight = Math.min(minHeight, top - origin.getY() + 1);
            maxHeight = Math.max(maxHeight, top - origin.getY() + 1);
        }
        Simulation simulation = new Simulation(successes, SEEDS, successes == 0 ? 0 : minHeight, maxHeight, boxes(cells), reads);
        CACHE.put(key, simulation);
        return simulation;
    }

    private static boolean stillValid(Level level, Simulation simulation) {
        for (Map.Entry<BlockPos, BlockState> entry : simulation.reads().entrySet()) {
            if (level.getBlockState(entry.getKey()) != entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    static List<AABB> boxes(Set<BlockPos> cells) {
        TreeMap<Integer, Set<Long>> layers = new TreeMap<>();
        for (BlockPos pos : cells) {
            layers.computeIfAbsent(pos.getY(), y -> new HashSet<>()).add(BlockPos.asLong(pos.getX(), 0, pos.getZ()));
        }
        List<AABB> boxes = new ArrayList<>();
        Map<List<Integer>, Integer> open = new HashMap<>();
        for (Map.Entry<Integer, Set<Long>> layer : layers.entrySet()) {
            int y = layer.getKey();
            Set<Long> remaining = layer.getValue();
            List<Long> sorted = new ArrayList<>(remaining);
            sorted.sort((a, b) -> {
                int c = Integer.compare(BlockPos.getZ(a), BlockPos.getZ(b));
                return c != 0 ? c : Integer.compare(BlockPos.getX(a), BlockPos.getX(b));
            });
            Map<List<Integer>, Integer> next = new HashMap<>();
            for (long cell : sorted) {
                if (!remaining.contains(cell)) {
                    continue;
                }
                int x = BlockPos.getX(cell);
                int z = BlockPos.getZ(cell);
                int w = 1;
                while (remaining.contains(BlockPos.asLong(x + w, 0, z))) {
                    w++;
                }
                int d = 1;
                rows:
                while (true) {
                    for (int dx = 0; dx < w; dx++) {
                        if (!remaining.contains(BlockPos.asLong(x + dx, 0, z + d))) {
                            break rows;
                        }
                    }
                    d++;
                }
                for (int dz = 0; dz < d; dz++) {
                    for (int dx = 0; dx < w; dx++) {
                        remaining.remove(BlockPos.asLong(x + dx, 0, z + dz));
                    }
                }
                List<Integer> rect = List.of(x, z, w, d);
                Integer index = open.get(rect);
                if (index != null && boxes.get(index).maxY == y) {
                    AABB box = boxes.get(index);
                    boxes.set(index, box.setMaxY(y + 1));
                } else {
                    index = boxes.size();
                    boxes.add(new AABB(x, y, z, x + w, y + 1, z + d));
                }
                next.put(rect, index);
            }
            open = next;
        }
        return boxes;
    }

    private static WorldGenLevel level(Level level, Map<BlockPos, BlockState> overlay, Map<BlockPos, BlockState> reads) {
        InvocationHandler handler = new InvocationHandler() {
            private BlockState read(BlockPos pos) {
                BlockState state = overlay.get(pos);
                if (state != null) {
                    return state;
                }
                BlockPos immutable = pos.immutable();
                state = level.getBlockState(immutable);
                reads.putIfAbsent(immutable, state);
                return state;
            }

            @Override
            @SuppressWarnings("unchecked")
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();
                if (args != null && args.length > 0 && args[0] instanceof BlockPos pos) {
                    switch (name) {
                        case "getBlockState":
                            if (args.length == 1) {
                                return read(pos);
                            }
                            break;
                        case "getFluidState":
                            if (args.length == 1) {
                                return read(pos).getFluidState();
                            }
                            break;
                        case "isStateAtPosition":
                            return ((Predicate<BlockState>) args[1]).test(read(pos));
                        case "isFluidAtPosition":
                            return ((Predicate<FluidState>) args[1]).test(read(pos).getFluidState());
                        case "setBlock":
                            overlay.put(pos.immutable(), (BlockState) args[1]);
                            return true;
                        case "removeBlock", "destroyBlock":
                            overlay.put(pos.immutable(), read(pos).getFluidState().createLegacyBlock());
                            return true;
                        default:
                            break;
                    }
                }
                Class<?> owner = method.getDeclaringClass();
                if (method.isDefault() && (!owner.isInstance(level) || INHERITS_DEFAULT.computeIfAbsent(method, m -> inheritsDefault(level, m)))) {
                    return InvocationHandler.invokeDefault(proxy, method, args);
                }
                if (owner.isInstance(level) && method.getReturnType() != void.class && !MUTATOR.matcher(name).lookingAt()) {
                    try {
                        return method.invoke(level, args);
                    } catch (InvocationTargetException exception) {
                        throw exception.getCause();
                    }
                }
                return nothing(method);
            }
        };
        return (WorldGenLevel) Proxy.newProxyInstance(FeatureSimulator.class.getClassLoader(), new Class<?>[]{WorldGenLevel.class}, handler);
    }

    private static boolean inheritsDefault(Level level, Method method) {
        try {
            return level.getClass().getMethod(method.getName(), method.getParameterTypes()).getDeclaringClass().isInterface();
        } catch (NoSuchMethodException exception) {
            return true;
        }
    }

    private static @Nullable Object nothing(Method method) {
        Class<?> type = method.getReturnType();
        if (type == boolean.class) {
            return false;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0F;
        }
        if (type == double.class) {
            return 0.0;
        }
        if (type.isPrimitive() && type != void.class) {
            return 0;
        }
        return null;
    }

    //? if <26.3 {
    @SuppressWarnings("unchecked")
    private static @Nullable Placer resolve(HolderLookup.Provider registries, ResourceKey<?> key) {
        return registries.lookup(Registries.CONFIGURED_FEATURE)
                .flatMap(lookup -> lookup.get((ResourceKey<ConfiguredFeature<?, ?>>) key))
                .<Placer>map(holder -> (level, random, origin) -> holder.value().place(level, null, random, origin))
                .orElse(null);
    }
    //?} else {
    /*@SuppressWarnings("unchecked")
    private static @Nullable Placer resolve(HolderLookup.Provider registries, ResourceKey<?> key) {
        return registries.lookup(Registries.FEATURE)
                .flatMap(lookup -> lookup.get((ResourceKey<Feature>) key))
                .<Placer>map(holder -> (level, random, origin) -> holder.value().place(level, null, random, origin))
                .orElse(null);
    }
    *///?}
}
