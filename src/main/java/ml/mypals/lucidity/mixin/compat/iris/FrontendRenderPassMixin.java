package ml.mypals.lucidity.mixin.compat.iris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ml.mypals.lucidity.selectiverendering.render.hiding.ShaderPackState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.mojang.renderpearl.frontend.FrontendRenderPass", remap = false)
public class FrontendRenderPassMixin {
    @ModifyExpressionValue(method = "*", at = @At(value = "FIELD", target = "Lcom/mojang/renderpearl/frontend/FrontendGpuDevice;STRICT_VALIDATION:Z"), remap = false)
    private boolean lucidity$skipStrictValidationUnderShaders(boolean strict) {
        return strict && !ShaderPackState.active();
    }
}
