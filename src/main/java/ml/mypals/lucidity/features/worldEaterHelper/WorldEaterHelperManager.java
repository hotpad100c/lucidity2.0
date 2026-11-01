package ml.mypals.lucidity.features.worldEaterHelper;

import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.lucidity.selectiverendering.render.hiding.AlphaGetter;
import ml.mypals.lucidity.utils.BlockMatchRule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static ml.mypals.lucidity.config.LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_HEIGHT;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS;
import static ml.mypals.lucidity.utils.BlockMatchRule.parseRule;

public class WorldEaterHelperManager {


    private static final CopyOnWriteArrayList<BlockMatchRule> RULES = new CopyOnWriteArrayList<>();

    private static final Quaternionf TILT = new Quaternionf()
            .rotationTo(new Vector3f(1, 1, 1).normalize(), new Vector3f(0, 1, 0))
            .mul(Axis.YP.rotationDegrees(45f));

    public static Matrix4f transform(float originX, float originY, float originZ) {
        return new Matrix4f()
                .translate(originX + 0.5f, originY + 0.5f + WORLD_EATER_MINE_HELPER_HEIGHT.getFloatValue(), originZ + 0.5f)
                .rotate(TILT)
                .translate(-(originX + 0.5f), -(originY + 0.5f), -(originZ + 0.5f));
    }

    public static void refresh() {
        resolveTargetBlocksFromString(WORLD_EATER_MINE_HELPER_TARGETS.getStrings());
        Platform.rebuildAll();
    }

    public static void resolveTargetBlocksFromString(List<String> blockStrings) {
        RULES.clear();

        for (String raw : blockStrings) {
            String input = raw.replace(" ", "");
            try {
                RULES.add(parseRule(input));
            } catch (Exception e) {
                System.err.println("[Lucidity] Failed to parse rule: " + raw);
            }
        }

        if (Minecraft.getInstance().level != null) {
            Platform.rebuildAll();
        }
    }



    public static boolean shouldRender(BlockState state, BlockPos pos) {
        Level level = Minecraft.getInstance().level;
        if (level == null || !isSelectedBlockType(state)) return false;

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        int yMax = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        if (y < yMax) {
            int checked = 0;
            BlockPos.MutableBlockPos test = new BlockPos.MutableBlockPos();
            test.set(pos);
            for (Direction direction:Direction.values()){
                test.set(pos.relative(direction));
                BlockState relative = level.getBlockState(test);
                if (AlphaGetter.isHidden(relative, test)
                        || !relative.isSolidRender()) {
                    return true;
                }
            }
            for (int i = y + 1; i <= yMax && checked < 20; ++i) {
                test.set(x, i, z);
                BlockState above = level.getBlockState(test);
                if (!AlphaGetter.isHidden(above, test) && above.isSolidRender()) {
                    return false;
                }
                checked++;
            }
        }
        return true;
    }

    public static boolean isSelectedBlockType(BlockState state) {
        for (BlockMatchRule rule : RULES) {
            if (rule.matches(state)) return true;
        }
        return false;
    }
}
