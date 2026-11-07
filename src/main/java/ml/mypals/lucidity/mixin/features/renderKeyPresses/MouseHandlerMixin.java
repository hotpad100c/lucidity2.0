package ml.mypals.lucidity.mixin.features.renderKeyPresses;

import com.mojang.blaze3d.platform.InputConstants;
import ml.mypals.lucidity.features.renderKeyPresses.KeyPressesManager;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class, priority = 500)
public class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void lucidity$trackMouseButton(long handle, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        KeyPressesManager.onInput(InputConstants.Type.MOUSE.getOrCreate(buttonInfo.button()), action);
    }
}
