package ml.mypals.lucidity.sideview;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import ml.mypals.lucidity.features.multiServerChat.SideTerrain;
import ml.mypals.lucidity.features.multiServerChat.SideWorld;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

final class SideViewRenderer extends PictureInPictureRenderer<SideViewState> {
    static final float FOV = 70;
    static final float NEAR = 0.05F;
    static final float FAR = 256;
    static final float EYE_HEIGHT = 1.62F;
    private static final Vector4f SKY = new Vector4f(0.47F, 0.65F, 1.0F, 1.0F);
    private static final Vector4f WHITE = new Vector4f(1, 1, 1, 1);

    private final Projection projection = new Projection();
    private final ProjectionMatrixBuffer projectionBuffer = new ProjectionMatrixBuffer("Lucidity side view");
    private @Nullable GpuTexture color;
    private @Nullable GpuTextureView colorView;
    private @Nullable GpuTexture depth;
    private @Nullable GpuTextureView depthView;
    private @Nullable SideMesher mesher;
    private final SideScene scene = new SideScene();
    private final SubmitNodeStorage storage = new SubmitNodeStorage();

    static Matrix4f view(float yaw, float pitch) {
        Quaternionf rotation = new Quaternionf().rotationYXZ((float) Math.PI - yaw * (float) (Math.PI / 180.0), -pitch * (float) (Math.PI / 180.0), 0);
        return new Matrix4f().rotation(rotation.conjugate());
    }

    static Vec3 eye(SideWorld world) {
        return world.self().add(0, EYE_HEIGHT, 0);
    }

    @Override
    public void prepare(SideViewState state, GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, int guiScale) {
        int width = Math.max(1, (state.x1() - state.x0()) * guiScale);
        int height = Math.max(1, (state.y1() - state.y0()) * guiScale);
        this.prepareTextures(width, height);
        GpuDevice device = RenderSystem.getDevice();
        device.createCommandEncoder().clearColorAndDepthTextures(this.color, SKY, this.depth, 0.0);

        SideWorld world = state.server().world();
        if (world != null) {
            this.draw(world, state.yaw(), state.pitch(), width, height, featureRenderDispatcher);
        }

        guiRenderState.addBlitToCurrentLayer(new BlitRenderState(
                RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                TextureSetup.singleTexture(this.colorView, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
                state.pose(), state.x0(), state.y0(), state.x1(), state.y1(),
                0.0F, 1.0F, 1.0F, 0.0F, -1, state.scissorArea(), null));
    }

    private void prepareTextures(int width, int height) {
        if (this.color != null && this.color.getWidth(0) == width && this.color.getHeight(0) == height) {
            return;
        }
        this.closeTextures();
        GpuDevice device = RenderSystem.getDevice();
        this.color = device.createTexture(() -> "Lucidity side view", GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST,
                GpuFormat.RGBA8_UNORM, width, height, 1, 1);
        this.colorView = device.createTextureView(this.color);
        this.depth = device.createTexture(() -> "Lucidity side view depth", GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_COPY_DST,
                GpuFormat.D32_FLOAT, width, height, 1, 1);
        this.depthView = device.createTextureView(this.depth);
    }

    private record Placed(GpuBuffer buffer, int quads, GpuBufferSlice transform, double distance) {
    }

    private void draw(SideWorld world, float yaw, float pitch, int width, int height, FeatureRenderDispatcher featureRenderDispatcher) {
        SideTerrain terrain = world.terrain();
        PreparedRenderType cutoutType = RenderTypes.cutoutMovingBlock().prepare();
        PreparedRenderType translucentType = RenderTypes.translucentMovingBlock().prepare();
        if (this.mesher == null || this.mesher.terrain() != terrain) {
            if (this.mesher != null) {
                this.mesher.close();
            }
            this.mesher = new SideMesher(terrain, RenderTypes.cutoutMovingBlock().format());
        }

        Vec3 eye = eye(world);
        List<SideMesher.Mesh> meshes = this.mesher.update(eye);

        this.projection.setupPerspective(NEAR, FAR, FOV, width, height);
        RenderSystem.setProjectionMatrix(this.projectionBuffer.getBuffer(this.projection), ProjectionType.PERSPECTIVE);
        Matrix4f view = view(yaw, pitch);

        List<Placed> opaque = new ArrayList<>();
        List<Placed> translucent = new ArrayList<>();
        int largest = 0;
        for (SideMesher.Mesh mesh : meshes) {
            if (mesh.cutout == null && mesh.translucent == null) {
                continue;
            }
            Matrix4f modelView = new Matrix4f(view).translate(
                    (float) (mesh.x * 16 - eye.x), (float) (mesh.y * 16 - eye.y), (float) (mesh.z * 16 - eye.z));
            GpuBufferSlice transform = RenderSystem.getDynamicUniforms().writeTransform(modelView, WHITE, new Vector3f(), new Matrix4f());
            double distance = mesh.distanceSquared(eye);
            if (mesh.cutout != null) {
                opaque.add(new Placed(mesh.cutout, mesh.cutoutQuads, transform, distance));
                largest = Math.max(largest, mesh.cutoutQuads);
            }
            if (mesh.translucent != null) {
                translucent.add(new Placed(mesh.translucent, mesh.translucentQuads, transform, distance));
                largest = Math.max(largest, mesh.translucentQuads);
            }
        }
        translucent.sort(Comparator.comparingDouble(Placed::distance).reversed());

        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        if (largest > 0) {
            indices.getBuffer(largest * 6);
        }

        CameraRenderState camera = SideScene.camera(eye, yaw, pitch);
        this.scene.submit(world, eye, camera, this.storage, (System.currentTimeMillis() % 3_600_000L) / 50.0F);
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.mul(view);
        try (FeatureRenderDispatcher.PreparedFrame frame = featureRenderDispatcher.prepareFrame(this.storage);
             RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Lucidity side view",
                     this.colorView, Optional.empty(), this.depthView, OptionalDouble.empty())) {
            for (Placed placed : opaque) {
                this.drawPlaced(cutoutType, placed, indices, pass);
            }
            RenderSystem.bindDefaultUniforms(pass);
            FeatureRenderDispatcher.renderAllFeatures(pass, frame);
            for (Placed placed : translucent) {
                this.drawPlaced(translucentType, placed, indices, pass);
            }
        } finally {
            modelView.popMatrix();
        }
    }

    private void drawPlaced(PreparedRenderType base, Placed placed, RenderSystem.AutoStorageIndexBuffer indices, RenderPass pass) {
        PreparedRenderType type = new PreparedRenderType(base.name(), base.pipeline(), base.oitPipelineSet(), placed.transform(),
                new ScissorState(), base.textures());
        type.drawFromBuffer(new StagedVertexBuffer.ExecuteInfo(placed.buffer(), null, indices.type(), 0, 0, placed.quads() * 6,
                PrimitiveTopology.QUADS), pass);
    }

    private void closeTextures() {
        if (this.colorView != null) {
            this.colorView.close();
            this.colorView = null;
        }
        if (this.color != null) {
            this.color.close();
            this.color = null;
        }
        if (this.depthView != null) {
            this.depthView.close();
            this.depthView = null;
        }
        if (this.depth != null) {
            this.depth.close();
            this.depth = null;
        }
    }

    @Override
    public void close() {
        this.closeTextures();
        if (this.mesher != null) {
            this.mesher.close();
            this.mesher = null;
        }
        this.projectionBuffer.close();
        super.close();
    }

    @Override
    public Class<SideViewState> getRenderStateClass() {
        return SideViewState.class;
    }

    @Override
    protected void renderToTexture(SideViewState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
    }

    @Override
    protected String getTextureLabel() {
        return "lucidity side view";
    }
}
