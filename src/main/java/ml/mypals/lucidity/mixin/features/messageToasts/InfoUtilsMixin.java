package ml.mypals.lucidity.mixin.features.messageToasts;

import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.features.messageToasts.MessageToasts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InfoUtils.class)
public class InfoUtilsMixin {
    @Inject(method = "printActionbarMessage", at = @At("HEAD"), cancellable = true)
    private static void lucidity$showActionbarAsToast(String key, Object[] args, CallbackInfo ci) {
        if (MessageToasts.enabled() && LucidityConfigs.Generic.MESSAGE_TOAST_ACTIONBAR.getBooleanValue() && MaLiLibConfigs.Generic.ENABLE_ACTIONBAR_MESSAGES.getBooleanValue()) {
            MessageToasts.add(Message.MessageType.INFO, MaLiLibConfigs.Generic.ACTIONBAR_HUD_TICKS.getIntegerValue() * 50L, StringUtils.translate(key, args));
            ci.cancel();
        }
    }
}
