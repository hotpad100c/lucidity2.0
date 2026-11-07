package ml.mypals.lucidity.mixin.compat.shaderBypass;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if <=26.2 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import fi.dy.masa.malilib.render.RenderContext;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@Pseudo
@Mixin(targets = "com.plusls.MasaGadget.util.RenderUtil")
public abstract class MasaGadgetRenderUtilMixin {
    //? if <=26.2 {
    // MasaGadget 4.0.403 writes the tracer line but never submits or closes its context.
    @Inject(method = "drawLine", at = @At("RETURN"))
    private static void lucidity$submitTracerLine(CallbackInfo ci, @Local RenderContext context,
                                                  @Local BufferBuilder builder) throws Exception {
        if (ShaderBypass.currentOr(null) != BypassTarget.MASAGADGET || !BypassTarget.MASAGADGET.enabled()
                || !context.isStarted() || context.isUploaded()) return;
        try (MeshData mesh = builder.build()) {
            if (mesh != null) context.draw(mesh, false, true);
        } finally {
            context.close();
        }
    }
    //?}
}
