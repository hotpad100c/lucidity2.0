package ml.mypals.lucidity.features.imageRender;

import com.mojang.blaze3d.platform.NativeImage;
import fi.dy.masa.malilib.render.GuiContext;
import ml.mypals.lucidity.Lucidity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import java.io.File;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;

public final class ImagePreview {
    public enum Status {
        EMPTY, LOADING, READY, FAILED
    }

    private static final String PREVIEW_TEXTURE_PATH = "textures/preview/";
    private static final int DEFAULT_FRAME_DELAY = 100;
    private static final AtomicInteger NEXT_TOKEN = new AtomicInteger();

    private Status status = Status.EMPTY;
    private String source;
    private int token;
    private List<Identifier> frames = List.of();
    private List<Integer> delays = List.of();
    private int imageWidth;
    private int imageHeight;
    private long fileSize;
    private int currentFrame;
    private long frameStart;

    public Status status() {
        return this.status;
    }

    public int imageWidth() {
        return this.imageWidth;
    }

    public int imageHeight() {
        return this.imageHeight;
    }

    public int frameCount() {
        return this.frames.size();
    }

    public long fileSize() {
        return this.fileSize;
    }

    public void show(String newSource) {
        if (newSource.equals(this.source)) return;
        this.clear();

        this.source = newSource;
        this.status = Status.LOADING;
        int newToken = NEXT_TOKEN.incrementAndGet();
        this.token = newToken;

        Thread thread = new Thread(() -> this.load(newSource, newToken), "Lucidity image preview");
        thread.setDaemon(true);
        thread.start();
    }

    public void clear() {
        release(this.frames);
        this.frames = List.of();
        this.delays = List.of();
        this.source = null;
        this.token = 0;
        this.status = Status.EMPTY;
    }

    private void load(String loadSource, int loadToken) {
        List<Identifier> loadedFrames = List.of();
        List<Integer> loadedDelays = List.of();
        try {
            MediaTypeDetector.MediaType type = MediaTypeDetector.detectMediaType(loadSource);
            String texturePath = PREVIEW_TEXTURE_PATH + loadToken;
            if (type == MediaTypeDetector.MediaType.IMAGE) {
                Identifier target = Identifier.fromNamespaceAndPath(MOD_ID, texturePath);
                loadedFrames = List.of(ImageRenderManager.createTexture(loadSource, target));
            } else if (type == MediaTypeDetector.MediaType.GIF) {
                GIFHandler.GifFrameData data = GIFHandler.createGifTextures(loadSource, texturePath);
                loadedFrames = data.identifiers;
                loadedDelays = data.delays;
            }
        } catch (Throwable throwable) {
            Lucidity.LOGGER.warn("Failed to load preview of {}", loadSource, throwable);
        }

        File file = new File(loadSource);
        long size = file.isFile() ? file.length() : 0;
        List<Identifier> finalFrames = loadedFrames;
        List<Integer> finalDelays = loadedDelays;
        Minecraft.getInstance().execute(() -> this.onLoaded(loadToken, finalFrames, finalDelays, size));
    }

    private void onLoaded(int loadToken, List<Identifier> loadedFrames, List<Integer> loadedDelays, long size) {
        if (loadToken != this.token) {
            release(loadedFrames);
            return;
        }

        boolean failed = loadedFrames.isEmpty() || loadedFrames.contains(ImageRenderManager.LOST);
        NativeImage pixels = failed ? null : pixelsOf(loadedFrames.getFirst());
        if (pixels == null) {
            release(loadedFrames);
            this.status = Status.FAILED;
            return;
        }

        this.frames = loadedFrames;
        this.delays = loadedDelays;
        this.imageWidth = pixels.getWidth();
        this.imageHeight = pixels.getHeight();
        this.fileSize = size;
        this.currentFrame = 0;
        this.frameStart = System.currentTimeMillis();
        this.status = Status.READY;
    }

    private static NativeImage pixelsOf(Identifier id) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        return texture instanceof DynamicTexture dynamicTexture ? dynamicTexture.getPixels() : null;
    }

    private static void release(List<Identifier> ids) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        for (Identifier id : ids) {
            if (!id.equals(ImageRenderManager.LOST)) {
                textureManager.release(id);
            }
        }
    }

    public void draw(GuiContext ctx, int x, int y, int width, int height) {
        if (this.status != Status.READY) return;

        float scale = Math.min((float) width / this.imageWidth, (float) height / this.imageHeight);
        int drawWidth = Math.max(1, Math.round(this.imageWidth * scale));
        int drawHeight = Math.max(1, Math.round(this.imageHeight * scale));

        ctx.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, this.nextFrame(),
                x + (width - drawWidth) / 2, y + (height - drawHeight) / 2, 0.0F, 0.0F,
                drawWidth, drawHeight, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
    }

    private Identifier nextFrame() {
        if (this.frames.size() > 1 && this.currentFrame < this.delays.size()) {
            int delay = this.delays.get(this.currentFrame);
            long now = System.currentTimeMillis();
            if (now - this.frameStart >= (delay > 0 ? delay : DEFAULT_FRAME_DELAY)) {
                this.currentFrame = (this.currentFrame + 1) % this.frames.size();
                this.frameStart = now;
            }
        }
        return this.frames.get(this.currentFrame);
    }
}
