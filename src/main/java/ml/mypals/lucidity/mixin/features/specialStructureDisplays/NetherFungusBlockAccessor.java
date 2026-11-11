package ml.mypals.lucidity.mixin.features.specialStructureDisplays;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.NetherFungusBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(NetherFungusBlock.class)
public interface NetherFungusBlockAccessor {
    @Accessor
    Block getRequiredBlock();

    @Accessor
    ResourceKey<?> getFeature();
}
