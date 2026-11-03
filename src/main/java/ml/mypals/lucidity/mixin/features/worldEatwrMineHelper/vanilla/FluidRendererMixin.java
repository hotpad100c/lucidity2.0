package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.vanilla;

import ml.mypals.lucidity.features.worldEaterHelper.TransformedVertexConsumer;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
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
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static ml.mypals.lucidity.config.FeatureToggle.WORLD_EATER_MINE_HELPER;

@Mixin(FluidRenderer.class)
public abstract class FluidRendererMixin {
    @Unique
    private static final ThreadLocal<Boolean> RENDERING_COPY = ThreadLocal.withInitial(() -> false);

    @Shadow
    public abstract void tesselate(BlockAndTintGetter level, BlockPos pos, FluidRenderer.Output output, BlockState blockState, FluidState fluidState);

    @Inject(method = "tesselate", at = @At("TAIL"))
    private void renderLiftedCopy(BlockAndTintGetter level, BlockPos pos, FluidRenderer.Output output, BlockState blockState, FluidState fluidState, CallbackInfo ci) {
        if (RENDERING_COPY.get() || !WORLD_EATER_MINE_HELPER.getBooleanValue() || !WorldEaterHelperManager.shouldRender(blockState, pos)) {
            return;
        }
        Matrix4f transform = WorldEaterHelperManager.transform(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
        RENDERING_COPY.set(true);
        try {
            this.tesselate(level, pos, layer -> new TransformedVertexConsumer(output.getBuilder(layer), transform), blockState, fluidState);
        } finally {
            RENDERING_COPY.set(false);
        }
    }

    @WrapOperation(method = "tesselate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockAndTintGetter;cardinalLighting()Lnet/minecraft/world/level/CardinalLighting;"))
    private CardinalLighting unshaded(BlockAndTintGetter level, Operation<CardinalLighting> original) {
        return RENDERING_COPY.get() ? WorldEaterTransformState.UNSHADED : original.call(level);
    }

    @Inject(method = "getLightCoords", at = @At("HEAD"), cancellable = true)
    private void fullBright(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (RENDERING_COPY.get()) {
            cir.setReturnValue(LightCoordsUtil.FULL_BRIGHT);
        }
    }

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void showAllFaces(FluidState fluidState, BlockState blockState, net.minecraft.core.Direction direction, FluidState neighbor, CallbackInfoReturnable<Boolean> cir) {
        if (RENDERING_COPY.get()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isFaceOccludedByNeighbor", at = @At("HEAD"), cancellable = true)
    private static void notOccluded(net.minecraft.core.Direction direction, float height, BlockState neighborState, CallbackInfoReturnable<Boolean> cir) {
        if (RENDERING_COPY.get()) {
            cir.setReturnValue(false);
        }
    }
}
