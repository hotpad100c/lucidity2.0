package ml.mypals.lucidity.features.betterBarrier;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.BETTER_BARRIER;
import static ml.mypals.lucidity.config.FeatureToggle.FORCE_RENDER_TECHNICAL_BLOCKS;

public class BetterBarrier {
    private static final Identifier BARRIER_SPRITE = Identifier.fromNamespaceAndPath(MOD_ID, "block/barrier");

    public static boolean barrierInMesh() {
        return BETTER_BARRIER.getBooleanValue() || FORCE_RENDER_TECHNICAL_BLOCKS.getBooleanValue();
    }

    public static boolean barrierVisible() {
        if (FORCE_RENDER_TECHNICAL_BLOCKS.getBooleanValue()) {
            return true;
        }
        Player player = Minecraft.getInstance().player;
        return BETTER_BARRIER.getBooleanValue() && player != null && player.isHolding(Items.BARRIER);
    }

    @Nullable
    public static BooleanSupplier spriteVisibility(Identifier sprite) {
        return sprite.equals(BARRIER_SPRITE) ? BetterBarrier::barrierVisible : null;
    }
}
