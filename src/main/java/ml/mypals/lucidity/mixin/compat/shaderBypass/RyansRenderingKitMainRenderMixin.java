package ml.mypals.lucidity.mixin.compat.shaderBypass;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.exit.api.PortalOverrides;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import ml.mypals.ryansrenderingkit.render.MainRender;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MainRender.class, remap = false)
public abstract class RyansRenderingKitMainRenderMixin {
    @WrapMethod(method = "render")
    private static void lucidity$bypassShaderPack(PoseStack poseStack, Camera camera, float tickDelta, Operation<Void> original) {
        ShaderBypass.render(BypassTarget.RYANS_RENDERING_KIT, PortalOverrides.DEFAULT.withRenderingLevel(PortalOverrides.Switch.OFF),
                () -> original.call(poseStack, camera, tickDelta));
    }
}
