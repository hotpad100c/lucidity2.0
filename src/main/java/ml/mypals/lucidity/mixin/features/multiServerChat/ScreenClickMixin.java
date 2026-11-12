package ml.mypals.lucidity.mixin.features.multiServerChat;

import ml.mypals.lucidity.features.multiServerChat.MultiServerChat;
import ml.mypals.lucidity.features.multiServerChat.SideServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenClickMixin {
    @Inject(method = "defaultHandleGameClickEvent", at = @At("HEAD"), cancellable = true)
    private static void lucidity$clickOnSideServer(ClickEvent event, Minecraft minecraft, @Nullable Screen activeScreen, CallbackInfo ci) {
        SideServer viewing = MultiServerChat.viewing();
        if (viewing == null || !(activeScreen instanceof ChatScreen)) {
            return;
        }
        switch (event) {
            case ClickEvent.RunCommand run -> {
                MultiServerChat.sendFromChat("/" + Commands.trimOptionalPrefix(run.command()));
                ci.cancel();
            }
            case ClickEvent.Custom custom -> {
                viewing.send(new ServerboundCustomClickActionPacket(custom.id(), custom.payload()));
                ci.cancel();
            }
            case ClickEvent.ShowDialog dialog -> ci.cancel();
            default -> {
            }
        }
    }
}
