package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.vanilla;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexSorting;
import ml.mypals.lucidity.features.worldEaterHelper.TransformedVertexConsumer;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.AltModelBlockRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.RenderShape;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin {
    @Shadow @Final private BlockStateModelSet blockModelSet;
    @Shadow @Final private FluidStateModelSet fluidModelSet;
    @Shadow @Final private BlockColors blockColors;

    @Shadow
    protected abstract BufferBuilder getOrBeginLayer(Map<ChunkSectionLayer, BufferBuilder> startedLayers, SectionBufferBuilderPack buffers, ChunkSectionLayer layer);

    @Inject(method = "compile", at = @At(value = "INVOKE", target = "Ljava/util/Map;entrySet()Ljava/util/Set;"))
    private void lucidity$bakeProjections(SectionPos section, RenderSectionRegion region, VertexSorting vertexSorting, SectionBufferBuilderPack builders,
                                          CallbackInfoReturnable<SectionCompiler.Results> cir, @Local Map<ChunkSectionLayer, BufferBuilder> startedLayers) {
        if (!WorldEaterHelperManager.active()) {
            return;
        }

        AltModelBlockRenderer blockRenderer = Renderer.get().altModelBlockRenderer(false, false, this.blockColors);
        QuadEmitter blockOutput = Renderer.get().quadEmitter(quad -> quad.buffer(OverlayTexture.NO_OVERLAY, this.getOrBeginLayer(startedLayers, builders, quad.chunkLayer())));
        FluidRenderer fluidRenderer = new FluidRenderer(this.fluidModelSet);
        ClientLevel level = Minecraft.getInstance().level;
        WorldEaterHelperManager.forEachProjection(section, (pos, state) -> {
            int x = pos.getX() & 15;
            int y = pos.getY() - section.minBlockY();
            int z = pos.getZ() & 15;
            try {
                if (!state.getFluidState().isEmpty()) {
                    Matrix4f transform = new Matrix4f().translation(0, y - (y & 15), 0).mul(WorldEaterHelperManager.transform(x, y & 15, z));
                    WorldEaterTransformState.begin(transform);
                    fluidRenderer.tesselate(level, pos, layer -> new TransformedVertexConsumer(this.getOrBeginLayer(startedLayers, builders, layer), transform), state, state.getFluidState());
                }
                if (state.getRenderShape() == RenderShape.MODEL) {
                    WorldEaterTransformState.begin(WorldEaterHelperManager.transform(x, y, z));
                    blockRenderer.tesselateBlock(blockOutput, x, y, z, level, pos, state, this.blockModelSet.get(state), state.getSeed(pos));
                }
            } finally {
                WorldEaterTransformState.end();
            }
        });
    }
}
