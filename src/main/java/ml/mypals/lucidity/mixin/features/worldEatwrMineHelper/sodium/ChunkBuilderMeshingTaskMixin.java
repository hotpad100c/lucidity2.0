package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.sodium;

import com.llamalad7.mixinextras.sugar.Local;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildContext;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderCache;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.RenderShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChunkBuilderMeshingTask.class, remap = false)
public class ChunkBuilderMeshingTaskMixin {
    @Shadow @Final private ChunkRenderContext renderContext;

    @Inject(
            method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;",
            at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;release()V"),
            remap = false
    )
    private void lucidity$bakeProjections(ChunkBuildContext context, CancellationToken token, CallbackInfoReturnable<ChunkBuildOutput> cir,
                                          @Local LevelSlice slice, @Local BlockRenderCache cache, @Local BlockRenderer blockRenderer,
                                          @Local ChunkBuildBuffers buffers, @Local TranslucentGeometryCollector collector) {
        SectionPos section = this.renderContext.getOrigin();
        BlockPos.MutableBlockPos offset = new BlockPos.MutableBlockPos();
        WorldEaterHelperManager.forEachProjection(section, slice, (pos, state) -> {
            offset.set(pos.getX() & 15, pos.getY() - section.minBlockY(), pos.getZ() & 15);
            try {
                if (state.getRenderShape() == RenderShape.MODEL) {
                    WorldEaterTransformState.begin(WorldEaterHelperManager.transform(0, 0, 0));
                    blockRenderer.renderModel(cache.getBlockModels().get(state), state, pos, offset);
                }
                if (!state.getFluidState().isEmpty()) {
                    WorldEaterTransformState.begin(WorldEaterHelperManager.transform(offset.getX(), offset.getY(), offset.getZ()));
                    cache.getFluidRenderer().render(slice, state, state.getFluidState(), pos, offset, collector, buffers);
                }
            } finally {
                WorldEaterTransformState.end();
            }
        });
    }
}
