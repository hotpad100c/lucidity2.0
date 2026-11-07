package ml.mypals.lucidity.mixin.features.enhancedWorldBorder;

import ml.mypals.lucidity.features.enhancedWorldBorder.EnhancedWorldBorderRenderer;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
/*import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitStage;
*///?}

@Mixin(WorldBorderRenderer.class)
public class WorldBorderRendererMixin {
	//? if >=26.3 {
	/*@Inject(method = "prepare", at = @At("RETURN"))
	private void lucidity_enhancedWorldBorder$prepare(WorldBorderRenderState state, Vec3 cameraPos, double renderDistance, double depthFar, CallbackInfo ci) {
		EnhancedWorldBorderRenderer.prepare(state, cameraPos, renderDistance);
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void lucidity_enhancedWorldBorder$render(WorldBorderRenderState state, RenderPass renderPass, Vec3 cameraPos, double renderDistance, CallbackInfo ci) {
		EnhancedWorldBorderRenderer.draw(renderPass, RenderPipelines.WORLD_BORDER, cameraPos);
	}

	@Inject(method = "renderOit", at = @At("RETURN"))
	private void lucidity_enhancedWorldBorder$renderOit(WorldBorderRenderState state, Vec3 cameraPos, double renderDistance, OitStage stage, RenderPass renderPass, CallbackInfo ci) {
		EnhancedWorldBorderRenderer.draw(renderPass, RenderPipelines.OIT_WORLD_BORDER.getPipeline(stage), cameraPos);
	}
	*///?} else {
	@Inject(method = "render", at = @At("RETURN"))
	private void lucidity_enhancedWorldBorder$render(WorldBorderRenderState state, Vec3 cameraPos, double renderDistance, double depthFar, CallbackInfo ci) {
		EnhancedWorldBorderRenderer.render(state, cameraPos, renderDistance);
	}
	//?}
}
