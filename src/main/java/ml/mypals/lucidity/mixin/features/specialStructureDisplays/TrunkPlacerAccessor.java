package ml.mypals.lucidity.mixin.features.specialStructureDisplays;

import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TrunkPlacer.class)
public interface TrunkPlacerAccessor {
    @Accessor
    int getHeightRandA();
    @Accessor
    int getHeightRandB();
}
