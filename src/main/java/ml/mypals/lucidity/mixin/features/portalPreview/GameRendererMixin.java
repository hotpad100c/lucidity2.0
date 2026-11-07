package ml.mypals.lucidity.mixin.features.portalPreview;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.lucidity.selectiverendering.render.hiding.RetainedTerrain;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = {"bobHurt", "bobView"}, at = @At("TAIL"))
	private void lucidity$captureViewBob(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
		RetainedTerrain.setViewBob(poseStack.last().pose());
	}
}
