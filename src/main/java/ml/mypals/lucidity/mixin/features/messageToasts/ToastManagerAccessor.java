package ml.mypals.lucidity.mixin.features.messageToasts;

import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.BitSet;

@Mixin(ToastManager.class)
public interface ToastManagerAccessor {
    @Accessor("occupiedSlots")
    BitSet lucidity$occupiedSlots();
}
