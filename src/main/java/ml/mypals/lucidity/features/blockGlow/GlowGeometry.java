package ml.mypals.lucidity.features.blockGlow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

import static net.minecraft.client.model.geom.builders.UVPair.unpackU;
import static net.minecraft.client.model.geom.builders.UVPair.unpackV;

/** 把方块模型和流体的四边形写成 POSITION_TEX_COLOR 顶点（白色），坐标相对区段原点。 */
final class GlowGeometry {
	static final int VERTEX_SIZE = 24;
	private static final int WHITE = 0xFFFFFFFF;

	private ByteBuffer buffer = ByteBuffer.allocateDirect(VERTEX_SIZE * 4 * 256).order(ByteOrder.nativeOrder());
	private int quads;

	private final RandomSource random = RandomSource.create();
	private final List<BlockStateModelPart> parts = new ArrayList<>();

	int quads() {
		return quads;
	}

	ByteBuffer finish() {
		ByteBuffer data = buffer.duplicate().order(ByteOrder.nativeOrder());
		data.flip();
		return data;
	}

	void block(Level level, BlockPos pos, BlockState state, int visibleFaces, int originX, int originY, int originZ) {
		float x = pos.getX() - originX;
		float y = pos.getY() - originY;
		float z = pos.getZ() - originZ;

		FluidState fluid = state.getFluidState();
		if (!fluid.isEmpty()) {
			fluid(level, pos, state, fluid, visibleFaces, x, y, z);
		}

		if (state.getRenderShape() != RenderShape.MODEL) {
			return;
		}

		BlockStateModel model = models().get(state);
		Vec3 offset = state.getOffset(pos);
		x += (float) offset.x;
		y += (float) offset.y;
		z += (float) offset.z;

		parts.clear();
		random.setSeed(state.getSeed(pos));
		model.collectParts(random, parts);

		for (BlockStateModelPart part : parts) {
			for (Direction direction : Direction.values()) {
				if ((visibleFaces & (1 << direction.ordinal())) != 0) {
					for (BakedQuad quad : part.getQuads(direction)) {
						quad(quad, x, y, z);
					}
				}
			}

			for (BakedQuad quad : part.getQuads(null)) {
				quad(quad, x, y, z);
			}
		}
	}

	private static BlockStateModelSet models() {
		return Minecraft.getInstance().getModelManager().getBlockStateModelSet();
	}

	private void quad(BakedQuad quad, float x, float y, float z) {
		ensure();

		for (int vertex = 0; vertex < 4; vertex++) {
			Vector3fc position = quad.position(vertex);
			long uv = quad.packedUV(vertex);
			vertex(x + position.x(), y + position.y(), z + position.z(), unpackU(uv), unpackV(uv));
		}

		quads++;
	}

	/** 流体画成按液面高度截断的方盒，贴图用方块的粒子贴图，只为了让描边着色器有不透明的像素可采样。 */
	private void fluid(Level level, BlockPos pos, BlockState state, FluidState fluid, int visibleFaces, float x, float y, float z) {
		TextureAtlasSprite sprite = models().get(state).particleMaterial().sprite();
		float u0 = sprite.getU0();
		float u1 = sprite.getU1();
		float v0 = sprite.getV0();
		float v1 = sprite.getV1();
		float height = fluid.getHeight(level, pos);
		float top = y + height;
		float x1 = x + 1;
		float z1 = z + 1;

		for (Direction direction : Direction.values()) {
			if ((visibleFaces & (1 << direction.ordinal())) == 0 && direction != Direction.UP) {
				continue;
			}

			FluidState neighbour = level.getFluidState(pos.relative(direction));
			if (neighbour.getType().isSame(fluid.getType()) && (direction != Direction.UP || height >= 1.0F)) {
				continue;
			}

			ensure();

			switch (direction) {
				case DOWN -> {
					vertex(x, y, z1, u0, v1);
					vertex(x, y, z, u0, v0);
					vertex(x1, y, z, u1, v0);
					vertex(x1, y, z1, u1, v1);
				}
				case UP -> {
					vertex(x, top, z, u0, v0);
					vertex(x, top, z1, u0, v1);
					vertex(x1, top, z1, u1, v1);
					vertex(x1, top, z, u1, v0);
				}
				case NORTH -> {
					vertex(x1, top, z, u0, v0);
					vertex(x1, y, z, u0, v1);
					vertex(x, y, z, u1, v1);
					vertex(x, top, z, u1, v0);
				}
				case SOUTH -> {
					vertex(x, top, z1, u0, v0);
					vertex(x, y, z1, u0, v1);
					vertex(x1, y, z1, u1, v1);
					vertex(x1, top, z1, u1, v0);
				}
				case WEST -> {
					vertex(x, top, z, u0, v0);
					vertex(x, y, z, u0, v1);
					vertex(x, y, z1, u1, v1);
					vertex(x, top, z1, u1, v0);
				}
				case EAST -> {
					vertex(x1, top, z1, u0, v0);
					vertex(x1, y, z1, u0, v1);
					vertex(x1, y, z, u1, v1);
					vertex(x1, top, z, u1, v0);
				}
			}

			quads++;
		}
	}

	private void ensure() {
		if (buffer.remaining() < VERTEX_SIZE * 4) {
			ByteBuffer grown = ByteBuffer.allocateDirect(buffer.capacity() * 2).order(ByteOrder.nativeOrder());
			buffer.flip();
			grown.put(buffer);
			buffer = grown;
		}
	}

	private void vertex(float x, float y, float z, float u, float v) {
		buffer.putFloat(x).putFloat(y).putFloat(z).putFloat(u).putFloat(v).putInt(WHITE);
	}
}
