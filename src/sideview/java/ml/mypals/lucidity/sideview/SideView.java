package ml.mypals.lucidity.sideview;

import ml.mypals.lucidity.features.multiServerChat.SideViewBridge;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;

public final class SideView {
    static {
        PictureInPictureRendererRegistry.register(context -> new SideViewRenderer());
        SideViewBridge.register(server -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.gui.setScreen(new SideViewScreen(minecraft.gui.screen(), server));
        });
    }

    private SideView() {
    }
}
