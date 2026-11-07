package ml.mypals.lucidity.mixin.features.advancedAdvancedTooltip;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockBehaviour.Properties.class)
public interface BlockPropertiesAccessor {
    @Accessor("hasCollision")
    boolean lucidity$hasCollision();
    @Accessor("forceSolidOn")
    boolean lucidity$forceSolidOn();
    @Accessor("forceSolidOff")
    boolean lucidity$forceSolidOff();
}
