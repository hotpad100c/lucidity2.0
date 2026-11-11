package ml.mypals.lucidity.features.visualizers.raid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record RaidSnapshot(
        int id,
        BlockPos center,
        List<BlockPos> previousCenters,
        Status status,
        boolean active,
        int wavesSpawned,
        int totalWaves,
        boolean bonusWave,
        boolean moreWaves,
        int omenLevel,
        int maxOmenLevel,
        float health,
        float totalHealth,
        int cooldownTicks,
        int celebrationTicks,
        long ticksActive,
        boolean centerInVillage,
        @Nullable BlockPos waveSpawnPos,
        List<RaiderInfo> raiders,
        List<SectionPos> villageSections
) {
    public enum Status {
        ONGOING,
        VICTORY,
        LOSS,
        STOPPED
    }

    public record RaiderInfo(int entityId, int wave, boolean leader) {
    }

    public boolean waitingForWave() {
        return this.status == Status.ONGOING && this.raiders.isEmpty() && this.moreWaves && this.cooldownTicks > 0;
    }
}
