package ml.mypals.lucidity.mixin.features.visualizers.raid;

import ml.mypals.lucidity.features.visualizers.raid.RaidCenterHistory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.raid.Raid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(Raid.class)
public abstract class RaidMixin implements RaidCenterHistory {
    @Unique
    private static final int MAX_PREVIOUS_CENTERS = 64;

    @Unique
    private final List<BlockPos> lucidity$previousCenters = new ArrayList<>();

    @Shadow
    public abstract BlockPos getCenter();

    @Inject(method = "setCenter(Lnet/minecraft/core/BlockPos;)V", at = @At("HEAD"))
    private void lucidity$recordCenter(BlockPos center, CallbackInfo ci) {
        BlockPos previous = this.getCenter();
        if (previous.equals(center)) {
            return;
        }
        if (this.lucidity$previousCenters.size() >= MAX_PREVIOUS_CENTERS) {
            this.lucidity$previousCenters.removeFirst();
        }
        this.lucidity$previousCenters.add(previous.immutable());
    }

    @Override
    public List<BlockPos> lucidity$getPreviousCenters() {
        return this.lucidity$previousCenters;
    }
}
