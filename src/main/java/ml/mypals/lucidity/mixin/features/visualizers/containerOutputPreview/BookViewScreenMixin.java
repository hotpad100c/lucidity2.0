package ml.mypals.lucidity.mixin.features.visualizers.containerOutputPreview;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import static ml.mypals.lucidity.config.FeatureToggle.CONTAINER_SIGNAL_PREVIEW;

@Mixin(BookViewScreen.class)
public abstract class BookViewScreenMixin {
    @Shadow private int currentPage;

    @Shadow protected abstract int getNumPages();

    @ModifyArg(
            method = "visitText",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/ActiveTextCollector;accept(Lnet/minecraft/client/gui/TextAlignment;IILnet/minecraft/network/chat/Component;)V"
            ),
            index = 3
    )
    private Component appendComparatorOutput(Component pageMsg) {
        if (!CONTAINER_SIGNAL_PREVIEW.getBooleanValue()) return pageMsg;
        int pageCount = this.getNumPages();
        float progress = pageCount > 1 ? (float) this.currentPage / ((float) pageCount - 1.0F) : 1.0F;
        int output = Mth.floor(progress * 14.0F) + 1;
        return Component.empty().append(pageMsg).append(Component.literal("(C: " + output + ")").withStyle(ChatFormatting.GOLD));
    }
}
