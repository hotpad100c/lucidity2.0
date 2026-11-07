package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.vanilla;

import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.CardinalLighting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FluidRenderer.class)
public abstract class FluidRendererMixin {
    @WrapOperation(method = "tesselate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockAndTintGetter;cardinalLighting()Lnet/minecraft/world/level/CardinalLighting;"))
    private CardinalLighting unshaded(BlockAndTintGetter level, Operation<CardinalLighting> original) {
        return WorldEaterTransformState.isRenderingTransformed() ? WorldEaterTransformState.UNSHADED : original.call(level);
    }

    @Inject(method = "getLightCoords", at = @At("HEAD"), cancellable = true)
    private void fullBright(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (WorldEaterTransformState.isRenderingTransformed()) {
            cir.setReturnValue(LightCoordsUtil.FULL_BRIGHT);
        }
    }

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void showAllFaces(FluidState fluidState, BlockState blockState, net.minecraft.core.Direction direction, FluidState neighbor, CallbackInfoReturnable<Boolean> cir) {
        if (WorldEaterTransformState.isRenderingTransformed()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isFaceOccludedByNeighbor", at = @At("HEAD"), cancellable = true)
    private static void notOccluded(net.minecraft.core.Direction direction, float height, BlockState neighborState, CallbackInfoReturnable<Boolean> cir) {
        if (WorldEaterTransformState.isRenderingTransformed()) {
            cir.setReturnValue(false);
        }
    }
}
