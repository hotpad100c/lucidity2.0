package ml.mypals.lucidity.mixin.features.multiServerChat;

import ml.mypals.lucidity.features.multiServerChat.ChatServerTabs;
import ml.mypals.lucidity.features.multiServerChat.MultiServerChat;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    public abstract String normalizeChatMessage(String message);

    @Inject(method = "removed", at = @At("HEAD"))
    private void lucidity$showMainServerChat(CallbackInfo ci) {
        MultiServerChat.onChatClosed();
    }

    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void lucidity$sendToSideServer(String msg, boolean addToRecent, CallbackInfo ci) {
        if (MultiServerChat.viewing() == null) {
            return;
        }
        ci.cancel();
        String message = this.normalizeChatMessage(msg);
        if (message.isEmpty()) {
            return;
        }
        if (addToRecent) {
            MultiServerChat.chat().addRecentChat(message);
        }
        MultiServerChat.sendFromChat(message);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void lucidity$renderServerTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        ChatServerTabs.render(graphics, this.font, this.height, mouseX, mouseY);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void lucidity$clickServerTab(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() == Platform.MOUSE_LEFT && ChatServerTabs.click(this.font, this.height, event.x(), event.y())) {
            cir.setReturnValue(true);
        }
    }
}
