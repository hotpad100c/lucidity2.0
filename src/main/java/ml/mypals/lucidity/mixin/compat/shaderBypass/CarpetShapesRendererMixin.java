package ml.mypals.lucidity.mixin.compat.shaderBypass;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if >=26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;
*///?}

@Pseudo
@Mixin(targets = "carpet.script.utils.ShapesRenderer")
public abstract class CarpetShapesRendererMixin {
    //? if >=26.2 {
    /*@WrapMethod(method = "render")
    private void lucidity$renderShapes(net.minecraft.client.renderer.SubmitNodeStorage storage,
                                       net.minecraft.client.renderer.state.level.LevelRenderState state,
                                       org.joml.Matrix4fc modelView, float partialTick, Operation<Void> original) {
        ShaderBypass.render(BypassTarget.CARPET, () -> original.call(storage, state, modelView, partialTick));
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives;submit(Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Z)V"))
    private void lucidity$collectShapes(net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives primitives,
                                        net.minecraft.client.renderer.SubmitNodeCollector collector,
                                        net.minecraft.client.renderer.state.level.CameraRenderState camera,
                                        boolean onTop, Operation<Void> original) {
        original.call(primitives, ShaderBypass.collector(BypassTarget.CARPET, collector), camera, onTop);
    }
    *///?} else {
    @WrapMethod(method = "render")
    private void lucidity$renderShapes(net.minecraft.client.renderer.RenderBuffers buffers,
                                       net.minecraft.client.renderer.state.level.LevelRenderState state,
                                       org.joml.Matrix4fc modelView, float partialTick, Operation<Void> original) {
        ShaderBypass.render(BypassTarget.CARPET, () -> original.call(buffers, state, modelView, partialTick));
    }
    //?}
}
