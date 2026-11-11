package ml.mypals.lucidity.features.specialStructureDisplays;

import ml.mypals.lucidity.features.specialStructureDisplays.TreeGrowthSpaceCalculator.Prediction;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.TREE_GROWTH_SPACE_VISUALIZE;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.TREE_GROWTH_SPACE_RANGE;
import static ml.mypals.lucidity.config.VisualizerColors.TREE_GROWTH_BLOCKER_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.TREE_GROWTH_SPACE_COLOR;
import static ml.mypals.lucidity.utils.LucidityColorHelper.c4f2C;

public class TreeGrowthSpaceManager {
    private static final String ROOT = "tree_growth_space/";
    private static final int SCAN_INTERVAL = 10;
    private static final Map<BlockPos, Prediction> SHOWN = new HashMap<>();
    private static ClientLevel lastLevel;
    private static int ticks;
    private static Color lastSpaceColor;
    private static Color lastBlockerColor;

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (!TREE_GROWTH_SPACE_VISUALIZE.getBooleanValue() || level == null || mc.player == null) {
            clear();
            lastLevel = null;
            return;
        }
        if (level != lastLevel) {
            clear();
            lastLevel = level;
            ticks = 0;
        }
        if (ticks++ % SCAN_INTERVAL != 0) {
            return;
        }

        Color spaceColor = c4f2C(TREE_GROWTH_SPACE_COLOR.getColor());
        Color blockerColor = c4f2C(TREE_GROWTH_BLOCKER_COLOR.getColor());
        if (!spaceColor.equals(lastSpaceColor) || !blockerColor.equals(lastBlockerColor)) {
            clear();
            lastSpaceColor = spaceColor;
            lastBlockerColor = blockerColor;
        }

        FeatureSimulator.startScan();
        Map<BlockPos, Prediction> found = new HashMap<>();
        for (BlockPos pos : findGrowables(level, mc.player.blockPosition(), TREE_GROWTH_SPACE_RANGE.getIntegerValue())) {
            Prediction prediction = TreeGrowthSpaceCalculator.predict(level, pos, level.getBlockState(pos));
            if (prediction != null) {
                found.putIfAbsent(prediction.origin(), prediction);
            }
        }

        SHOWN.entrySet().removeIf(entry -> {
            if (!entry.getValue().equals(found.get(entry.getKey()))) {
                ShapeManagers.removeShapes(id(entry.getKey(), ""));
                return true;
            }
            return false;
        });
        found.forEach((origin, prediction) -> {
            if (!SHOWN.containsKey(origin)) {
                show(prediction, spaceColor, blockerColor);
                SHOWN.put(origin, prediction);
            }
        });
    }

    public static Map<BlockPos, Prediction> shown() {
        return Map.copyOf(SHOWN);
    }

    private static void clear() {
        FeatureSimulator.clearCache();
        if (!SHOWN.isEmpty()) {
            ShapeManagers.removeShapes(Identifier.fromNamespaceAndPath(MOD_ID, ROOT));
            SHOWN.clear();
        }
    }

    private static List<BlockPos> findGrowables(ClientLevel level, BlockPos center, int range) {
        List<BlockPos> result = new ArrayList<>();
        int minX = center.getX() - range, maxX = center.getX() + range;
        int minY = Math.max(level.getMinY(), center.getY() - range), maxY = Math.min(level.getMaxY(), center.getY() + range);
        int minZ = center.getZ() - range, maxZ = center.getZ() + range;
        for (int cx = SectionPos.blockToSectionCoord(minX); cx <= SectionPos.blockToSectionCoord(maxX); cx++) {
            for (int cz = SectionPos.blockToSectionCoord(minZ); cz <= SectionPos.blockToSectionCoord(maxZ); cz++) {
                LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, false);
                if (chunk == null) {
                    continue;
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int sy = SectionPos.blockToSectionCoord(minY); sy <= SectionPos.blockToSectionCoord(maxY); sy++) {
                    int index = level.getSectionIndexFromSectionY(sy);
                    if (index < 0 || index >= sections.length) {
                        continue;
                    }
                    LevelChunkSection section = sections[index];
                    if (section.hasOnlyAir() || !section.maybeHas(TreeGrowthSpaceCalculator::isGrowable)) {
                        continue;
                    }
                    int baseX = SectionPos.sectionToBlockCoord(cx), baseY = SectionPos.sectionToBlockCoord(sy), baseZ = SectionPos.sectionToBlockCoord(cz);
                    for (int x = Math.max(minX, baseX); x <= Math.min(maxX, baseX + 15); x++) {
                        for (int y = Math.max(minY, baseY); y <= Math.min(maxY, baseY + 15); y++) {
                            for (int z = Math.max(minZ, baseZ); z <= Math.min(maxZ, baseZ + 15); z++) {
                                if (TreeGrowthSpaceCalculator.isGrowable(section.getBlockState(x & 15, y & 15, z & 15))) {
                                    result.add(new BlockPos(x, y, z));
                                }
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    private static void show(Prediction prediction, Color spaceColor, Color blockerColor) {
        BlockPos origin = prediction.origin();
        for (int i = 0; i < prediction.space().size(); i++) {
            AABB box = prediction.space().get(i);
            ShapeManagers.addShape(id(origin, "space_" + i), ShapeGenerator.generateBoxFace()
                    .aabb(box.getMinPosition(), box.getMaxPosition())
                    .color(spaceColor)
                    .seeThrough(false)
                    .build(Shape.RenderingType.BATCH));
        }
        Color canopyColor = new Color(spaceColor.getRed(), spaceColor.getGreen(), spaceColor.getBlue(), Math.max(16, spaceColor.getAlpha() / 2));
        for (int i = 0; i < prediction.canopy().size(); i++) {
            AABB box = prediction.canopy().get(i);
            ShapeManagers.addShape(id(origin, "canopy_" + i), ShapeGenerator.generateBoxFace()
                    .aabb(box.getMinPosition(), box.getMaxPosition())
                    .color(canopyColor)
                    .seeThrough(false)
                    .build(Shape.RenderingType.BATCH));
        }
        for (int i = 0; i < prediction.blockers().size(); i++) {
            AABB box = new AABB(prediction.blockers().get(i)).inflate(0.01);
            ShapeManagers.addShape(id(origin, "blocker_" + i), ShapeGenerator.generateBoxFace()
                    .aabb(box.getMinPosition(), box.getMaxPosition())
                    .color(blockerColor)
                    .seeThrough(true)
                    .build(Shape.RenderingType.BATCH));
        }

        List<String> lines = new ArrayList<>();
        List<Color> colors = new ArrayList<>();
        lines.add(prediction.treeName() + (prediction.mega() ? " 2x2" : "")
                + (prediction.maxHeight() > 0 ? " h" + prediction.minHeight() + "-" + prediction.maxHeight() : ""));
        colors.add(Color.WHITE);
        if (prediction.maxHeight() > 0) {
            lines.add(String.format(Locale.ROOT, "%.1f%%", prediction.chance() * 100));
            colors.add(prediction.chance() >= 0.9999 ? Color.GREEN : prediction.chance() <= 0 ? Color.RED : Color.YELLOW);
        }
        if (prediction.problem() != null) {
            lines.add(prediction.problem());
            colors.add(Color.RED);
        }
        double center = prediction.mega() ? 1 : 0.5;
        ShapeManagers.addShape(id(origin, "label"), ShapeGenerator.generateText()
                .texts(lines)
                .textColors(colors)
                .pos(new Vec3(origin.getX() + center, origin.getY() + 1.5, origin.getZ() + center))
                .seeThrough(true)
                .shadow(true)
                .outline(false)
                .billBoardMode(TextShape.BillBoardMode.ALL)
                .build());
    }

    private static Identifier id(BlockPos origin, String suffix) {
        return Identifier.fromNamespaceAndPath(MOD_ID, ROOT + origin.getX() + "_" + origin.getY() + "_" + origin.getZ() + "/" + suffix);
    }
}
