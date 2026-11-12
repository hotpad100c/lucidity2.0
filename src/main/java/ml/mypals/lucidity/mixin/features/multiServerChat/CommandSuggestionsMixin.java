package ml.mypals.lucidity.mixin.features.multiServerChat;

import com.mojang.brigadier.CommandDispatcher;
import ml.mypals.lucidity.features.multiServerChat.MultiServerChat;
import ml.mypals.lucidity.features.multiServerChat.SideServer;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CommandSuggestions.class)
public class CommandSuggestionsMixin {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Redirect(method = {"updateCommandInfo", "fillNodeUsage"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;"))
    private CommandDispatcher<ClientSuggestionProvider> lucidity$sideServerCommands(ClientPacketListener connection) {
        SideServer viewing = MultiServerChat.viewing();
        CommandDispatcher<Object> commands = viewing != null ? viewing.commands() : null;
        return commands != null ? (CommandDispatcher) commands : connection.getCommands();
    }
}
