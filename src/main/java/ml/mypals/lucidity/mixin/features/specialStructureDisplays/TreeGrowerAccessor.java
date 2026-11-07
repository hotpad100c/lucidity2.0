package ml.mypals.lucidity.mixin.features.specialStructureDisplays;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if <26.3 {
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import java.util.Optional;
//?} else {
/*import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.feature.Feature;
*///?}

@Mixin(TreeGrower.class)
public interface TreeGrowerAccessor {
    @Accessor
    String getName();
    //? if <26.3 {
    @Accessor
    float getSecondaryChance();
    @Accessor
    Optional<ResourceKey<ConfiguredFeature<?, ?>>> getMegaTree();
    @Accessor
    Optional<ResourceKey<ConfiguredFeature<?, ?>>> getSecondaryMegaTree();
    @Accessor
    Optional<ResourceKey<ConfiguredFeature<?, ?>>> getTree();
    @Accessor
    Optional<ResourceKey<ConfiguredFeature<?, ?>>> getSecondaryTree();
    @Accessor
    Optional<ResourceKey<ConfiguredFeature<?, ?>>> getFlowers();
    @Accessor
    Optional<ResourceKey<ConfiguredFeature<?, ?>>> getSecondaryFlowers();
    //?} else {
    /*@Accessor
    WeightedList<ResourceKey<Feature>> getTrees();
    @Accessor
    WeightedList<ResourceKey<Feature>> getMegaTrees();
    @Accessor
    WeightedList<ResourceKey<Feature>> getFlowerTrees();
    *///?}
}
