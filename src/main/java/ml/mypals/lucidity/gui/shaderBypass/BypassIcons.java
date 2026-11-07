package ml.mypals.lucidity.gui.shaderBypass;

import com.mojang.blaze3d.platform.NativeImage;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.util.EnumMap;
import java.util.Map;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;

final class BypassIcons {
    private static final int MISSING_BACKGROUND = 0xFF343D47;
    private static final int INITIALS_COLOR = 0xFF15202B;
    private static final int MISSING_INITIALS_COLOR = 0xFF67727E;

    private final Map<BypassTarget, Identifier> icons = new EnumMap<>(BypassTarget.class);
    private boolean loaded;

    private void load() {
        this.loaded = true;
        for (BypassTarget target : BypassTarget.values()) {
            FabricLoader.getInstance().getModContainer(target.id()).ifPresent(container ->
                    container.getMetadata().getIconPath(64).flatMap(container::findPath).ifPresent(path -> {
                        try (InputStream stream = Files.newInputStream(path)) {
                            NativeImage image = NativeImage.read(stream);
                            Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, "shader_bypass_icons/" + target.id());
                            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toLanguageKey, image));
                            this.icons.put(target, id);
                        } catch (Exception e) {
                            Lucidity.LOGGER.warn("Could not load the {} icon, using its initials", target.id(), e);
                        }
                    }));
        }
    }

    void draw(GuiContext ctx, GuiBase screen, BypassTarget target, int x, int y, int size) {
        if (!this.loaded) this.load();
        Identifier icon = this.icons.get(target);
        if (icon != null) {
            ctx.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0.0F, 0.0F, size, size, size, size);
            return;
        }
        boolean installed = target.installed();
        RenderUtils.drawRect(ctx, x, y, size, size, installed ? target.color() : MISSING_BACKGROUND);
        String initials = target.initials();
        screen.drawString(ctx, initials, x + (size - screen.getStringWidth(initials)) / 2 + 1, y + (size - screen.fontHeight) / 2 + 1,
                installed ? INITIALS_COLOR : MISSING_INITIALS_COLOR);
    }

    void close() {
        this.icons.values().forEach(Minecraft.getInstance().getTextureManager()::release);
        this.icons.clear();
        this.loaded = false;
    }
}
