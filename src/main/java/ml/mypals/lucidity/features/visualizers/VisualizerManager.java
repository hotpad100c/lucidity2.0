package ml.mypals.lucidity.features.visualizers;

import ml.mypals.lucidity.features.commandHelper.CommandHelperManager;
import ml.mypals.lucidity.features.netherPosCaculator.NetherPosCaculatorManager;
import ml.mypals.lucidity.features.specialStructureDisplays.TreeGrowthSpaceManager;
import ml.mypals.lucidity.features.visualizers.dragonWaypoints.DragonWaypointManager;
import ml.mypals.lucidity.features.visualizers.mobFollowRange.MobFollowRangeManager;
import ml.mypals.lucidity.features.visualizers.raid.RaidVisualizerManager;
import ml.mypals.lucidity.features.visualizers.spear.SpearAttackManager;
import ml.mypals.lucidity.features.visualizers.trajectory.TrajectoryManager;
public class VisualizerManager {
    public static void tick() {
        DragonWaypointManager.tick();
        NetherPosCaculatorManager.tick();
        CommandHelperManager.tick();
        MobFollowRangeManager.tick();
        TreeGrowthSpaceManager.tick();
        TrajectoryManager.tick();
        RaidVisualizerManager.tick();
        SpearAttackManager.tick();
    }
}
