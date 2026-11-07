package ml.mypals.lucidity.features.betterBarrier;

import ml.mypals.lucidity.config.FeatureToggle;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.BooleanSupplier;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.BETTER_BARRIER;
import static ml.mypals.lucidity.config.FeatureToggle.BETTER_LIGHT;
import static ml.mypals.lucidity.config.FeatureToggle.BETTER_STRUCTURE_VOID;
import static ml.mypals.lucidity.config.FeatureToggle.FORCE_RENDER_TECHNICAL_BLOCKS;

public class BetterBarrier {
    private static final Map<Identifier, BooleanSupplier> SPRITE_VISIBILITY = Map.of(
            Identifier.fromNamespaceAndPath(MOD_ID, "block/barrier"), BetterBarrier::barrierVisible,
            Identifier.fromNamespaceAndPath(MOD_ID, "block/structure_void"), BetterBarrier::structureVoidVisible,
            Identifier.fromNamespaceAndPath(MOD_ID, "block/light"), BetterBarrier::lightVisible
    );

    public static boolean barrierInMesh() {
        return inMesh(BETTER_BARRIER);
    }

    public static boolean structureVoidInMesh() {
        return inMesh(BETTER_STRUCTURE_VOID);
    }

    public static boolean lightInMesh() {
        return inMesh(BETTER_LIGHT);
    }

    public static boolean barrierVisible() {
        return visible(BETTER_BARRIER, Items.BARRIER);
    }

    public static boolean structureVoidVisible() {
        return visible(BETTER_STRUCTURE_VOID, Items.STRUCTURE_VOID);
    }

    public static boolean lightVisible() {
        return visible(BETTER_LIGHT, Items.LIGHT);
    }

    @Nullable
    public static BooleanSupplier spriteVisibility(Identifier sprite) {
        return SPRITE_VISIBILITY.get(sprite);
    }

    private static boolean inMesh(FeatureToggle toggle) {
        return toggle.getBooleanValue() || FORCE_RENDER_TECHNICAL_BLOCKS.getBooleanValue();
    }

    private static boolean visible(FeatureToggle toggle, Item item) {
        if (FORCE_RENDER_TECHNICAL_BLOCKS.getBooleanValue()) {
            return true;
        }
        Minecraft minecraft = Minecraft.getInstance();
        return toggle.getBooleanValue() && minecraft != null && minecraft.player != null && minecraft.player.isHolding(item);
    }
}
