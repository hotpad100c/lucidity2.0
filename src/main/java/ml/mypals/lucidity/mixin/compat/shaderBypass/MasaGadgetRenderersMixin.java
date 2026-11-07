package ml.mypals.lucidity.mixin.compat.shaderBypass;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if <=26.2 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.injection.Coerce;
//?}

@Pseudo
@Mixin(targets = {
        "com.plusls.MasaGadget.impl.feature.entityInfo.EntityInfoRenderer",
        "com.plusls.MasaGadget.impl.feature.entityTrace.EntityTraceRenderer"
})
public abstract class MasaGadgetRenderersMixin {
    //? if <=26.2 {
    @WrapMethod(method = "postRenderLevel(Lnet/minecraft/client/multiplayer/ClientLevel;Ltop/hendrixshen/magiclib/api/render/context/LevelRenderContext;)V")
    private void lucidity$bypassWorldOverlays(ClientLevel level, @Coerce Object context, Operation<Void> original) {
        ShaderBypass.render(BypassTarget.MASAGADGET, () -> original.call(level, context));
    }

    // Older MasaGadget releases implement MagicLib's three-argument callback instead.
    @WrapMethod(method = "postRenderLevel(Lnet/minecraft/world/level/Level;Ltop/hendrixshen/magiclib/api/render/context/RenderContext;F)V")
    private void lucidity$bypassLegacyWorldOverlays(Level level, @Coerce Object context, float partialTick, Operation<Void> original) {
        ShaderBypass.render(BypassTarget.MASAGADGET, () -> original.call(level, context, partialTick));
    }
    //?}
}
