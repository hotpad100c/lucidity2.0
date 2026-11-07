package ml.mypals.lucidity.features.worldEaterHelper;

import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.lucidity.selectiverendering.render.hiding.AlphaGetter;
import ml.mypals.lucidity.utils.BlockMatchRule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

import static ml.mypals.lucidity.config.FeatureToggle.WORLD_EATER_MINE_HELPER;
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

    public static boolean active() {
        return WORLD_EATER_MINE_HELPER.getBooleanValue() && !RULES.isEmpty();
    }

    public static void forEachProjection(SectionPos section, BlockGetter level, BiConsumer<BlockPos, BlockState> consumer) {
        if (!active()) {
            return;
        }

        float height = WORLD_EATER_MINE_HELPER_HEIGHT.getFloatValue();
        int minY = Math.max(level.getMinY(), Mth.ceil(section.minBlockY() - 0.5f - height));
        int maxY = section.getY() == level.getMaxSectionY() ? level.getMaxY() : Mth.ceil(section.minBlockY() + 15.5f - height) - 1;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; y++) {
            for (int z = section.minBlockZ(); z <= section.maxBlockZ(); z++) {
                for (int x = section.minBlockX(); x <= section.maxBlockX(); x++) {
                    BlockState state = level.getBlockState(pos.set(x, y, z));
                    if (isSelectedBlockType(state) && !AlphaGetter.isHidden(state, pos) && shouldRender(state, pos)) {
                        consumer.accept(pos, state);
                    }
                }
            }
        }
    }

    public static boolean hasProjectionSource(ChunkAccess chunk, int sectionY) {
        if (!active()) {
            return false;
        }

        int index = chunk.getSectionIndexFromSectionY(sectionY - 1);
        return index >= 0 && chunk.getSections()[index].maybeHas(WorldEaterHelperManager::isSelectedBlockType);
    }

    public static int sliceReach() {
        return active() ? Mth.ceil(WORLD_EATER_MINE_HELPER_HEIGHT.getFloatValue()) + 2 : 0;
    }

    public static void markProjectionDirty(BlockPos pos) {
        if (!active()) {
            return;
        }

        float height = WORLD_EATER_MINE_HELPER_HEIGHT.getFloatValue();
        int minY = SectionPos.blockToSectionCoord(Mth.floor(pos.getY() - 0.5f + height));
        int maxY = SectionPos.blockToSectionCoord(Mth.floor(pos.getY() + 1.5f + height));
        for (int y = minY; y <= maxY; y++) {
            for (int z = SectionPos.blockToSectionCoord(pos.getZ() - 1); z <= SectionPos.blockToSectionCoord(pos.getZ() + 1); z++) {
                for (int x = SectionPos.blockToSectionCoord(pos.getX() - 1); x <= SectionPos.blockToSectionCoord(pos.getX() + 1); x++) {
                    Platform.markSection(x, y, z);
                }
            }
        }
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
