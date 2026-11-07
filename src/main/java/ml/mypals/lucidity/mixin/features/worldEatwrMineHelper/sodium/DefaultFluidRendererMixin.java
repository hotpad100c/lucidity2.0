package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.sodium;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import net.caffeinemc.mods.sodium.api.util.NormI8;
import net.caffeinemc.mods.sodium.client.model.color.ColorProvider;
import net.caffeinemc.mods.sodium.client.model.light.LightPipeline;
import net.caffeinemc.mods.sodium.client.model.light.data.QuadLightData;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadViewMutable;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DefaultFluidRenderer.class, remap = false)
public class DefaultFluidRendererMixin {

    @Shadow @Final private float[] brightness;
    @Shadow @Final private QuadLightData quadLightData;
    @Shadow @Final private ChunkVertexEncoder.Vertex[] vertices;

    //? if >=26.3 {
    /*@WrapOperation(method = "updateQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/model/light/LightPipeline;calculate(Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/model/light/data/QuadLightData;Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;Z)V"), remap = false)
    private void lucidity$skipCopyLighting(LightPipeline lighter, ModelQuadView quad, BlockPos pos, QuadLightData out, Direction cullFace, Direction lightFace, Direction shadeFace, boolean shade, Operation<Void> original) {
        if (!WorldEaterTransformState.isRenderingTransformed()) {
            original.call(lighter, quad, pos, out, cullFace, lightFace, shadeFace, shade);
        }
    }
    *///?} else {
    @WrapOperation(method = "updateQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/model/light/LightPipeline;calculate(Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;Lnet/minecraft/core/BlockPos;Lnet/caffeinemc/mods/sodium/client/model/light/data/QuadLightData;Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;ZZ)V"), remap = false)
    private void lucidity$skipCopyLighting(LightPipeline lighter, ModelQuadView quad, BlockPos pos, QuadLightData out, Direction cullFace, Direction lightFace, boolean shade, boolean enhanced, Operation<Void> original) {
        if (!WorldEaterTransformState.isRenderingTransformed()) {
            original.call(lighter, quad, pos, out, cullFace, lightFace, shade, enhanced);
        }
    }
    //?}

    @Inject(method = "updateQuad", at = @At("RETURN"), remap = false)
    private void lucidity$fullBrightCopy(ModelQuadViewMutable quad, LevelSlice level, BlockPos pos, LightPipeline lighter, Direction dir, ModelQuadFacing facing, float brightness, ColorProvider<FluidState> colorProvider, FluidState fluidState, CallbackInfo ci) {
        if (WorldEaterTransformState.isRenderingTransformed()) {
            for (int i = 0; i < 4; i++) {
                this.brightness[i] = 1.0f;
                this.quadLightData.lm[i] = LightCoordsUtil.FULL_BRIGHT;
            }
        }
    }

    @ModifyVariable(method = "writeQuad", at = @At("HEAD"), argsOnly = true, remap = false)
    private ModelQuadFacing lucidity$unassignedCopy(ModelQuadFacing facing) {
        return WorldEaterTransformState.isRenderingTransformed() ? ModelQuadFacing.UNASSIGNED : facing;
    }

    @Inject(method = "writeQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;getSprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"), remap = false)
    private void lucidity$bakeCopyQuad(CallbackInfo ci) {
        Matrix4f transform = WorldEaterTransformState.transform();
        if (transform == null) {
            return;
        }

        Vector3f position = new Vector3f();
        for (ChunkVertexEncoder.Vertex vertex : this.vertices) {
            transform.transformPosition(position.set(vertex.x, vertex.y, vertex.z));
            vertex.x = position.x;
            vertex.y = position.y;
            vertex.z = position.z;
        }
    }

    @WrapOperation(method = "writeQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/translucent_sorting/TranslucentGeometryCollector;appendQuad([Lnet/caffeinemc/mods/sodium/client/render/chunk/vertex/format/ChunkVertexEncoder$Vertex;Lnet/caffeinemc/mods/sodium/client/model/quad/properties/ModelQuadFacing;I)Z"), remap = false)
    private boolean lucidity$sortCopyByRealNormal(TranslucentGeometryCollector collector, ChunkVertexEncoder.Vertex[] vertices, ModelQuadFacing facing, int normal, Operation<Boolean> original) {
        if (WorldEaterTransformState.isRenderingTransformed()) {
            Vector3f diagonalA = new Vector3f(vertices[2].x - vertices[0].x, vertices[2].y - vertices[0].y, vertices[2].z - vertices[0].z);
            Vector3f diagonalB = new Vector3f(vertices[3].x - vertices[1].x, vertices[3].y - vertices[1].y, vertices[3].z - vertices[1].z);
            normal = NormI8.pack(diagonalA.cross(diagonalB).normalize());
        }
        return original.call(collector, vertices, facing, normal);
    }

    @WrapMethod(method = "isSideExposedOffset")
    private boolean redirectShouldRenderFace(
            BlockAndTintGetter world, BlockState state, BlockPos pos, Direction dir, float height, Operation<Boolean> original
    ) {
        return WorldEaterTransformState.isRenderingTransformed() || original.call(world, state, pos, dir, height);
    }

    @WrapMethod(method = "isFluidSideExposed(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;F)Z")
    private boolean redirectFluidSideExposed(
            BlockAndTintGetter world, BlockState state, BlockPos pos, Direction dir, float height, Operation<Boolean> original
    ) {
        return WorldEaterTransformState.isRenderingTransformed() || original.call(world, state, pos, dir, height);
    }

    @WrapMethod(method = "isFullBlockFluidVisible")
    private boolean redirectIsFaceVisible(
            BlockAndTintGetter world, BlockPos pos, Direction dir, BlockState blockState, FluidState fluid, Operation<Boolean> original
    ) {
        return WorldEaterTransformState.isRenderingTransformed() || original.call(world, pos, dir, blockState, fluid);
    }

    @WrapMethod(method = "isFullBlockFluidSelfVisible")
    private boolean redirectFullBlockSelfVisible(
            BlockState blockState, Direction dir, Operation<Boolean> original
    ) {
        return WorldEaterTransformState.isRenderingTransformed() || original.call(blockState, dir);
    }

    @WrapMethod(method = "isFullBlockFluidSideVisible")
    private boolean redirectFullBlockSideVisible(
            BlockGetter world, BlockPos pos, Direction dir, FluidState fluid, Operation<Boolean> original
    ) {
        return WorldEaterTransformState.isRenderingTransformed() || original.call(world, pos, dir, fluid);
    }
}
