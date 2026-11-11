package ml.mypals.lucidity.features.litematicaMap;

import com.mojang.blaze3d.vertex.VertexConsumer;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.malilib.util.data.Color4f;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs.Generic;
import ml.mypals.lucidity.config.VisualizerColors;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class LitematicaMapBoxes {
    public record MapBox(String name, int minX, int minZ, int maxX, int maxZ, int color, boolean fill) {
    }

    public record DrawnRect(String name, float x1, float y1, float x2, float y2) {
    }

    public static volatile List<DrawnRect> lastMinimapRects = List.of();
    public static volatile List<DrawnRect> lastWorldMapRects = List.of();

    private LitematicaMapBoxes() {
    }

    public static boolean isCurrentDimension(ResourceKey<Level> mapDimension) {
        Minecraft mc = Minecraft.getInstance();
        return FeatureToggle.LITEMATICA_MAP_BOXES.getBooleanValue() && mc.level != null && mc.level.dimension().equals(mapDimension);
    }

    public static List<MapBox> collect() {
        List<MapBox> boxes = new ArrayList<>();
        boolean fill = Generic.LITEMATICA_MAP_FILL.getBooleanValue();
        boolean subRegions = Generic.LITEMATICA_MAP_SUB_REGION_BOXES.getBooleanValue();
        boolean enclosing = Generic.LITEMATICA_MAP_ENCLOSING_BOXES.getBooleanValue();
        if (subRegions || enclosing) {
            for (SchematicPlacement placement : DataManager.getSchematicPlacementManager().getAllSchematicsPlacements()) {
                if (!placement.isEnabled()) continue;
                int color = placementColor(placement);
                Collection<Box> regions = subRegions
                        ? placement.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED).values()
                        : List.of();
                for (Box region : regions) add(boxes, placement.getName() + "/" + region.getName(), region, color, fill);
                if (enclosing && regions.size() != 1) {
                    add(boxes, placement.getName(), placement.getEclosingBox(), color, fill && regions.isEmpty());
                }
            }
        }
        if (Generic.LITEMATICA_MAP_SELECTION_BOXES.getBooleanValue()) {
            AreaSelection selection = DataManager.getSelectionManager().getCurrentSelection();
            if (selection != null) {
                int color = VisualizerColors.LITEMATICA_MAP_SELECTION_COLOR.getIntegerValue();
                for (Box box : selection.getAllSubRegionBoxes()) add(boxes, "selection/" + box.getName(), box, color, fill);
            }
        }
        return boxes;
    }

    public static List<DrawnRect> draw(Matrix4f pose, VertexConsumer buffer, double originX, double originZ, double pixelsPerBlock) {
        return draw(pose, buffer, originX, originZ, pixelsPerBlock, Generic.LITEMATICA_MAP_LINE_WIDTH.getIntegerValue());
    }

    public static List<DrawnRect> draw(Matrix4f pose, VertexConsumer buffer, double originX, double originZ, double pixelsPerBlock, double lineWidthPixels) {
        List<MapBox> boxes = collect();
        if (boxes.isEmpty()) return List.of();
        float fillAlpha = Generic.LITEMATICA_MAP_FILL_ALPHA.getFloatValue();
        float thickness = (float) (lineWidthPixels / pixelsPerBlock);
        List<DrawnRect> drawn = new ArrayList<>(boxes.size());
        for (MapBox box : boxes) {
            float x1 = (float) (box.minX() - originX);
            float z1 = (float) (box.minZ() - originZ);
            float x2 = (float) (box.maxX() - originX);
            float z2 = (float) (box.maxZ() - originZ);
            if (box.fill()) {
                int alpha = Math.round((box.color() >>> 24) * fillAlpha);
                quad(pose, buffer, x1, z1, x2, z2, alpha << 24 | box.color() & 0xFFFFFF);
            }
            float tx = Math.min(thickness, (x2 - x1) / 2);
            float tz = Math.min(thickness, (z2 - z1) / 2);
            quad(pose, buffer, x1, z1, x2, z1 + tz, box.color());
            quad(pose, buffer, x1, z2 - tz, x2, z2, box.color());
            quad(pose, buffer, x1, z1 + tz, x1 + tx, z2 - tz, box.color());
            quad(pose, buffer, x2 - tx, z1 + tz, x2, z2 - tz, box.color());
            drawn.add(new DrawnRect(box.name(), x1, z1, x2, z2));
        }
        return drawn;
    }

    private static int placementColor(SchematicPlacement placement) {
        if (!Generic.LITEMATICA_MAP_USE_PLACEMENT_COLOR.getBooleanValue()) {
            return VisualizerColors.LITEMATICA_MAP_PLACEMENT_COLOR.getIntegerValue();
        }
        Color4f color = placement.getBoxesBBColor();
        return 0xFF000000 | channel(color.r) << 16 | channel(color.g) << 8 | channel(color.b);
    }

    private static int channel(float value) {
        return Math.clamp(Math.round(value * 255), 0, 255);
    }

    private static void add(List<MapBox> boxes, String name, Box box, int color, boolean fill) {
        if (box == null || box.getPos1() == null || box.getPos2() == null) return;
        int minX = Math.min(box.getPos1().getX(), box.getPos2().getX());
        int minZ = Math.min(box.getPos1().getZ(), box.getPos2().getZ());
        int maxX = Math.max(box.getPos1().getX(), box.getPos2().getX()) + 1;
        int maxZ = Math.max(box.getPos1().getZ(), box.getPos2().getZ()) + 1;
        boxes.add(new MapBox(name, minX, minZ, maxX, maxZ, color, fill));
    }

    private static void quad(Matrix4f pose, VertexConsumer buffer, float x1, float y1, float x2, float y2, int argb) {
        buffer.addVertex(pose, x1, y2, 0).setColor(argb);
        buffer.addVertex(pose, x2, y2, 0).setColor(argb);
        buffer.addVertex(pose, x2, y1, 0).setColor(argb);
        buffer.addVertex(pose, x1, y1, 0).setColor(argb);
    }
}
