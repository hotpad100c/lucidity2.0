package ml.mypals.lucidity.mixin.compat.shaderBypass;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
*///?} else {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
//?}

//? if >=26.2 {
/*@Mixin(targets = "net/minecraft/client/renderer/LevelRenderer")
*///?} else {
@Mixin(targets = "net/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives")
//?}
public abstract class VanillaDebugRenderersMixin {
    //? if >=26.2 {
    /*@WrapOperation(method = "submitFeatures", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives;submit(Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Z)V"))
    private void lucidity$bypassDebugGizmos(net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives primitives,
                                            net.minecraft.client.renderer.SubmitNodeCollector collector,
                                            net.minecraft.client.renderer.state.level.CameraRenderState cameraState,
                                            boolean onTop, Operation<Void> original) {
        original.call(primitives, ShaderBypass.collector(ShaderBypass.currentOr(BypassTarget.MINECRAFT), collector), cameraState, onTop);
    }
    *///?} else {
    @WrapMethod(method = "render")
    private void lucidity$bypassDebugGizmos(com.mojang.blaze3d.vertex.PoseStack poseStack,
                                            net.minecraft.client.renderer.MultiBufferSource bufferSource,
                                            net.minecraft.client.renderer.state.level.CameraRenderState cameraState,
                                            org.joml.Matrix4fc modelView, Operation<Void> original) {
        ShaderBypass.render(ShaderBypass.currentOr(BypassTarget.MINECRAFT), () -> original.call(poseStack, bufferSource, cameraState, modelView));
    }
    //?}
}
