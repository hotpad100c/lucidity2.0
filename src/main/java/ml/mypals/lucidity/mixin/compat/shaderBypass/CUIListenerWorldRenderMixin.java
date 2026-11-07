package ml.mypals.lucidity.mixin.compat.shaderBypass;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "org.enginehub.worldeditcui.event.listeners.CUIListenerWorldRender")
public abstract class CUIListenerWorldRenderMixin {
    //? if >=26.3 {
    /*@WrapMethod(method = "onRender")
    private void lucidity$bypassShaderPack(float partialTicks, net.minecraft.client.renderer.SubmitNodeCollector collector,
                                           com.mojang.blaze3d.vertex.PoseStack poseStack, Operation<Void> original) {
        original.call(partialTicks, ShaderBypass.collector(BypassTarget.WORLDEDIT_CUI, collector), poseStack);
    }
    *///?} else {
    @WrapMethod(method = "onRender")
    private void lucidity$bypassShaderPack(float partialTicks, Operation<Void> original) {
        ShaderBypass.render(BypassTarget.WORLDEDIT_CUI, () -> original.call(partialTicks));
    }
    //?}
}
