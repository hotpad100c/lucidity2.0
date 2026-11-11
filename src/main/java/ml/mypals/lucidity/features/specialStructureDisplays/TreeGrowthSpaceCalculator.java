package ml.mypals.lucidity.features.specialStructureDisplays;

import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.MangroveRootPlacerAccessor;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.MushroomBlockAccessor;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.NetherFungusBlockAccessor;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.RootPlacerAccessor;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.SaplingBlockAccessor;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.TreeGrowerAccessor;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.TrunkPlacerAccessor;
import ml.mypals.lucidity.mixin.features.specialStructureDisplays.UpwardsBranchingTrunkPlacerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherFungusBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.UpwardsBranchingTrunkPlacer;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

//? if <26.3 {
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
//?} else {
/*import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
*///?}

public class TreeGrowthSpaceCalculator {
    public static final int MIN_GROWTH_LIGHT = 9;
    public static final int MAX_MUSHROOM_LIGHT = 12;
    private static final int MAX_BLOCKERS = 128;
    private static @Nullable CompletableFuture<HolderLookup.@Nullable Provider> vanillaRegistries;

    public record Prediction(BlockPos origin, String treeName, boolean mega, int minHeight, int maxHeight, double chance,
                             List<AABB> space, List<AABB> canopy, List<BlockPos> blockers, @Nullable String problem) {
    }

    private record Candidate(@Nullable ResourceKey<?> key, double weight) {
    }

    private record TreeSpec(TrunkPlacer trunkPlacer, FeatureSize minimumSize, Optional<RootPlacer> rootPlacer, boolean ignoreVines) {
    }

    private record Evaluation(double chance, int minHeight, int maxHeight, List<AABB> space, List<BlockPos> blockers) {
    }

    public static boolean isGrowable(BlockState state) {
        Block block = state.getBlock();
        return block instanceof SaplingBlock || block instanceof AzaleaBlock || block instanceof NetherFungusBlock || block instanceof MushroomBlock;
    }

    public static @Nullable Prediction predict(Level level, BlockPos pos, BlockState state) {
        HolderLookup.Provider registries = registries();
        if (registries == null) {
            return null;
        }
        Block block = state.getBlock();
        String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
        if (block instanceof NetherFungusBlock fungus) {
            NetherFungusBlockAccessor accessor = (NetherFungusBlockAccessor) fungus;
            Block required = accessor.getRequiredBlock();
            if (!level.getBlockState(pos.below()).is(required)) {
                return new Prediction(pos, blockName, false, 0, 0, 0, List.of(), List.of(), List.of(),
                        "needs " + BuiltInRegistries.BLOCK.getKey(required).getPath());
            }
            return simulated(level, registries, pos, blockName, accessor.getFeature(), Set.of(), null);
        }
        if (block instanceof MushroomBlock mushroom) {
            String problem = null;
            int light = level.getRawBrightness(pos, 0);
            if (!level.getBlockState(pos.below()).is(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT) && light > MAX_MUSHROOM_LIGHT) {
                problem = "light " + light + " > " + MAX_MUSHROOM_LIGHT;
            }
            return simulated(level, registries, pos, blockName, ((MushroomBlockAccessor) mushroom).getFeature(), Set.of(pos), problem);
        }
        TreeGrower grower = treeGrower(state);
        if (grower == null) {
            return null;
        }
        if (block instanceof MangrovePropaguleBlock && state.getValue(BlockStateProperties.HANGING)) {
            return null;
        }
        TreeGrowerAccessor accessor = (TreeGrowerAccessor) (Object) grower;
        String name = accessor.getName();

        List<Candidate> megaCandidates = megaCandidates(accessor);
        BlockPos megaOrigin = megaCandidates.isEmpty() ? null : findTwoByTwoOrigin(level, pos, state.getBlock());
        boolean mega = megaOrigin != null;
        BlockPos origin = mega ? megaOrigin : pos;
        Set<BlockPos> saplingCells = mega
                ? Set.of(origin, origin.east(), origin.south(), origin.south().east())
                : Set.of(pos);
        List<Candidate> candidates = mega ? megaCandidates : normalCandidates(accessor, hasFlowers(level, pos));
        if (candidates.isEmpty()) {
            return new Prediction(origin, name, false, 0, 0, 0, List.of(), List.of(), List.of(), megaCandidates.isEmpty() ? "no tree" : "needs 2x2");
        }

        double totalWeight = 0;
        double chance = 0;
        Evaluation shown = null;
        ResourceKey<?> shownKey = null;
        double shownWeight = -1;
        for (Candidate candidate : candidates) {
            totalWeight += candidate.weight();
            TreeSpec spec = candidate.key() == null ? null : resolve(registries, candidate.key());
            if (spec == null) {
                continue;
            }
            Evaluation evaluation = evaluate(level, origin, saplingCells, spec);
            chance += candidate.weight() * evaluation.chance();
            if (candidate.weight() > shownWeight) {
                shown = evaluation;
                shownKey = candidate.key();
                shownWeight = candidate.weight();
            }
        }
        if (shown == null || totalWeight <= 0) {
            return new Prediction(origin, name, mega, 0, 0, 0, List.of(), List.of(), List.of(), "unknown tree");
        }

        String problem = null;
        if (block instanceof SaplingBlock && !(block instanceof MangrovePropaguleBlock)) {
            int light = level.getMaxLocalRawBrightness(pos.above());
            if (light < MIN_GROWTH_LIGHT) {
                problem = "light " + light + " < " + MIN_GROWTH_LIGHT;
            }
        }
        FeatureSimulator.Simulation canopy = FeatureSimulator.simulate(level, registries, shownKey, origin, saplingCells);
        return new Prediction(origin, name, mega, shown.minHeight(), shown.maxHeight(), chance / totalWeight,
                shown.space(), canopy == null ? List.of() : canopy.shape(), shown.blockers(), problem);
    }

    private static @Nullable Prediction simulated(Level level, HolderLookup.Provider registries, BlockPos pos, String name,
                                                  ResourceKey<?> feature, Set<BlockPos> removed, @Nullable String problem) {
        FeatureSimulator.Simulation simulation = FeatureSimulator.simulate(level, registries, feature, pos, removed);
        if (simulation == null) {
            return null;
        }
        if (problem == null && simulation.successes() == 0) {
            problem = "no room";
        }
        return new Prediction(pos, name, false, simulation.minHeight(), simulation.maxHeight(), simulation.chance(),
                List.of(), simulation.shape(), List.of(), problem);
    }

    private static Evaluation evaluate(Level level, BlockPos origin, Set<BlockPos> saplingCells, TreeSpec spec) {
        TrunkPlacer trunkPlacer = spec.trunkPlacer();
        TrunkPlacerAccessor heights = (TrunkPlacerAccessor) trunkPlacer;
        int baseHeight = trunkPlacer.getBaseHeight();
        int randA = heights.getHeightRandA();
        int randB = heights.getHeightRandB();
        int minOffset = 0;
        int maxOffset = 0;
        HolderSet<Block> rootsGrowThrough = null;
        if (spec.rootPlacer().isPresent()) {
            IntProvider trunkOffset = ((RootPlacerAccessor) spec.rootPlacer().get()).getTrunkOffsetY();
            minOffset = trunkOffset.minInclusive();
            maxOffset = trunkOffset.maxInclusive();
            if (spec.rootPlacer().get() instanceof MangroveRootPlacer mangrove) {
                rootsGrowThrough = ((MangroveRootPlacerAccessor) mangrove).getMangroveRootPlacement().canGrowThrough();
            }
        }
        HolderSet<Block> trunkGrowsThrough = trunkPlacer instanceof UpwardsBranchingTrunkPlacer upwards
                ? ((UpwardsBranchingTrunkPlacerAccessor) upwards).getCanGrowThrough()
                : null;

        Map<BlockPos, Boolean> trunkFree = new HashMap<>();
        Map<BlockPos, Boolean> rootFree = new HashMap<>();
        TreeMap<Integer, Integer> radiusAtY = new TreeMap<>();
        Set<BlockPos> blockers = new LinkedHashSet<>();
        int successes = 0;
        int outcomes = 0;

        for (int offset = minOffset; offset <= maxOffset; offset++) {
            BlockPos trunkOrigin = origin.above(offset);
            boolean rootsFit = true;
            for (int y = origin.getY(); y < trunkOrigin.getY(); y++) {
                BlockPos pos = new BlockPos(origin.getX(), y, origin.getZ());
                HolderSet<Block> growThrough = rootsGrowThrough;
                if (!rootFree.computeIfAbsent(pos, p -> {
                    BlockState s = stateAfterSaplingRemoval(level, p, saplingCells);
                    return validTreePos(s) || (growThrough != null && s.is(growThrough));
                })) {
                    rootsFit = false;
                    blockers.add(pos);
                }
            }
            for (int a = 0; a <= randA; a++) {
                for (int b = 0; b <= randB; b++) {
                    int treeHeight = baseHeight + a + b;
                    outcomes++;
                    for (int y = 0; y <= treeHeight + 1; y++) {
                        radiusAtY.merge(trunkOrigin.getY() + y, spec.minimumSize().getSizeAtHeight(treeHeight, y), Math::max);
                    }
                    int minY = Math.min(origin.getY(), trunkOrigin.getY());
                    int maxY = Math.max(origin.getY(), trunkOrigin.getY()) + treeHeight + 1;
                    if (!rootsFit || minY < level.getMinY() + 1 || maxY > level.getMaxY() + 1) {
                        continue;
                    }
                    int clipped = maxFreeTreeHeight(level, treeHeight, trunkOrigin, spec, saplingCells, trunkGrowsThrough, trunkFree);
                    if (clipped >= treeHeight || spec.minimumSize().minClippedHeight().isPresent() && clipped >= spec.minimumSize().minClippedHeight().getAsInt()) {
                        successes++;
                    }
                }
            }
        }

        List<AABB> space = new ArrayList<>();
        Integer runStart = null;
        int runRadius = -1;
        int previousY = Integer.MIN_VALUE;
        for (Map.Entry<Integer, Integer> entry : radiusAtY.entrySet()) {
            int y = entry.getKey();
            int r = entry.getValue();
            if (runStart == null || r != runRadius || y != previousY + 1) {
                if (runStart != null) {
                    space.add(layerBox(origin, runStart, previousY, runRadius));
                }
                runStart = y;
                runRadius = r;
            }
            previousY = y;
            for (int x = -r; x <= r && blockers.size() < MAX_BLOCKERS; x++) {
                for (int z = -r; z <= r && blockers.size() < MAX_BLOCKERS; z++) {
                    BlockPos pos = new BlockPos(origin.getX() + x, y, origin.getZ() + z);
                    if (!isTrunkFree(level, pos, spec, saplingCells, trunkGrowsThrough, trunkFree)) {
                        blockers.add(pos);
                    }
                }
            }
        }
        if (runStart != null) {
            space.add(layerBox(origin, runStart, previousY, runRadius));
        }

        return new Evaluation(outcomes == 0 ? 0 : (double) successes / outcomes, baseHeight, baseHeight + randA + randB,
                space, List.copyOf(blockers));
    }

    private static AABB layerBox(BlockPos origin, int fromY, int toY, int radius) {
        return new AABB(origin.getX() - radius, fromY, origin.getZ() - radius,
                origin.getX() + radius + 1, toY + 1, origin.getZ() + radius + 1);
    }

    private static int maxFreeTreeHeight(Level level, int treeHeight, BlockPos trunkOrigin, TreeSpec spec, Set<BlockPos> saplingCells,
                                         @Nullable HolderSet<Block> growThrough, Map<BlockPos, Boolean> cache) {
        for (int y = 0; y <= treeHeight + 1; y++) {
            int r = spec.minimumSize().getSizeAtHeight(treeHeight, y);
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (!isTrunkFree(level, trunkOrigin.offset(x, y, z), spec, saplingCells, growThrough, cache)) {
                        return y - 2;
                    }
                }
            }
        }
        return treeHeight;
    }

    private static boolean isTrunkFree(Level level, BlockPos pos, TreeSpec spec, Set<BlockPos> saplingCells,
                                       @Nullable HolderSet<Block> growThrough, Map<BlockPos, Boolean> cache) {
        return cache.computeIfAbsent(pos, p -> {
            BlockState s = stateAfterSaplingRemoval(level, p, saplingCells);
            if (!spec.ignoreVines() && s.is(Blocks.VINE)) {
                return false;
            }
            return validTreePos(s) || s.is(BlockTags.LOGS) || (growThrough != null && s.is(growThrough));
        });
    }

    private static boolean validTreePos(BlockState state) {
        return state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES);
    }

    private static BlockState stateAfterSaplingRemoval(Level level, BlockPos pos, Set<BlockPos> saplingCells) {
        return saplingCells.contains(pos) ? level.getFluidState(pos).createLegacyBlock() : level.getBlockState(pos);
    }

    private static @Nullable BlockPos findTwoByTwoOrigin(Level level, BlockPos pos, Block block) {
        for (int dx = 0; dx >= -1; dx--) {
            for (int dz = 0; dz >= -1; dz--) {
                if (level.getBlockState(pos.offset(dx, 0, dz)).is(block)
                        && level.getBlockState(pos.offset(dx + 1, 0, dz)).is(block)
                        && level.getBlockState(pos.offset(dx, 0, dz + 1)).is(block)
                        && level.getBlockState(pos.offset(dx + 1, 0, dz + 1)).is(block)) {
                    return pos.offset(dx, 0, dz);
                }
            }
        }
        return null;
    }

    private static boolean hasFlowers(Level level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            if (level.getBlockState(p).is(BlockTags.FLOWERS)) {
                return true;
            }
        }
        return false;
    }

    private static @Nullable TreeGrower treeGrower(BlockState state) {
        if (state.getBlock() instanceof SaplingBlock sapling) {
            return ((SaplingBlockAccessor) sapling).getTreeGrower();
        }
        if (state.getBlock() instanceof AzaleaBlock) {
            return TreeGrower.AZALEA;
        }
        return null;
    }

    private static HolderLookup.@Nullable Provider registries() {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (vanillaRegistries == null) {
            vanillaRegistries = CompletableFuture.supplyAsync(() -> {
                try {
                    //? if <26.3 {
                    return VanillaRegistries.createLookup();
                    //?} else {
                    /*return VanillaRegistries.createWorldLookup();
                    *///?}
                } catch (Throwable t) {
                    Lucidity.LOGGER.error("Failed to build vanilla tree features for the tree growth space display", t);
                    return null;
                }
            });
        }
        return vanillaRegistries.getNow(null);
    }

    //? if <26.3 {
    @SuppressWarnings("unchecked")
    private static @Nullable TreeSpec resolve(HolderLookup.Provider registries, ResourceKey<?> key) {
        return registries.lookup(Registries.CONFIGURED_FEATURE)
                .flatMap(lookup -> lookup.get((ResourceKey<ConfiguredFeature<?, ?>>) key))
                .map(holder -> holder.value().config() instanceof TreeConfiguration config
                        ? new TreeSpec(config.trunkPlacer, config.minimumSize, config.rootPlacer, config.ignoreVines)
                        : null)
                .orElse(null);
    }

    private static List<Candidate> megaCandidates(TreeGrowerAccessor grower) {
        List<Candidate> candidates = new ArrayList<>();
        double secondaryChance = grower.getSecondaryChance();
        grower.getSecondaryMegaTree().ifPresent(key -> candidates.add(new Candidate(key, secondaryChance)));
        grower.getMegaTree().ifPresent(key -> candidates.add(new Candidate(key, candidates.isEmpty() ? 1 : 1 - secondaryChance)));
        return candidates;
    }

    private static List<Candidate> normalCandidates(TreeGrowerAccessor grower, boolean hasFlowers) {
        double secondaryChance = grower.getSecondaryChance();
        Optional<ResourceKey<ConfiguredFeature<?, ?>>> primary = hasFlowers && grower.getFlowers().isPresent() ? grower.getFlowers() : grower.getTree();
        Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondary = hasFlowers && grower.getSecondaryFlowers().isPresent() ? grower.getSecondaryFlowers() : grower.getSecondaryTree();
        if (primary.isEmpty() && secondary.isEmpty()) {
            return List.of();
        }
        List<Candidate> candidates = new ArrayList<>();
        secondary.ifPresent(key -> candidates.add(new Candidate(key, secondaryChance)));
        candidates.add(new Candidate(primary.orElse(null), secondary.isPresent() ? 1 - secondaryChance : 1));
        return candidates;
    }
    //?} else {
    /*private static @Nullable TreeSpec resolve(HolderLookup.Provider registries, ResourceKey<?> key) {
        @SuppressWarnings("unchecked")
        ResourceKey<Feature> featureKey = (ResourceKey<Feature>) key;
        return registries.lookup(Registries.FEATURE)
                .flatMap(lookup -> lookup.get(featureKey))
                .map(holder -> holder.value() instanceof TreeFeature tree
                        ? new TreeSpec(tree.trunkPlacer(), tree.minimumSize(), tree.rootPlacer(), tree.ignoreVines())
                        : null)
                .orElse(null);
    }

    private static List<Candidate> megaCandidates(TreeGrowerAccessor grower) {
        return weighted(grower.getMegaTrees());
    }

    private static List<Candidate> normalCandidates(TreeGrowerAccessor grower, boolean hasFlowers) {
        return weighted(hasFlowers && !grower.getFlowerTrees().isEmpty() ? grower.getFlowerTrees() : grower.getTrees());
    }

    private static List<Candidate> weighted(WeightedList<ResourceKey<Feature>> list) {
        return list.unwrap().stream().map(w -> new Candidate(w.value(), w.weight())).toList();
    }
    *///?}
}
