package ml.mypals.lucidity.mixin.compat.shaderBypass;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if =26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
*///?}

@Pseudo
@Mixin(targets = "top.hendrixshen.magiclib.impl.render.text.ImmediateTextDrawer")
public abstract class MagicLibImmediateTextDrawerMixin {
    //? if =26.2 {
    /*// The shared text batch is submitted after MasaGadget's portal closes, so its text gets a batch of its own.
    @Coerce
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
            target = "Ltop/hendrixshen/magiclib/impl/render/text/TextRenderBatch;getActiveBatch()Ltop/hendrixshen/magiclib/impl/render/text/TextRenderBatch;"))
    private Object lucidity$separateMasaGadgetText(Operation<Object> original) {
        if (ShaderBypass.currentOr(null) == BypassTarget.MASAGADGET && BypassTarget.MASAGADGET.enabled()) return null;
        return original.call();
    }
    *///?}
}
