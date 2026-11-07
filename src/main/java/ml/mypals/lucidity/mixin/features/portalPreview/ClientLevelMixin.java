package ml.mypals.lucidity.mixin.features.portalPreview;

import ml.mypals.lucidity.features.portalPreview.PortalPreviewManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
	@Inject(method = "sendBlockUpdated", at = @At("HEAD"))
	private void lucidity$trackPortalRemoval(BlockPos pos, BlockState old, BlockState current, int updateFlags, CallbackInfo ci) {
		PortalPreviewManager.onBlockChanged(pos, old.is(Blocks.NETHER_PORTAL), current.is(Blocks.NETHER_PORTAL));
	}
}
