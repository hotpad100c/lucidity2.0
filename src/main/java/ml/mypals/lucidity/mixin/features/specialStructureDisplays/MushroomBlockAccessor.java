package ml.mypals.lucidity.mixin.features.specialStructureDisplays;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.MushroomBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MushroomBlock.class)
public interface MushroomBlockAccessor {
    @Accessor
    ResourceKey<?> getFeature();
}
