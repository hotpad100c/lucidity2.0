package ml.mypals.lucidity.mixin.features.renderKeyPresses;

import ml.mypals.lucidity.features.renderKeyPresses.KeyPressesManager;
import net.minecraft.client.DeltaTracker;
//? if <26.2 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
//?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.2 {
/*import net.minecraft.client.gui.Hud;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
/*@Mixin(Hud.class)
*///?} else {
@Mixin(Gui.class)
//?}
public class GuiMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void lucidity$renderKeyPresses(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        //? if >=26.2 {
        /*boolean hidden = ((Hud) (Object) this).isHidden();
        *///?} else {
        boolean hidden = Minecraft.getInstance().options.hideGui;
        //?}
        if (!hidden) {
            KeyPressesManager.render(graphics);
        }
    }
}
