package ml.mypals.lucidity.mixin.features.blockGlow;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.lucidity.features.blockGlow.GlowRenderer;
import ml.mypals.lucidity.features.blockGlow.GlowSubmitCollector;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
/*import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
*///?} else if <26.2 {
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.LevelRenderState;
//?}

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
	@WrapOperation(
		method = "submitBlockEntities",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"
		)
	)
	private <S extends BlockEntityRenderState> void lucidity$glowBlockEntity(
		BlockEntityRenderDispatcher dispatcher,
		S state,
		PoseStack poseStack,
		SubmitNodeCollector collector,
		CameraRenderState camera,
		Operation<Void> original
	) {
		original.call(dispatcher, state, poseStack, GlowSubmitCollector.wrap(collector, state.blockPos), camera);
	}

	//? if >=26.3 {
	/*@WrapOperation(
		method = "executeOutline",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeOutline(Lcom/mojang/renderpearl/api/commands/RenderPass;)V")
	)
	private void lucidity$drawGlow(FeatureRenderDispatcher.PreparedFrame frame, RenderPass renderPass, Operation<Void> original) {
		original.call(frame, renderPass);
		GlowRenderer.draw(renderPass);
	}
	*///?} else if >=26.2 {
	/*@Inject(
		method = "lambda$addMainPass$0",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeOutline()V", shift = At.Shift.AFTER)
	)
	private void lucidity$drawGlow(CallbackInfo ci) {
		GlowRenderer.render();
	}
	*///?} else {
	@Inject(method = "extractVisibleEntities", at = @At("TAIL"))
	private void lucidity$keepOutlinePass(Camera camera, Frustum frustum, DeltaTracker deltaTracker, LevelRenderState output, CallbackInfo ci) {
		if (GlowRenderer.hasAnything()) {
			output.haveGlowingEntities = true;
		}
	}

	@Inject(
		method = "lambda$addMainPass$0",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OutlineBufferSource;endOutlineBatch()V", shift = At.Shift.AFTER)
	)
	private void lucidity$drawGlow(CallbackInfo ci) {
		GlowRenderer.render();
	}
	//?}
}
