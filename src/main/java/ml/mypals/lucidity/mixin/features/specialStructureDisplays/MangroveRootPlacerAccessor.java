package ml.mypals.lucidity.mixin.features.specialStructureDisplays;

import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MangroveRootPlacer.class)
public interface MangroveRootPlacerAccessor {
    @Accessor
    MangroveRootPlacement getMangroveRootPlacement();
}
