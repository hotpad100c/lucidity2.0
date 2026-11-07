package ml.mypals.lucidity.features.enhancedWorldBorder;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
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
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Optional;
import java.util.OptionalDouble;
*///?} else {
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.OptionalDouble;
import java.util.OptionalInt;
//?}
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class EnhancedWorldBorderRenderer {
	private static final int VERTEX_SIZE = DefaultVertexFormat.POSITION_TEX.getVertexSize();

	private static GpuBuffer buffer;
	private static boolean hasGeometry;
	private static double originX;
	private static double originZ;
	private static double builtRadius = Double.NaN;
	private static double builtMinX;
	private static double builtMaxX;
	private static double builtMinZ;
	private static double builtMaxZ;
	private static int builtBottom;
	private static int builtTop;

	private static final float[] alphas = new float[2];
	private static int tint;

	private EnhancedWorldBorderRenderer() {
	}

	private static boolean update(WorldBorderRenderState state, Vec3 cameraPos, double renderDistance) {
		alphas[0] = 0.0F;
		alphas[1] = 0.0F;
		ClientLevel level = Minecraft.getInstance().level;
		if (!FeatureToggle.ENHANCED_WORLD_BORDER.getBooleanValue() || level == null) {
			return false;
		}

		int bottom = level.getMinY();
		int top = level.getMaxY() + 1;
		alphas[0] = alpha(Math.abs(cameraPos.y - top));
		alphas[1] = alpha(Math.abs(cameraPos.y - bottom));
		if (alphas[0] <= 0.0F && alphas[1] <= 0.0F) {
			return false;
		}

		tint = level.getWorldBorder().getStatus().getColor();
		double ox = Mth.floor(cameraPos.x / 2.0) * 2.0;
		double oz = Mth.floor(cameraPos.z / 2.0) * 2.0;
		if (buffer == null || ox != originX || oz != originZ || renderDistance != builtRadius
			|| state.minX != builtMinX || state.maxX != builtMaxX || state.minZ != builtMinZ || state.maxZ != builtMaxZ
			|| bottom != builtBottom || top != builtTop) {
			rebuild(state, ox, oz, renderDistance, bottom, top);
		}

		return hasGeometry;
	}

	private static float alpha(double distance) {
		double fade = LucidityConfigs.Generic.ENHANCED_WORLD_BORDER_DISTANCE.getIntegerValue();
		if (distance >= fade) {
			return 0.0F;
		}

		double closeness = 1.0 - distance / fade;
		return (float) (closeness * closeness * LucidityConfigs.Generic.ENHANCED_WORLD_BORDER_ALPHA.getFloatValue());
	}

	private static void rebuild(WorldBorderRenderState state, double ox, double oz, double radius, int bottom, int top) {
		originX = ox;
		originZ = oz;
		builtRadius = radius;
		builtMinX = state.minX;
		builtMaxX = state.maxX;
		builtMinZ = state.minZ;
		builtMaxZ = state.maxZ;
		builtBottom = bottom;
		builtTop = top;

		double minX = Math.max(ox - radius, state.minX);
		double maxX = Math.min(ox + radius, state.maxX);
		double minZ = Math.max(oz - radius, state.minZ);
		double maxZ = Math.min(oz + radius, state.maxZ);
		hasGeometry = minX < maxX && minZ < maxZ;
		if (!hasGeometry) {
			return;
		}

		if (buffer == null) {
			buffer = RenderSystem.getDevice().createBuffer(() -> "Lucidity enhanced world border", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, 8L * VERTEX_SIZE);
		}

		float x0 = (float) (minX - ox);
		float x1 = (float) (maxX - ox);
		float z0 = (float) (minZ - oz);
		float z1 = (float) (maxZ - oz);
		try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(8 * VERTEX_SIZE)) {
			//? if >=26.2 {
			/*BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX);
			*///?} else {
			BufferBuilder builder = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
			//?}
			for (int y : new int[]{top, bottom}) {
				builder.addVertex(x0, y, z0).setUv(x0 / 2.0F, z0 / 2.0F);
				builder.addVertex(x1, y, z0).setUv(x1 / 2.0F, z0 / 2.0F);
				builder.addVertex(x1, y, z1).setUv(x1 / 2.0F, z1 / 2.0F);
				builder.addVertex(x0, y, z1).setUv(x0 / 2.0F, z1 / 2.0F);
			}

			try (MeshData mesh = builder.buildOrThrow()) {
				RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), mesh.vertexBuffer());
			}
		}
	}

	private static GpuBufferSlice transform(Vec3 cameraPos, float alpha) {
		float offset = (float) (Util.getMillis() % 3000L) / 3000.0F;
		return RenderSystem.getDynamicUniforms().writeTransform(
			//? if >=26.2 {
			/*RenderSystem.getModelViewMatrixCopy(),
			*///?} else {
			RenderSystem.getModelViewMatrix(),
			//?}
			new Vector4f(ARGB.red(tint) / 255.0F, ARGB.green(tint) / 255.0F, ARGB.blue(tint) / 255.0F, alpha),
			new Vector3f((float) (originX - cameraPos.x), (float) -cameraPos.y, (float) (originZ - cameraPos.z)),
			new Matrix4f().translation(offset, offset, 0.0F)
		);
	}

	private static AbstractTexture texture() {
		return Minecraft.getInstance().getTextureManager().getTexture(WorldBorderRenderer.FORCEFIELD_LOCATION);
	}

	//? if >=26.3 {
	/*public static void prepare(WorldBorderRenderState state, Vec3 cameraPos, double renderDistance) {
		if (update(state, cameraPos, renderDistance)) {
			RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).requestIndexCount(12);
		}
	}

	public static void draw(RenderPass renderPass, RenderPipeline pipeline, Vec3 cameraPos) {
		if (!hasGeometry || buffer == null || alphas[0] <= 0.0F && alphas[1] <= 0.0F) {
			return;
		}

		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		AbstractTexture texture = texture();
		renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
		RenderSystem.bindDefaultUniforms(renderPass);
		renderPass.setIndexBuffer(indices.getBuffer(), indices.type());
		renderPass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
		renderPass.setVertexBuffer(0, buffer.slice());
		for (int plane = 0; plane < 2; plane++) {
			if (alphas[plane] > 0.0F) {
				renderPass.setUniform("DynamicTransforms", transform(cameraPos, alphas[plane]));
				renderPass.drawIndexed(6, 1, 6 * plane, 0, 0);
			}
		}
	}
	*///?} else {
	public static void render(WorldBorderRenderState state, Vec3 cameraPos, double renderDistance) {
		if (!update(state, cameraPos, renderDistance)) {
			return;
		}

		GpuBufferSlice[] transforms = new GpuBufferSlice[2];
		for (int plane = 0; plane < 2; plane++) {
			if (alphas[plane] > 0.0F) {
				transforms[plane] = transform(cameraPos, alphas[plane]);
			}
		}

		Minecraft minecraft = Minecraft.getInstance();
		//? if >=26.2 {
		/*RenderTarget target = minecraft.levelRenderer.weatherTarget() != null ? minecraft.levelRenderer.weatherTarget() : minecraft.gameRenderer.mainRenderTarget();
		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
		*///?} else {
		RenderTarget target = minecraft.levelRenderer.getWeatherTarget() != null ? minecraft.levelRenderer.getWeatherTarget() : minecraft.getMainRenderTarget();
		RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
		//?}
		GpuTextureView color = target.getColorTextureView();
		GpuTextureView depth = target.getDepthTextureView();
		GpuBuffer indexBuffer = indices.getBuffer(12);
		AbstractTexture texture = texture();

		try (RenderPass renderPass = RenderSystem.getDevice()
			.createCommandEncoder()
			//? if >=26.2 {
			/*.createRenderPass(() -> "Lucidity enhanced world border", color, Optional.empty(), depth, OptionalDouble.empty())) {
			*///?} else {
			.createRenderPass(() -> "Lucidity enhanced world border", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
			//?}
			renderPass.setPipeline(RenderPipelines.WORLD_BORDER);
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setIndexBuffer(indexBuffer, indices.type());
			renderPass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
			//? if >=26.2 {
			/*renderPass.setVertexBuffer(0, buffer.slice());
			*///?} else {
			renderPass.setVertexBuffer(0, buffer);
			//?}
			for (int plane = 0; plane < 2; plane++) {
				if (transforms[plane] != null) {
					renderPass.setUniform("DynamicTransforms", transforms[plane]);
					//? if >=26.2 {
					/*renderPass.drawIndexed(6, 1, 6 * plane, 0, 0);
					*///?} else {
					renderPass.drawIndexed(0, 6 * plane, 6, 1);
					//?}
				}
			}
		}
	}
	//?}
}
