package ml.mypals.lucidity.sideview;

import ml.mypals.lucidity.features.multiServerChat.SideServer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

record SideViewState(SideServer server, Vec3 eye, float yaw, float pitch, int x0, int y0, int x1, int y1,
                     @Nullable ScreenRectangle scissorArea) implements PictureInPictureRenderState {
    @Override
    public float scale() {
        return 1;
    }

    @Override
    public @Nullable ScreenRectangle bounds() {
        return PictureInPictureRenderState.getBounds(this.x0, this.y0, this.x1, this.y1, this.scissorArea);
    }
}
