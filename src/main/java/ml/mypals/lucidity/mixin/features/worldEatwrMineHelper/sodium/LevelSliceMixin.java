package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static ml.mypals.lucidity.config.FeatureToggle.WORLD_EATER_MINE_HELPER;

@Mixin(value = LevelSlice.class, remap = false)
public class LevelSliceMixin {
    @Shadow @Final private ClientLevel level;

    @WrapOperation(method = "prepare", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;hasOnlyAir()Z"), remap = false)
    private static boolean lucidity$buildSectionWithProjections(LevelChunkSection section, Operation<Boolean> original, @Local LevelChunk chunk, @Local(argsOnly = true) SectionPos pos) {
        return original.call(section) && !WorldEaterHelperManager.hasProjectionSource(chunk, pos.getY());
    }

    @Inject(method = "getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("HEAD"), cancellable = true, remap = false)
    private void lucidity$readCopySourceFromLevel(int x, int y, int z, CallbackInfoReturnable<BlockState> cir) {
        if (WORLD_EATER_MINE_HELPER.getBooleanValue() && WorldEaterTransformState.isRenderingTransformed()) {
            cir.setReturnValue(this.level.getBlockState(new BlockPos(x, y, z)));
        }
    }

    @Inject(method = "getBlockTint", at = @At("HEAD"), cancellable = true, remap = false)
    private void lucidity$readCopyTintFromLevel(BlockPos pos, ColorResolver resolver, CallbackInfoReturnable<Integer> cir) {
        if (WorldEaterTransformState.isRenderingTransformed()) {
            cir.setReturnValue(this.level.getBlockTint(pos, resolver));
        }
    }
}
