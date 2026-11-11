package ml.mypals.lucidity.mixin.features.blockGlow;

import ml.mypals.lucidity.features.blockGlow.GlowMeshes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class LevelChunkMixin {
	@Shadow
	@Final
	Level level;

	@Inject(method = "setBlockState", at = @At("RETURN"))
	private void lucidity$rebuildGlow(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
		if (this.level.isClientSide() && cir.getReturnValue() != null) {
			GlowMeshes.onBlockChanged(pos);
		}
	}
}
