package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.indigo;

import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.CardinalLighting;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl", remap = false)
public abstract class AltModelBlockRendererMixin {
	@Inject(method = "transform", at = @At("HEAD"), remap = false)
	private void lucidity$unshadedCopy(MutableQuadView quad, CallbackInfoReturnable<Boolean> cir) {
		if (WorldEaterTransformState.isRenderingTransformed()) {
			quad.emissive(true);
		}
	}

	@WrapOperation(method = "shadeQuad", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockAndTintGetter;cardinalLighting()Lnet/minecraft/world/level/CardinalLighting;"), remap = false)
	private CardinalLighting lucidity$noDirectionalShade(BlockAndTintGetter level, Operation<CardinalLighting> original) {
		return WorldEaterTransformState.isRenderingTransformed() ? WorldEaterTransformState.UNSHADED : original.call(level);
	}

	@Inject(method = "transform", at = @At("RETURN"), remap = false)
	private void lucidity$liftCopy(MutableQuadView quad, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() || !WorldEaterTransformState.isRenderingTransformed()) {
			return;
		}

		Matrix4f transform = WorldEaterTransformState.transform();
		if (transform == null) {
			return;
		}

		Vector3f position = new Vector3f();
		for (int i = 0; i < 4; i++) {
			transform.transformPosition(position.set(quad.x(i), quad.y(i), quad.z(i)));
			quad.pos(i, position);
		}
	}
}
