package ml.mypals.lucidity.mixin.features.visualizers.raid;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.raid.Raid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(Raid.class)
public interface RaidAccessor {
    @Accessor("numGroups")
    int lucidity$getGroupCount();

    @Accessor("raidCooldownTicks")
    int lucidity$getCooldownTicks();

    @Accessor("celebrationTicks")
    int lucidity$getCelebrationTicks();

    @Accessor("ticksActive")
    long lucidity$getTicksActive();

    @Accessor("waveSpawnPos")
    Optional<BlockPos> lucidity$getWaveSpawnPos();
}
