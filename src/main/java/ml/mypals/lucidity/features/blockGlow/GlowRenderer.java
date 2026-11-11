package ml.mypals.lucidity.features.blockGlow;

import com.mojang.blaze3d.systems.RenderSystem;
//? if >=26.3 {
/*import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
*///?} else if >=26.2 {
/*import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import java.util.Optional;
import java.util.OptionalDouble;
*///?} else {
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.OptionalDouble;
import java.util.OptionalInt;
//?}
import ml.mypals.lucidity.selectiverendering.region.Region;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.UUID;

public final class GlowRenderer {
	private static final int VERTEX_USAGE = GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST;

	private GlowRenderer() {
	}

	public static final class Mesh implements AutoCloseable {
		private final long originX;
		private final long originY;
		private final long originZ;
		private GpuBuffer vertices;
		private int quads;

		Mesh(long originX, long originY, long originZ, ByteBuffer data, int quads) {
			this.originX = originX;
			this.originY = originY;
			this.originZ = originZ;
			this.vertices = RenderSystem.getDevice().createBuffer(() -> "Lucidity block glow", VERTEX_USAGE, data);
			this.quads = quads;
		}

		int indexCount() {
			return quads * 6;
		}

		@Override
		public void close() {
			if (vertices != null) {
				vertices.close();
				vertices = null;
			}

			quads = 0;
		}
	}

	public static boolean hasAnything() {
		return GlowMeshes.hasMeshes();
	}

	private static int largestIndexCount() {
		int largest = 0;

		for (Map<Long, Mesh> sections : GlowMeshes.meshes().values()) {
			for (Mesh mesh : sections.values()) {
				largest = Math.max(largest, mesh.indexCount());
			}
		}

		return largest;
	}

	private static GpuBufferSlice transform(Mesh mesh, Vec3 camera, int rgba) {
		Matrix4f modelView = new Matrix4f(
			//? if >=26.2 {
			/*RenderSystem.getModelViewMatrixCopy()
			*///?} else {
			RenderSystem.getModelViewMatrix()
			//?}
		).translate((float) (mesh.originX - camera.x), (float) (mesh.originY - camera.y), (float) (mesh.originZ - camera.z));

		Vector4f color = new Vector4f(((rgba >> 16) & 0xFF) / 255.0F, ((rgba >> 8) & 0xFF) / 255.0F, (rgba & 0xFF) / 255.0F, 1.0F);
		return RenderSystem.getDynamicUniforms().writeTransform(modelView, color, new Vector3f(), new Matrix4f());
	}

	private static AbstractTexture atlas() {
		return Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
	}

	//? if >=26.3 {
	/*public static void prepare() {
		int largest = largestIndexCount();
		if (largest > 0) {
			RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).getBuffer(largest);
		}
	}

	public static void draw(RenderPass renderPass) {
		if (!hasAnything()) {
			return;
		}

		Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		AbstractTexture atlas = atlas();

		renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.OUTLINE_NO_CULL));
		RenderSystem.bindDefaultUniforms(renderPass);
		renderPass.setIndexBuffer(indices.getBuffer(), indices.type());
		renderPass.setUniform("Sampler0", atlas.getTextureView(), atlas.getSampler());
		drawMeshes(camera, (mesh, transform) -> {
			renderPass.setUniform("DynamicTransforms", transform);
			renderPass.setVertexBuffer(0, mesh.vertices.slice());
			renderPass.drawIndexed(mesh.indexCount(), 1, 0, 0, 0);
		});
	}
	*///?} else {
	public static void render() {
		if (!hasAnything()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		RenderTarget target = minecraft.levelRenderer.entityOutlineTarget();
		if (target == null) {
			return;
		}

		//? if >=26.2 {
		/*Vec3 camera = minecraft.gameRenderer.mainCamera().position();
		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		*///?} else {
		Vec3 camera = minecraft.gameRenderer.getMainCamera().position();
		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
		//?}
		GpuBuffer indexBuffer = indices.getBuffer(largestIndexCount());
		AbstractTexture atlas = atlas();

		try (RenderPass renderPass = RenderSystem.getDevice()
			.createCommandEncoder()
			//? if >=26.2 {
			/*.createRenderPass(() -> "Lucidity block glow", target.getColorTextureView(), Optional.empty(), null, OptionalDouble.empty())) {
			*///?} else {
			.createRenderPass(() -> "Lucidity block glow", target.getColorTextureView(), OptionalInt.empty(), null, OptionalDouble.empty())) {
			//?}
			renderPass.setPipeline(RenderPipelines.OUTLINE_NO_CULL);
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setIndexBuffer(indexBuffer, indices.type());
			renderPass.bindTexture("Sampler0", atlas.getTextureView(), atlas.getSampler());
			drawMeshes(camera, (mesh, transform) -> {
				renderPass.setUniform("DynamicTransforms", transform);
				//? if >=26.2 {
				/*renderPass.setVertexBuffer(0, mesh.vertices.slice());
				renderPass.drawIndexed(mesh.indexCount(), 1, 0, 0, 0);
				*///?} else {
				renderPass.setVertexBuffer(0, mesh.vertices);
				renderPass.drawIndexed(0, 0, mesh.indexCount(), 1);
				//?}
			});
		}
	}
	//?}

	private interface MeshDraw {
		void draw(Mesh mesh, GpuBufferSlice transform);
	}

	private static void drawMeshes(Vec3 camera, MeshDraw draw) {
		for (Map.Entry<UUID, Map<Long, Mesh>> entry : GlowMeshes.meshes().entrySet()) {
			Region region = BlockGlow.STORE.find(entry.getKey());
			if (region == null) {
				continue;
			}

			int color = GlowColorOverrides.colorOf(region);

			for (Mesh mesh : entry.getValue().values()) {
				if (mesh.vertices != null && mesh.quads > 0) {
					draw.draw(mesh, transform(mesh, camera, color));
				}
			}
		}
	}
}
