package ml.mypals.lucidity.mixin.features.blockPreview;

import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WitherSkullBlock.class)
public interface WitherSkullBlockInvoker {
	@Invoker("getOrCreateWitherFull")
	static BlockPattern lucidity$getOrCreateWitherFull() {
		throw new AssertionError();
	}
}
