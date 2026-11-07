package ml.mypals.lucidity.mixin.features.renderKeyPresses;

import com.mojang.blaze3d.platform.InputConstants;
import ml.mypals.lucidity.features.renderKeyPresses.KeyPressesManager;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KeyboardHandler.class, priority = 500)
public class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void lucidity$trackKeyPress(long handle, int action, KeyEvent event, CallbackInfo ci) {
        KeyPressesManager.onInput(InputConstants.getKey(event), action);
    }
}
