package ml.mypals.lucidity.sideview;

import ml.mypals.lucidity.features.multiServerChat.SideServer;
import ml.mypals.lucidity.features.multiServerChat.SideViewBridge;
import ml.mypals.lucidity.features.multiServerChat.SideWorld;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class SideView {
    static {
        PictureInPictureRendererRegistry.register(context -> new SideViewRenderer());
        SideViewBridge.register(new SideViewBridge.Host() {
            @Override
            public void open(SideServer server) {
                Minecraft minecraft = Minecraft.getInstance();
                minecraft.gui.setScreen(new SideViewScreen(minecraft.gui.screen(), server));
            }

            @Override
            public void draw(GuiGraphicsExtractor graphics, SideServer server, int x0, int y0, int x1, int y1) {
                SideWorld world = server.world();
                if (world != null && x1 > x0 && y1 > y0) {
                    graphics.guiRenderState.addPicturesInPictureState(new SideViewState(server, SideViewRenderer.eye(world),
                            world.yaw(), world.pitch(), x0, y0, x1, y1, null));
                }
            }
        });
    }

    private SideView() {
    }
}
