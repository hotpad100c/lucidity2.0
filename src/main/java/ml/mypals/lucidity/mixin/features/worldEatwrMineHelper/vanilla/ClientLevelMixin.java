package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.vanilla;

import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void lucidity$rebuildProjectionSection(BlockPos pos, BlockState old, BlockState current, int updateFlags, CallbackInfo ci) {
        WorldEaterHelperManager.markProjectionDirty(pos);
        if (WorldEaterHelperManager.active() && WorldEaterHelperManager.isSelectedBlockType(current)) {
            Platform.invalidateSectionGraph();
        }
    }
}
