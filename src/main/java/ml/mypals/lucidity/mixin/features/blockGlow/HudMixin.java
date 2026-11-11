package ml.mypals.lucidity.mixin.features.blockGlow;

import ml.mypals.lucidity.features.blockGlow.BuildProgressHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
/*import net.minecraft.client.gui.Hud;
*///?} else {
import net.minecraft.client.gui.Gui;
//?}

//? if >=26.2 {
/*@Mixin(Hud.class)
*///?} else {
@Mixin(Gui.class)
//?}
public class HudMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void lucidity$glowProgress(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		BuildProgressHud.render(graphics);
	}
}
