package ml.mypals.lucidity.mixin.compat.shaderBypass;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ml.mypals.exit.api.PortalOverrides;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "me.fallenbreath.tweakermore.event.TweakerMoreRenderEvents")
public abstract class TweakerMoreRenderEventsMixin {
    @WrapMethod(method = "dispatchRenderWorldPostEvent")
    private static void lucidity$bypassShaderPack(net.minecraft.client.Minecraft mc, org.joml.Matrix4fStack matrixStack,
                                                  Operation<Void> original) {
        ShaderBypass.render(BypassTarget.TWEAKERMORE, PortalOverrides.DEFAULT.withRenderingLevel(PortalOverrides.Switch.OFF),
                () -> original.call(mc, matrixStack));
    }
}
