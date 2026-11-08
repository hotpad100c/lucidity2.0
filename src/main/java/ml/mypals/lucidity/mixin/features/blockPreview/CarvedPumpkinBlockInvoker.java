package ml.mypals.lucidity.mixin.features.blockPreview;

import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CarvedPumpkinBlock.class)
public interface CarvedPumpkinBlockInvoker {
	@Invoker("getOrCreateSnowGolemFull")
	BlockPattern lucidity$getOrCreateSnowGolemFull();

	@Invoker("getOrCreateIronGolemFull")
	BlockPattern lucidity$getOrCreateIronGolemFull();

	@Invoker("getOrCreateCopperGolemFull")
	BlockPattern lucidity$getOrCreateCopperGolemFull();
}
