package ml.mypals.lucidity.mixin.compat.shaderBypass;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if >=26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.shaderBypass.ShaderBypass;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}

@Pseudo
@Mixin(targets = "carpet.script.utils.ShapesRenderer$RenderedSprite")
public abstract class CarpetSpriteRendererMixin {
    //? if >=26.3 {
    /*// Deferred submissions already apply the camera view, so Carpet's inverse camera rotation would rotate the sprite twice.
    @WrapOperation(method = "renderLines", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotate(Lorg/joml/Quaternionfc;)V", ordinal = 0))
    private void lucidity$keepSpriteInWorldSpace(PoseStack pose, Quaternionfc rotation, Operation<Void> original) {
        if (!ShaderBypass.CARPET_NEEDS_DEFERRED_RENDER_FIX || !BypassTarget.CARPET.enabled()) {
            original.call(pose, rotation);
        }
    }
    *///?} else if >=26.2 {
    /*// Deferred submissions already apply the camera view, so Carpet's inverse camera rotation would rotate the sprite twice.
    @WrapOperation(method = "renderLines", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V", ordinal = 0))
    private void lucidity$keepSpriteInWorldSpace(PoseStack pose, Quaternionfc rotation, Operation<Void> original) {
        if (!ShaderBypass.CARPET_NEEDS_DEFERRED_RENDER_FIX || !BypassTarget.CARPET.enabled()) {
            original.call(pose, rotation);
        }
    }
    *///?}

    //? if >=26.2 {
    /*@ModifyArg(method = "renderLines", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockModelRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"), index = 1)
    private SubmitNodeCollector lucidity$collectBlock(SubmitNodeCollector collector) {
        return ShaderBypass.collector(BypassTarget.CARPET, collector);
    }

    @ModifyArg(method = "renderLines", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;submit(Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"), index = 2)
    private SubmitNodeCollector lucidity$collectBlockEntity(SubmitNodeCollector collector) {
        return ShaderBypass.collector(BypassTarget.CARPET, collector);
    }

    @ModifyArg(method = "renderLines", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"), index = 1)
    private SubmitNodeCollector lucidity$collectItem(SubmitNodeCollector collector) {
        return ShaderBypass.collector(BypassTarget.CARPET, collector);
    }
    *///?}
}
