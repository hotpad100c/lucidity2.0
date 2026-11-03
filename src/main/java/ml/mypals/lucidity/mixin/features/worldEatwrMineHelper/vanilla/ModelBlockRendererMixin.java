package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.vanilla;

import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static ml.mypals.lucidity.config.FeatureToggle.WORLD_EATER_MINE_HELPER;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
    @Unique
    private static final ThreadLocal<ModelBlockRenderer> COPY_RENDERER = ThreadLocal.withInitial(
            () -> new ModelBlockRenderer(false, false, Minecraft.getInstance().getBlockColors()));

    @Inject(method = "tesselateBlock", at = @At("HEAD"))
    private void renderLiftedCopy(BlockQuadOutput output, float x, float y, float z, BlockAndTintGetter level, BlockPos pos,
                                  BlockState blockState, BlockStateModel model, long seed, CallbackInfo ci) {
        if (WorldEaterTransformState.isRenderingTransformed() || !WORLD_EATER_MINE_HELPER.getBooleanValue() || !WorldEaterHelperManager.shouldRender(blockState, pos)) {
            return;
        }
        Matrix4f transform = WorldEaterHelperManager.transform(0, 0, 0);
        WorldEaterTransformState.begin(transform);
        try {
            COPY_RENDERER.get().tesselateBlock((qx, qy, qz, quad, instance) -> {
                instance.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
                output.put(qx, qy, qz, lucidity$transform(quad, transform), instance);
            }, x, y, z, level, pos, blockState, model, seed);
        } finally {
            WorldEaterTransformState.end();
        }
    }

    @Unique
    private static BakedQuad lucidity$transform(BakedQuad quad, Matrix4f transform) {
        return new BakedQuad(
                lucidity$transform(quad.position0(), transform), lucidity$transform(quad.position1(), transform),
                lucidity$transform(quad.position2(), transform), lucidity$transform(quad.position3(), transform),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                quad.direction(), quad.materialInfo());
    }

    @Unique
    private static Vector3fc lucidity$transform(Vector3fc position, Matrix4f transform) {
        return transform.transformPosition(new Vector3f(position));
    }
}
