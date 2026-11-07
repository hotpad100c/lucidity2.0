package ml.mypals.lucidity.mixin.features.specialStructureDisplays;

import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.trunkplacers.UpwardsBranchingTrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(UpwardsBranchingTrunkPlacer.class)
public interface UpwardsBranchingTrunkPlacerAccessor {
    @Accessor
    HolderSet<Block> getCanGrowThrough();
}
