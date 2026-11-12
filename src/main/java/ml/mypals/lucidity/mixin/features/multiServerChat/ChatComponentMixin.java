package ml.mypals.lucidity.mixin.features.multiServerChat;

import ml.mypals.lucidity.features.multiServerChat.MultiServerChat;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {
    @Inject(method = "addMessage", at = @At("HEAD"), cancellable = true)
    private void lucidity$keepMainServerMessage(Component contents, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
        if (MultiServerChat.divertMainMessage(contents, signature, source, tag)) {
            ci.cancel();
        }
    }

    @Inject(method = "storeState", at = @At("HEAD"))
    private void lucidity$storeMainServerChat(CallbackInfoReturnable<ChatComponent.State> cir) {
        MultiServerChat.showMain();
    }
}
