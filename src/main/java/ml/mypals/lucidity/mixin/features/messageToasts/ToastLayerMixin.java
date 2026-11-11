package ml.mypals.lucidity.mixin.features.messageToasts;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ml.mypals.lucidity.features.messageToasts.MessageToasts;
//? if >=26.2 {
/*import net.minecraft.client.gui.Gui;
*///?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
//? if <26.2 {
import net.minecraft.client.renderer.GameRenderer;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.2 {
/*@Mixin(Gui.class)
*///?} else {
@Mixin(GameRenderer.class)
//?}
public class ToastLayerMixin {
    @WrapOperation(
            //? if >=26.2 {
            /*method = "extractRenderState",
            *///?} else {
            method = "extractGui",
            //?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/toasts/ToastManager;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
    )
    private void lucidity$renderMessageToasts(ToastManager manager, GuiGraphicsExtractor graphics, Operation<Void> original) {
        MessageToasts.render(graphics);
        original.call(manager, graphics);
    }
}
