package ml.mypals.lucidity.mixin.features.undoRedo;

import ml.mypals.lucidity.features.undoRedo.recorder.ActionRecorder;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void lucidity$beforeUseItemOn(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        ActionRecorder.beforeUseItemOn(player, hand, hit);
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void lucidity$afterUseItemOn(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        ActionRecorder.afterUseItemOn();
    }

    @Inject(method = "useItem", at = @At("HEAD"))
    private void lucidity$beforeUseItem(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ActionRecorder.beforeUseItem(player, hand);
    }
}
