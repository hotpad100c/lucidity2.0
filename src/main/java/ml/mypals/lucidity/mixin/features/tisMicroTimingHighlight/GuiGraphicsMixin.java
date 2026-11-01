package ml.mypals.lucidity.mixin.features.tisMicroTimingHighlight;

import net.minecraft.client.gui.Font;
//? if >=26.1 {
/*import net.minecraft.client.gui.screens.Screen;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static ml.mypals.lucidity.config.FeatureToggle.MICROTIMING_MARKER_VISUALIZER;
import static ml.mypals.lucidity.features.tisMicroTiminghighlight.MicroTimingAnalyzer.decodeParentHidden;
import static ml.mypals.lucidity.features.tisMicroTiminghighlight.MicrotimingKeyWorldTracker.*;


//? if >=26.1 {
/*@Mixin(Screen.class)
*///?} else {
@Mixin(GuiGraphics.class)
//?}
public abstract class GuiGraphicsMixin {

    //? if >=26.1 {
    /*@Inject(method = "componentHoverEffect",at =@At("HEAD"))
    *///?} else {
    @Inject(method = "renderComponentHoverEffect",at =@At("HEAD"))
    //?}
    public void renderComponentHoverEffect(Font font, Style style, int i, int j, CallbackInfo ci) {
        if (MICROTIMING_MARKER_VISUALIZER.getBooleanValue() && style != null && style.getHoverEvent() != null) {
            HoverEvent hoverEvent = style.getHoverEvent();
            if (hoverEvent != null && hoverEvent.action() == HoverEvent.Action.SHOW_TEXT) {
                HoverEvent.ShowText showText = (HoverEvent.ShowText)hoverEvent;
                Component component = showText.value();
                if (component != null) {
                    String content = component.getString();

                    if (isMarkerLog(content)) {
                        Vec3 vec3 = parseMarkerPos(content);
                        DyeColor dyeColor = parseMarkerColor(content);
                        if(vec3 != null && dyeColor != null){
                            if(style.getClickEvent() instanceof ClickEvent.CopyToClipboard copyToClipboard){
                                updateActorPos(vec3,dyeColor,decodeParentHidden(copyToClipboard.value()));
                            } else {
                                    updateActorPos(vec3, dyeColor, null);
                            }
                        }
                    }
                }
            }

        }
    }
}
