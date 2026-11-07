package ml.mypals.lucidity.mixin.compat.shaderBypass;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.dy.masa.malilib.interfaces.IRenderer;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "fi.dy.masa.malilib.event.RenderEventHandler")
public abstract class RenderEventHandlerMixin {
    //? if >=26.3 {
    /*@WrapOperation(method = "*", at = @At(value = "INVOKE",
            target = "Lfi/dy/masa/malilib/interfaces/IRenderer;onRenderWorldLast(Lcom/mojang/blaze3d/pipeline/RenderTarget;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/renderer/RenderBuffers;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Lnet/minecraft/util/profiling/ProfilerFiller;)V"))
    private void lucidity$bypassModRenderer(IRenderer renderer, com.mojang.blaze3d.pipeline.RenderTarget target,
                                            net.minecraft.client.renderer.state.level.CameraRenderState camera,
                                            net.minecraft.client.renderer.culling.Frustum frustum,
                                            net.minecraft.client.renderer.RenderBuffers buffers,
                                            com.mojang.renderpearl.api.buffers.GpuBufferSlice fog,
                                            org.joml.Vector4f fogColor,
                                            net.minecraft.util.profiling.ProfilerFiller profiler,
                                            Operation<Void> original) {
        ShaderBypass.render(BypassTarget.forRenderer(renderer),
                () -> original.call(renderer, target, camera, frustum, buffers, fog, fogColor, profiler));
    }
    *///?} else {
    @WrapOperation(method = "*", at = @At(value = "INVOKE",
            target = "Lfi/dy/masa/malilib/interfaces/IRenderer;onRenderWorldLast(Lcom/mojang/blaze3d/pipeline/RenderTarget;Lorg/joml/Matrix4fc;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/renderer/RenderBuffers;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Lnet/minecraft/util/profiling/ProfilerFiller;)V"))
    private void lucidity$bypassModRenderer(IRenderer renderer, com.mojang.blaze3d.pipeline.RenderTarget target,
                                            org.joml.Matrix4fc modelView,
                                            net.minecraft.client.renderer.state.level.CameraRenderState camera,
                                            net.minecraft.client.renderer.culling.Frustum frustum,
                                            net.minecraft.client.renderer.RenderBuffers buffers,
                                            com.mojang.blaze3d.buffers.GpuBufferSlice fog,
                                            org.joml.Vector4f fogColor,
                                            net.minecraft.util.profiling.ProfilerFiller profiler,
                                            Operation<Void> original) {
        ShaderBypass.render(BypassTarget.forRenderer(renderer),
                () -> original.call(renderer, target, modelView, camera, frustum, buffers, fog, fogColor, profiler));
    }
    //?}
}
