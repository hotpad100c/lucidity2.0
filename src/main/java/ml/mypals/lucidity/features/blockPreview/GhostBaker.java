package ml.mypals.lucidity.features.blockPreview;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import ml.mypals.lucidity.selectiverendering.render.hiding.MovingBlockRenderContext;
import ml.mypals.lucidity.selectiverendering.render.hiding.RetainedTerrain;
import ml.mypals.lucidity.selectiverendering.render.hiding.TerrainTranslucency;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.AltModelBlockRenderer;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.FabricTextureAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.SpriteFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.data.AtlasIds;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class GhostBaker {
	private static final int FULL_BRIGHT = 15 << 4 | 15 << 20;

	private GhostBaker() {
	}

	private record CellKey(UUID id, long section) {
	}

	private static final class Cells {
		final Map<Long, List<TerrainTranslucency.Quad>> quads = new HashMap<>();
		final Map<Long, Set<TextureAtlasSprite>> sprites = new HashMap<>();
		final UUID id;
		final BlockPos origin;
		final int tint;

		Cells(UUID id, BlockPos origin, int tint) {
			this.id = id;
			this.origin = origin;
			this.tint = tint;
		}

		void add(float[] relative, float[] uvs, int[] colors, float nx, float ny, float nz, @Nullable TextureAtlasSprite sprite) {
			double cx = 0, cy = 0, cz = 0;
			for (int i = 0; i < 4; i++) {
				cx += (origin.getX() + relative[i * 3]) * 0.25;
				cy += (origin.getY() + relative[i * 3 + 1]) * 0.25;
				cz += (origin.getZ() + relative[i * 3 + 2]) * 0.25;
			}

			int sectionX = SectionPos.blockToSectionCoord((int) Math.floor(cx));
			int sectionY = SectionPos.blockToSectionCoord((int) Math.floor(cy));
			int sectionZ = SectionPos.blockToSectionCoord((int) Math.floor(cz));
			float[] local = new float[12];
			for (int i = 0; i < 4; i++) {
				local[i * 3] = relative[i * 3] + origin.getX() - sectionX * 16;
				local[i * 3 + 1] = relative[i * 3 + 1] + origin.getY() - sectionY * 16;
				local[i * 3 + 2] = relative[i * 3 + 2] + origin.getZ() - sectionZ * 16;
				colors[i] = tinted(colors[i]);
			}

			long cell = SectionPos.asLong(sectionX, sectionY, sectionZ);
			quads.computeIfAbsent(cell, ignored -> new ArrayList<>()).add(new TerrainTranslucency.Quad(local, uvs, colors,
				new int[]{FULL_BRIGHT, FULL_BRIGHT, FULL_BRIGHT, FULL_BRIGHT}, nx, ny, nz, 255, false, true, id, false));
			if (sprite != null) {
				sprites.computeIfAbsent(cell, ignored -> new HashSet<>()).add(sprite);
			}
		}

		private int tinted(int color) {
			int r = (color >> 16 & 0xFF) * (tint >> 16 & 0xFF) / 255;
			int g = (color >> 8 & 0xFF) * (tint >> 8 & 0xFF) / 255;
			int b = (color & 0xFF) * (tint & 0xFF) / 255;
			return 0xFF000000 | r << 16 | g << 8 | b;
		}

		List<RetainedTerrain.External> externals() {
			List<RetainedTerrain.External> result = new ArrayList<>();
			for (Map.Entry<Long, List<TerrainTranslucency.Quad>> entry : quads.entrySet()) {
				SectionPos section = SectionPos.of(entry.getKey());
				result.add(new RetainedTerrain.External(new CellKey(id, entry.getKey()), List.copyOf(entry.getValue()),
					sprites.getOrDefault(entry.getKey(), Set.of()), section.minBlockX(), section.minBlockY(), section.minBlockZ(), 16));
			}

			return result;
		}
	}

	static List<RetainedTerrain.External> bake(Level level, Map<BlockPos, BlockState> states, boolean fluidsOnly, int tint, UUID id) {
		if (states.isEmpty()) {
			return List.of();
		}

		Minecraft minecraft = Minecraft.getInstance();
		Long2ObjectMap<BlockState> overlay = new Long2ObjectOpenHashMap<>();
		states.forEach((pos, state) -> overlay.put(pos.asLong(), state));
		var getter = PreviewLevel.of(level, overlay);
		BlockPos origin = states.keySet().iterator().next();
		Cells cells = new Cells(id, origin, tint);

		AltModelBlockRenderer blocks = Renderer.get().altModelBlockRenderer(true, true, minecraft.getBlockColors());
		FluidRenderer fluids = new FluidRenderer(minecraft.getModelManager().getFluidStateModelSet());
		SpriteFinder finder = ((FabricTextureAtlas) minecraft.getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)).spriteFinder();

		QuadEmitter emitter = Renderer.get().quadEmitter(quad -> {
			float[] positions = new float[12];
			float[] uvs = new float[8];
			int[] colors = new int[4];

			for (int i = 0; i < 4; i++) {
				positions[i * 3] = quad.x(i);
				positions[i * 3 + 1] = quad.y(i);
				positions[i * 3 + 2] = quad.z(i);
				uvs[i * 2] = quad.u(i);
				uvs[i * 2 + 1] = quad.v(i);
				colors[i] = quad.color(i) | 0xFF000000;
			}

			Direction face = quad.lightFace();
			cells.add(positions, uvs, colors, face.getStepX(), face.getStepY(), face.getStepZ(), finder.find(quad));
		});

		FluidCapture fluidCapture = new FluidCapture(cells, finder);

		MovingBlockRenderContext.set(255);
		try {
			for (Map.Entry<BlockPos, BlockState> entry : states.entrySet()) {
				BlockPos pos = entry.getKey();
				BlockState state = entry.getValue();

				if (!fluidsOnly && state.getRenderShape() == RenderShape.MODEL) {
					blocks.tesselateBlock(emitter, pos.getX() - origin.getX(), pos.getY() - origin.getY(), pos.getZ() - origin.getZ(), getter, pos, state,
						minecraft.getModelManager().getBlockStateModelSet().get(state), state.getSeed(pos));
				}

				FluidState fluid = state.getFluidState();
				if (!fluid.isEmpty()) {
					fluidCapture.shiftX = (pos.getX() & ~15) - origin.getX();
					fluidCapture.shiftY = (pos.getY() & ~15) - origin.getY();
					fluidCapture.shiftZ = (pos.getZ() & ~15) - origin.getZ();
					fluids.tesselate(getter, pos, layer -> fluidCapture, state, fluid);
				}
			}
		}
		finally {
			MovingBlockRenderContext.clear();
		}

		return cells.externals();
	}

	private static final class FluidCapture implements VertexConsumer {
		private final Cells cells;
		private final SpriteFinder finder;
		private final float[] positions = new float[12];
		private final float[] uvs = new float[8];
		private final int[] colors = new int[4];
		private int count = -1;
		int shiftX, shiftY, shiftZ;

		FluidCapture(Cells cells, SpriteFinder finder) {
			this.cells = cells;
			this.finder = finder;
		}

		@Override
		public VertexConsumer addVertex(float x, float y, float z) {
			count++;
			positions[count * 3] = x + shiftX;
			positions[count * 3 + 1] = y + shiftY;
			positions[count * 3 + 2] = z + shiftZ;
			colors[count] = 0xFFFFFFFF;
			return this;
		}

		private void flush() {
			if (count < 3) {
				return;
			}

			count = -1;
			float ux = positions[3] - positions[0];
			float uy = positions[4] - positions[1];
			float uz = positions[5] - positions[2];
			float vx = positions[6] - positions[0];
			float vy = positions[7] - positions[1];
			float vz = positions[8] - positions[2];
			float nx = uy * vz - uz * vy;
			float ny = uz * vx - ux * vz;
			float nz = ux * vy - uy * vx;
			float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
			if (length > 0.0F) {
				nx /= length;
				ny /= length;
				nz /= length;
			}

			TextureAtlasSprite sprite = finder.find((uvs[0] + uvs[2] + uvs[4] + uvs[6]) * 0.25F, (uvs[1] + uvs[3] + uvs[5] + uvs[7]) * 0.25F);
			cells.add(positions.clone(), uvs.clone(), colors.clone(), nx, ny, nz, sprite);
		}

		@Override
		public VertexConsumer setColor(int r, int g, int b, int a) {
			colors[count] = 0xFF000000 | r << 16 | g << 8 | b;
			return this;
		}

		@Override
		public VertexConsumer setColor(int color) {
			colors[count] = color | 0xFF000000;
			return this;
		}

		@Override
		public VertexConsumer setUv(float u, float v) {
			uvs[count * 2] = u;
			uvs[count * 2 + 1] = v;
			if (count == 3) {
				flush();
			}

			return this;
		}

		@Override
		public VertexConsumer setUv1(int u, int v) {
			return this;
		}

		@Override
		public VertexConsumer setUv2(int u, int v) {
			return this;
		}

		@Override
		public VertexConsumer setNormal(float x, float y, float z) {
			return this;
		}

		@Override
		public VertexConsumer setLineWidth(float width) {
			return this;
		}

		//? if >=26.3 {
		/*@Override
		public VertexConsumer setUv3(float u, float v) {
			return this;
		}
		*///?}
	}
}
