package ml.mypals.lucidity.features.portalPreview;

import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.SectionPos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class PortalPreviewBaker {
	private static final int FULL_BRIGHT = 15 << 4 | 15 << 20;

	private PortalPreviewBaker() {
	}

	private record Placement(boolean rotate, float x, float y, float z) {
		static Placement of(PortalFrame remote, PortalFrame local) {
			boolean rotate = remote.axis() != local.axis();
			double rx = remote.centerX() - remote.min().getX();
			double rz = remote.centerZ() - remote.min().getZ();
			double turnedX = rotate ? rz : rx;
			double turnedZ = rotate ? -rx : rz;

			return new Placement(rotate, Math.round(local.centerX() - turnedX), local.min().getY(), Math.round(local.centerZ() - turnedZ));
		}

		float x(float x, float z) {
			return (rotate ? z : x) + this.x;
		}

		float z(float x, float z) {
			return (rotate ? -x : z) + this.z;
		}
	}

	record Baked(List<Cell> cells, float maxDistance) {
	}

	static final class Cell {
		private final RetainedTerrain.External full;
		private final float[] distances;
		private int shown = -1;
		@Nullable
		private RetainedTerrain.External current;

		Cell(RetainedTerrain.External full, float[] distances) {
			this.full = full;
			this.distances = distances;
		}

		boolean reveal(float radius) {
			int low = 0;
			int high = distances.length;
			while (low < high) {
				int middle = (low + high) >>> 1;
				if (distances[middle] <= radius) {
					low = middle + 1;
				}
				else {
					high = middle;
				}
			}

			if (low == shown) {
				return false;
			}

			shown = low;
			current = low == 0 ? null : low == distances.length ? full
				: new RetainedTerrain.External(full.key(), List.copyOf(full.quads().subList(0, low)), full.sprites(), full.minX(), full.minY(), full.minZ(), full.size());
			return true;
		}

		@Nullable
		RetainedTerrain.External current() {
			return current;
		}
	}

	private record Placed(TerrainTranslucency.Quad quad, float distance) {
	}

	private static final class Cells {
		final Map<Long, List<Placed>> quads = new HashMap<>();
		final Map<Long, Set<TextureAtlasSprite>> sprites = new HashMap<>();
		final Placement placement;
		final UUID id;
		final double centerX, centerY, centerZ;

		Cells(Placement placement, UUID id, PortalFrame local) {
			this.placement = placement;
			this.id = id;
			this.centerX = local.centerX();
			this.centerY = local.centerY();
			this.centerZ = local.centerZ();
		}

		void add(float[] relative, float[] uvs, int[] colors, float nx, float ny, float nz, @Nullable TextureAtlasSprite sprite) {
			float[] world = new float[12];
			float cx = 0, cy = 0, cz = 0;

			for (int i = 0; i < 4; i++) {
				float x = relative[i * 3];
				float y = relative[i * 3 + 1];
				float z = relative[i * 3 + 2];
				world[i * 3] = placement.x(x, z);
				world[i * 3 + 1] = y + placement.y;
				world[i * 3 + 2] = placement.z(x, z);
				cx += world[i * 3] * 0.25F;
				cy += world[i * 3 + 1] * 0.25F;
				cz += world[i * 3 + 2] * 0.25F;
			}

			int sectionX = SectionPos.blockToSectionCoord((int) Math.floor(cx));
			int sectionY = SectionPos.blockToSectionCoord((int) Math.floor(cy));
			int sectionZ = SectionPos.blockToSectionCoord((int) Math.floor(cz));
			for (int i = 0; i < 4; i++) {
				world[i * 3] -= sectionX * 16;
				world[i * 3 + 1] -= sectionY * 16;
				world[i * 3 + 2] -= sectionZ * 16;
			}

			float turnedNx = placement.rotate ? nz : nx;
			float turnedNz = placement.rotate ? -nx : nz;
			int[] lights = {FULL_BRIGHT, FULL_BRIGHT, FULL_BRIGHT, FULL_BRIGHT};
			long cell = SectionPos.asLong(sectionX, sectionY, sectionZ);

			float distance = (float) Math.sqrt((cx - centerX) * (cx - centerX) + (cy - centerY) * (cy - centerY) + (cz - centerZ) * (cz - centerZ));
			quads.computeIfAbsent(cell, ignored -> new ArrayList<>())
				.add(new Placed(new TerrainTranslucency.Quad(world, uvs, colors, lights, turnedNx, ny, turnedNz, 255, false, true, id, false), distance));
			if (sprite != null) {
				sprites.computeIfAbsent(cell, ignored -> new HashSet<>()).add(sprite);
			}
		}

		Baked baked() {
			List<Cell> result = new ArrayList<>();
			float maxDistance = 0.0F;

			for (Map.Entry<Long, List<Placed>> entry : quads.entrySet()) {
				List<Placed> placed = entry.getValue();
				placed.sort(java.util.Comparator.comparingDouble(Placed::distance));

				List<TerrainTranslucency.Quad> sorted = new ArrayList<>(placed.size());
				float[] distances = new float[placed.size()];
				for (int i = 0; i < placed.size(); i++) {
					sorted.add(placed.get(i).quad());
					distances[i] = placed.get(i).distance();
				}

				maxDistance = Math.max(maxDistance, distances[distances.length - 1]);
				SectionPos section = SectionPos.of(entry.getKey());
				result.add(new Cell(new RetainedTerrain.External(new CellKey(id, entry.getKey()), sorted,
					sprites.getOrDefault(entry.getKey(), Set.of()), section.minBlockX(), section.minBlockY(), section.minBlockZ(), 16), distances));
			}

			return new Baked(result, maxDistance);
		}
	}

	private record CellKey(UUID id, long cell) {
	}

	static Baked bake(PortalSnapshot remote, PortalFrame local, UUID id, Level level) {
		Minecraft minecraft = Minecraft.getInstance();
		Cells cells = new Cells(Placement.of(remote.frame, local), id, local);
		Getter getter = new Getter(remote, biome(level, remote.biome));
		BlockPos origin = remote.frame.min();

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
			for (int index = 0; index < remote.positions.length; index++) {
				BlockPos pos = remote.position(index);
				BlockState state = remote.palette.get(remote.states[index]);
				getter.put(pos, state);
			}

			for (int index = 0; index < remote.positions.length; index++) {
				BlockPos pos = remote.position(index);
				BlockState state = remote.palette.get(remote.states[index]);

				if (state.getRenderShape() == RenderShape.MODEL) {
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

		return cells.baked();
	}

	@Nullable
	private static Biome biome(Level level, String id) {
		Identifier identifier = Identifier.tryParse(id);
		if (identifier == null) {
			return null;
		}

		return level.registryAccess().lookupOrThrow(Registries.BIOME)
			.get(ResourceKey.create(Registries.BIOME, identifier))
			.map(holder -> holder.value())
			.orElse(null);
	}

	private static final class Getter implements BlockAndTintGetter {
		private static final BlockState OUTSIDE = Blocks.STONE.defaultBlockState();
		private final Long2ObjectOpenHashMap<BlockState> states = new Long2ObjectOpenHashMap<>();
		private final PortalSnapshot snapshot;
		@Nullable
		private final Biome biome;
		private final CardinalLighting lighting;

		Getter(PortalSnapshot snapshot, @Nullable Biome biome) {
			this.snapshot = snapshot;
			this.biome = biome;
			this.lighting = snapshot.dimension.equals("minecraft:the_nether") ? CardinalLighting.NETHER : CardinalLighting.DEFAULT;
		}

		void put(BlockPos pos, BlockState state) {
			states.put(pos.asLong(), state);
		}

		@Override
		public BlockState getBlockState(BlockPos pos) {
			BlockState state = states.get(pos.asLong());
			if (state != null) {
				return state;
			}

			return snapshot.inside(pos.getX(), pos.getY(), pos.getZ()) ? Blocks.AIR.defaultBlockState() : OUTSIDE;
		}

		@Override
		public FluidState getFluidState(BlockPos pos) {
			return getBlockState(pos).getFluidState();
		}

		@Override
		public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
			return null;
		}

		@Override
		public int getHeight() {
			return 4096;
		}

		@Override
		public int getMinY() {
			return -2048;
		}

		@Override
		public LevelLightEngine getLightEngine() {
			return LevelLightEngine.EMPTY;
		}

		@Override
		public int getBrightness(LightLayer layer, BlockPos pos) {
			return 15;
		}

		@Override
		public CardinalLighting cardinalLighting() {
			return lighting;
		}

		@Override
		public int getBlockTint(BlockPos pos, ColorResolver color) {
			return biome == null ? -1 : color.getColor(biome, pos.getX(), pos.getZ());
		}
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
