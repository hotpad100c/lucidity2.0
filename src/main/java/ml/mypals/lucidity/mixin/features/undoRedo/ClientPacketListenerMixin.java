package ml.mypals.lucidity.mixin.features.undoRedo;

import ml.mypals.lucidity.features.undoRedo.CommandSender;
import ml.mypals.lucidity.features.undoRedo.TagQueries;
import ml.mypals.lucidity.features.undoRedo.recorder.ActionRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTagQueryPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void lucidity$recordCommand(String command, CallbackInfo ci) {
        if (ActionRecorder.onSendCommand(command)) {
            ci.cancel();
        }
    }

    @Inject(method = "handleTagQueryPacket", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/DebugQueryHandler;handleResponse(ILnet/minecraft/nbt/CompoundTag;)Z"), cancellable = true)
    private void lucidity$takeTagQuery(ClientboundTagQueryPacket packet, CallbackInfo ci) {
        if (TagQueries.handle(packet.getTransactionId(), packet.getTag())) {
            ci.cancel();
        }
    }

    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void lucidity$quietUndoFeedback(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (!Minecraft.getInstance().isSameThread()) return;
        ActionRecorder.onSystemMessage(packet.content());
        if (CommandSender.swallow(packet.content())) {
            ci.cancel();
        }
    }
}
