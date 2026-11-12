package ml.mypals.lucidity.sideview;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.features.multiServerChat.SideTerrain;
import ml.mypals.lucidity.selectiverendering.render.hiding.MovingBlockRenderContext;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.AltModelBlockRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

final class SideMesher implements AutoCloseable {
    private static final int FULL_BRIGHT = 15 << 4 | 15 << 20;
    private static final int MAX_JOBS = 2;
    private static final int VERTEX_USAGE = GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST;

    private record Built(int revision, @Nullable ByteBuffer cutout, int cutoutQuads, @Nullable ByteBuffer translucent, int translucentQuads) {
    }

    static final class Mesh {
        final int x;
        final int y;
        final int z;
        private int wanted;
        private int built = -1;
        private boolean building;
        private boolean seen;
        private volatile @Nullable Built ready;
        @Nullable GpuBuffer cutout;
        @Nullable GpuBuffer translucent;
        int cutoutQuads;
        int translucentQuads;

        private Mesh(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        private void close() {
            if (this.cutout != null) {
                this.cutout.close();
                this.cutout = null;
            }
            if (this.translucent != null) {
                this.translucent.close();
                this.translucent = null;
            }
        }

        double distanceSquared(Vec3 eye) {
            double dx = this.x * 16 + 8 - eye.x;
            double dy = this.y * 16 + 8 - eye.y;
            double dz = this.z * 16 + 8 - eye.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    private final SideTerrain terrain;
    private final SideBlockGetter getter;
    private final VertexFormat format;
    private final Map<Long, Mesh> meshes = new HashMap<>();
    private final AtomicInteger running = new AtomicInteger();

    SideMesher(SideTerrain terrain, VertexFormat format) {
        this.terrain = terrain;
        this.getter = new SideBlockGetter(terrain);
        this.format = format;
    }

    SideTerrain terrain() {
        return this.terrain;
    }

    List<Mesh> update(Vec3 eye) {
        for (Mesh mesh : this.meshes.values()) {
            mesh.seen = false;
        }
        this.terrain.forEachSection((x, y, z, revision) -> {
            Mesh mesh = this.meshes.computeIfAbsent(SectionPos.asLong(x, y, z), key -> new Mesh(x, y, z));
            mesh.seen = true;
            mesh.wanted = revision;
        });

        Iterator<Mesh> iterator = this.meshes.values().iterator();
        while (iterator.hasNext()) {
            Mesh mesh = iterator.next();
            if (!mesh.seen && !mesh.building) {
                mesh.close();
                iterator.remove();
            }
        }

        for (Mesh mesh : this.meshes.values()) {
            Built ready = mesh.ready;
            if (ready != null) {
                mesh.ready = null;
                mesh.building = false;
                mesh.close();
                mesh.cutout = upload(ready.cutout());
                mesh.cutoutQuads = ready.cutoutQuads();
                mesh.translucent = upload(ready.translucent());
                mesh.translucentQuads = ready.translucentQuads();
                mesh.built = ready.revision();
            }
        }

        List<Mesh> dirty = new ArrayList<>();
        for (Mesh mesh : this.meshes.values()) {
            if (mesh.seen && !mesh.building && mesh.built != mesh.wanted) {
                dirty.add(mesh);
            }
        }
        dirty.sort(Comparator.comparingDouble(mesh -> mesh.distanceSquared(eye)));
        for (Mesh mesh : dirty) {
            if (this.running.get() >= MAX_JOBS) {
                break;
            }
            this.running.incrementAndGet();
            mesh.building = true;
            int revision = mesh.wanted;
            Util.backgroundExecutor().execute(() -> {
                try {
                    mesh.ready = this.build(mesh.x, mesh.y, mesh.z, revision);
                } catch (RuntimeException e) {
                    Lucidity.LOGGER.warn("Side view couldn't mesh section {}, {}, {}", mesh.x, mesh.y, mesh.z, e);
                    mesh.ready = new Built(revision, null, 0, null, 0);
                } finally {
                    this.running.decrementAndGet();
                }
            });
        }

        return new ArrayList<>(this.meshes.values());
    }

    private static @Nullable GpuBuffer upload(@Nullable ByteBuffer data) {
        return data == null ? null : RenderSystem.getDevice().createBuffer(() -> "Lucidity side view section", VERTEX_USAGE, data);
    }

    private static final class Quads {
        private final List<float[]> positions = new ArrayList<>();
        private final List<float[]> uvs = new ArrayList<>();
        private final List<int[]> colors = new ArrayList<>();
        private final List<float[]> normals = new ArrayList<>();

        void add(float[] position, float[] uv, int[] color, float nx, float ny, float nz) {
            this.positions.add(position);
            this.uvs.add(uv);
            this.colors.add(color);
            this.normals.add(new float[]{nx, ny, nz});
        }

        int size() {
            return this.positions.size();
        }
    }

    private Built build(int sectionX, int sectionY, int sectionZ, int revision) {
        Minecraft minecraft = Minecraft.getInstance();
        Quads cutout = new Quads();
        Quads translucent = new Quads();
        AltModelBlockRenderer blocks = Renderer.get().altModelBlockRenderer(true, true, minecraft.getBlockColors());
        FluidRenderer fluids = new FluidRenderer(minecraft.getModelManager().getFluidStateModelSet());
        QuadEmitter emitter = Renderer.get().quadEmitter(quad -> {
            float[] position = new float[12];
            float[] uv = new float[8];
            int[] color = new int[4];
            for (int i = 0; i < 4; i++) {
                position[i * 3] = quad.x(i);
                position[i * 3 + 1] = quad.y(i);
                position[i * 3 + 2] = quad.z(i);
                uv[i * 2] = quad.u(i);
                uv[i * 2 + 1] = quad.v(i);
                color[i] = quad.color(i);
            }
            Direction face = quad.lightFace();
            (quad.chunkLayer() == ChunkSectionLayer.TRANSLUCENT ? translucent : cutout)
                    .add(position, uv, color, face.getStepX(), face.getStepY(), face.getStepZ());
        });
        FluidCapture cutoutFluid = new FluidCapture(cutout);
        FluidCapture translucentFluid = new FluidCapture(translucent);

        int originX = sectionX * 16;
        int originY = sectionY * 16;
        int originZ = sectionZ * 16;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        MovingBlockRenderContext.set(255);
        try {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        pos.set(originX + x, originY + y, originZ + z);
                        BlockState state = this.terrain.blockState(pos.getX(), pos.getY(), pos.getZ());
                        if (state.isAir()) {
                            continue;
                        }
                        if (state.getRenderShape() == RenderShape.MODEL) {
                            blocks.tesselateBlock(emitter, x, y, z, this.getter, pos, state,
                                    minecraft.getModelManager().getBlockStateModelSet().get(state), state.getSeed(pos));
                        }
                        FluidState fluid = state.getFluidState();
                        if (!fluid.isEmpty()) {
                            fluids.tesselate(this.getter, pos.immutable(),
                                    layer -> layer == ChunkSectionLayer.TRANSLUCENT ? translucentFluid : cutoutFluid, state, fluid);
                        }
                    }
                }
            }
        } finally {
            MovingBlockRenderContext.clear();
        }

        return new Built(revision, this.vertices(cutout), cutout.size(), this.vertices(translucent), translucent.size());
    }

    private @Nullable ByteBuffer vertices(Quads quads) {
        if (quads.size() == 0) {
            return null;
        }
        try (ByteBufferBuilder bytes = new ByteBufferBuilder(quads.size() * 4 * this.format.getVertexSize())) {
            BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, this.format);
            for (int quad = 0; quad < quads.size(); quad++) {
                float[] position = quads.positions.get(quad);
                float[] uv = quads.uvs.get(quad);
                int[] color = quads.colors.get(quad);
                float[] normal = quads.normals.get(quad);
                for (int i = 0; i < 4; i++) {
                    builder.addVertex(position[i * 3], position[i * 3 + 1], position[i * 3 + 2])
                            .setColor(color[i])
                            .setUv(uv[i * 2], uv[i * 2 + 1])
                            .setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(FULL_BRIGHT)
                            .setNormal(normal[0], normal[1], normal[2]);
                }
            }
            try (MeshData mesh = builder.build()) {
                if (mesh == null) {
                    return null;
                }
                ByteBuffer source = mesh.vertexBuffer();
                ByteBuffer copy = ByteBuffer.allocateDirect(source.remaining()).order(source.order());
                copy.put(source).flip();
                return copy;
            }
        }
    }

    @Override
    public void close() {
        for (Mesh mesh : this.meshes.values()) {
            mesh.close();
        }
        this.meshes.clear();
    }

    private static final class FluidCapture implements VertexConsumer {
        private final Quads quads;
        private final float[] positions = new float[12];
        private final float[] uvs = new float[8];
        private final int[] colors = new int[4];
        private int count = -1;

        private FluidCapture(Quads quads) {
            this.quads = quads;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.count++;
            this.positions[this.count * 3] = x;
            this.positions[this.count * 3 + 1] = y;
            this.positions[this.count * 3 + 2] = z;
            this.colors[this.count] = 0xFFFFFFFF;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            this.colors[this.count] = a << 24 | r << 16 | g << 8 | b;
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            this.colors[this.count] = color;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.uvs[this.count * 2] = u;
            this.uvs[this.count * 2 + 1] = v;
            if (this.count == 3) {
                this.flush();
            }
            return this;
        }

        private void flush() {
            this.count = -1;
            float ux = this.positions[3] - this.positions[0];
            float uy = this.positions[4] - this.positions[1];
            float uz = this.positions[5] - this.positions[2];
            float vx = this.positions[6] - this.positions[0];
            float vy = this.positions[7] - this.positions[1];
            float vz = this.positions[8] - this.positions[2];
            float nx = uy * vz - uz * vy;
            float ny = uz * vx - ux * vz;
            float nz = ux * vy - uy * vx;
            float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (length > 0) {
                nx /= length;
                ny /= length;
                nz /= length;
            }
            this.quads.add(this.positions.clone(), this.uvs.clone(), this.colors.clone(), nx, ny, nz);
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

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }
    }
}
