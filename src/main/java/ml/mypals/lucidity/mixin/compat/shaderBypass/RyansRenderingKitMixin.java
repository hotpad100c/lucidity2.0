package ml.mypals.lucidity.mixin.compat.shaderBypass;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ml.mypals.exit.api.PortalOverrides;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.Mixin;

//? if >=26.2 {
/*@Mixin(value = ml.mypals.ryansrenderingkit.era.submit.SubmitFrame.class, remap = false)
*///?} else {
@Mixin(value = ml.mypals.ryansrenderingkit.render.MainRender.class, remap = false)
//?}
public abstract class RyansRenderingKitMixin {
    //? if >=26.2 {
    /*@WrapMethod(method = "collect")
    private static void lucidity$bypassSubmitted(net.minecraft.client.renderer.SubmitNodeCollector collector, Runnable render, Operation<Void> original) {
        original.call(ShaderBypass.collector(BypassTarget.RYANS_RENDERING_KIT, collector), render);
    }

    @WrapMethod(method = "drawPending")
    private static void lucidity$bypassDeferred(Operation<Void> original) {
        ShaderBypass.render(BypassTarget.RYANS_RENDERING_KIT, PortalOverrides.DEFAULT.withRenderingLevel(PortalOverrides.Switch.OFF),
                () -> original.call());
    }
    *///?} else {
    @WrapMethod(method = "render")
    private static void lucidity$bypassShaderPack(com.mojang.blaze3d.vertex.PoseStack poseStack, net.minecraft.client.Camera camera, float tickDelta, Operation<Void> original) {
        ShaderBypass.render(BypassTarget.RYANS_RENDERING_KIT, PortalOverrides.DEFAULT.withRenderingLevel(PortalOverrides.Switch.OFF),
                () -> original.call(poseStack, camera, tickDelta));
    }
    //?}
}
