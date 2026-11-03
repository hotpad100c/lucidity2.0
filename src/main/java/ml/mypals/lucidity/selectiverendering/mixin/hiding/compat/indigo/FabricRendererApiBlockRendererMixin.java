package ml.mypals.lucidity.selectiverendering.mixin.hiding.compat.indigo;

import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import ml.mypals.lucidity.selectiverendering.SelectiveRenderingManager;
import ml.mypals.lucidity.selectiverendering.render.hiding.AlphaGetter;
import ml.mypals.lucidity.selectiverendering.render.hiding.MovingBlockRenderContext;
import ml.mypals.lucidity.selectiverendering.render.hiding.TerrainTranslucency;
import ml.mypals.lucidity.selectiverendering.util.BlockPosScratch;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.FabricTextureAtlas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.data.AtlasIds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl", remap = false)
public abstract class FabricRendererApiBlockRendererMixin {
	@Unique
	private static final float CAPTURE_INSET = 0.005F;

	@Unique
	private int selectiveRendering$alpha = -1;

	@Unique
	private int selectiveRendering$forcedFaces;

	@Unique
	private BlockAndTintGetter selectiveRendering$level;

	@Unique
	private BlockPos selectiveRendering$pos;

	@Unique
	private BlockState selectiveRendering$blockState;

	@Shadow
	private int getTintColor(BlockAndTintGetter level, BlockState state, BlockPos pos, int tintIndex) {
		throw new AssertionError();
	}

	@Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true, remap = false)
	private void selectiveRendering$beforeTesselateBlock(
		QuadEmitter output,
		float x,
		float y,
		float z,
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState blockState,
		BlockStateModel model,
		long seed,
		CallbackInfo ci
	) {
		int alpha = MovingBlockRenderContext.alpha() != -1 ? -1 : AlphaGetter.getAlpha(blockState, pos);

		if (alpha == 0 && !(TerrainTranslucency.capturing() && SelectiveRenderingManager.isBuildHiddenMesh()) && !TerrainTranslucency.projecting(pos)) {
			this.selectiveRendering$reset();
			ci.cancel();
			return;
		}

		selectiveRendering$level = level;
		selectiveRendering$pos = pos.immutable();
		selectiveRendering$blockState = blockState;
		selectiveRendering$alpha = alpha;
		selectiveRendering$forcedFaces = 0;
	}

	@Inject(method = "tesselateBlock", at = @At("TAIL"), remap = false)
	private void selectiveRendering$afterTesselateBlock(CallbackInfo ci) {
		this.selectiveRendering$reset();
	}

	@Unique
	private void selectiveRendering$reset() {
		selectiveRendering$alpha = -1;
		selectiveRendering$forcedFaces = 0;
		selectiveRendering$level = null;
		selectiveRendering$pos = null;
		selectiveRendering$blockState = null;
	}

	@Inject(method = "transform", at = @At("RETURN"), cancellable = true, remap = false)
	private void selectiveRendering$onTransform(MutableQuadView quad, CallbackInfoReturnable<Boolean> cir) {
		BlockPos pos = selectiveRendering$pos;
		if (!cir.getReturnValue() || pos == null || MovingBlockRenderContext.alpha() != -1 || WorldEaterTransformState.isRenderingTransformed()) {
			return;
		}

		if (TerrainTranslucency.projecting(pos)) {
			Direction face = quad.cullFace();
			boolean forced = face != null && (selectiveRendering$forcedFaces & (1 << face.ordinal())) != 0;
			int tint = quad.tintIndex() == -1 ? -1 : this.getTintColor(selectiveRendering$level, selectiveRendering$blockState, pos, quad.tintIndex());

			TerrainTranslucency.addProjected(pos, selectiveRendering$toQuad(quad, 255, false, tint));
			TerrainTranslucency.addSprite(selectiveRendering$sprite(quad));

			if (forced) {
				cir.setReturnValue(false);
				return;
			}
		}

		int alpha = selectiveRendering$alpha;
		if (alpha == 0 && !(TerrainTranslucency.capturing() && SelectiveRenderingManager.isBuildHiddenMesh())) {
			cir.setReturnValue(false);
			return;
		}

		if (alpha < 0 || alpha >= 255) {
			return;
		}

		if (TerrainTranslucency.capturing()) {
			TerrainTranslucency.addSprite(selectiveRendering$sprite(quad));
			TerrainTranslucency.addCaptured(pos, selectiveRendering$toQuad(quad, alpha, true, -1));
			cir.setReturnValue(false);
			return;
		}

		if (quad.chunkLayer() != ChunkSectionLayer.TRANSLUCENT) {
			quad.chunkLayer(ChunkSectionLayer.TRANSLUCENT);
		}

		quad.multiplyColor(ARGB.color(alpha, 255, 255, 255));
	}

	@Inject(method = "shouldCullFace", at = @At("HEAD"), cancellable = true, remap = false)
	private void selectiveRendering$onShouldCullFace(Direction direction, CallbackInfoReturnable<Boolean> cir) {
		if (direction == null || SelectiveRenderingManager.getMode() == SelectiveRenderingManager.Mode.OFF || MovingBlockRenderContext.alpha() != -1) {
			return;
		}

		BlockAndTintGetter level = selectiveRendering$level;
		BlockPos pos = selectiveRendering$pos;
		BlockState blockState = selectiveRendering$blockState;
		if (level == null || pos == null || blockState == null) {
			return;
		}

		boolean hidden = selectiveRendering$alpha >= 0;

		BlockPos neighbourPos = BlockPosScratch.offset(pos, direction);
		boolean neighbourHidden = AlphaGetter.isHidden(level.getBlockState(neighbourPos), neighbourPos);

		if (hidden != neighbourHidden) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "shouldCullFace", at = @At("RETURN"), cancellable = true, remap = false)
	private void selectiveRendering$keepProjectedFace(Direction direction, CallbackInfoReturnable<Boolean> cir) {
		BlockPos pos = selectiveRendering$pos;
		if (!cir.getReturnValue() || direction == null || pos == null || MovingBlockRenderContext.alpha() != -1
			|| !TerrainTranslucency.projectionBoundary(pos, BlockPosScratch.offset(pos, direction))) {
			return;
		}

		selectiveRendering$forcedFaces |= 1 << direction.ordinal();
		cir.setReturnValue(false);
	}

	@Unique
	private static TerrainTranslucency.Quad selectiveRendering$toQuad(QuadView quad, int alpha, boolean capture, int tint) {
		boolean translucent = capture || quad.chunkLayer() == ChunkSectionLayer.TRANSLUCENT;
		float inset = capture ? CAPTURE_INSET : 0.0F;
		float[] positions = new float[12];
		float[] uvs = new float[8];
		int[] colors = new int[4];
		int[] lights = new int[4];

		Direction direction = quad.lightFace();
		float nx = direction.getStepX();
		float ny = direction.getStepY();
		float nz = direction.getStepZ();

		for (int i = 0; i < 4; i++) {
			positions[i * 3] = quad.x(i) - nx * inset;
			positions[i * 3 + 1] = quad.y(i) - ny * inset;
			positions[i * 3 + 2] = quad.z(i) - nz * inset;
			uvs[i * 2] = quad.u(i);
			uvs[i * 2 + 1] = quad.v(i);
			colors[i] = (capture ? quad.color(i) : tint == -1 ? 0xFFFFFF : tint) | 0xFF000000;
			lights[i] = quad.lightmap(i);
		}

		return new TerrainTranslucency.Quad(positions, uvs, colors, lights, nx, ny, nz, alpha, capture, translucent, null, !capture);
	}

	@Unique
	private static net.minecraft.client.renderer.texture.TextureAtlasSprite selectiveRendering$sprite(QuadView quad) {
		return ((FabricTextureAtlas) Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)).spriteFinder().find(quad);
	}
}
