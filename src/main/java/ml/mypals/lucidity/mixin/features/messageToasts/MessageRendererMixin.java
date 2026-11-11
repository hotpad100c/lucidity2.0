package ml.mypals.lucidity.mixin.features.messageToasts;

import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.render.MessageRenderer;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.features.messageToasts.MessageToasts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MessageRenderer.class)
public class MessageRendererMixin {
    @Inject(method = "addMessage(Lfi/dy/masa/malilib/gui/Message$MessageType;JLjava/lang/String;[Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void lucidity$showAsToast(Message.MessageType type, long displayTimeMs, String messageKey, Object[] args, CallbackInfo ci) {
        if (MessageToasts.enabled()) {
            MessageToasts.add(type, displayTimeMs, StringUtils.translate(messageKey, args));
            ci.cancel();
        }
    }
}
