package ml.mypals.lucidity.mixin.features.specialStructureDisplays;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RootPlacer.class)
public interface RootPlacerAccessor {
    @Accessor
    IntProvider getTrunkOffsetY();
}
