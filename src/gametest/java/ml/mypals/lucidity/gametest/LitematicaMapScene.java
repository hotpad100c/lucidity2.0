package ml.mypals.lucidity.gametest;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.litematica.util.PositionUtils;
import ml.mypals.lucidity.features.litematicaMap.LitematicaMapBoxes;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xaero.map.WorldMapSession;
import xaero.map.MapProcessor;

import java.util.List;

final class LitematicaMapScene {
	private static final Logger LOGGER = LoggerFactory.getLogger("lucidity-gametest");
	private static SchematicPlacement placement;
	private static Box selectionBox;

	private LitematicaMapScene() {
	}

	static void setUp(BlockPos origin, BlockPos selectionCorner) {
		AreaSelection area = new AreaSelection();
		area.setName("lucidity_map_test");
		area.addSubRegionBox(new Box(BlockPos.ZERO, new BlockPos(11, 3, 7), "main"), false);
		area.addSubRegionBox(new Box(new BlockPos(14, 0, -6), new BlockPos(19, 2, 3), "annex"), false);
		area.setExplicitOrigin(BlockPos.ZERO);
		LitematicaSchematic schematic = LitematicaSchematic.createEmptySchematic(area, "lucidity");
		placement = SchematicPlacement.createFor(schematic, origin, "lucidity_map_test", true, true);
		DataManager.getSchematicPlacementManager().addSchematicPlacement(placement, false);

		AreaSelection selection = DataManager.getSelectionManager().getCurrentSelection();
		List<Box> boxes = selection == null ? List.of() : selection.getAllSubRegionBoxes();
		if (boxes.isEmpty()) {
			LOGGER.warn("[litematica_map] no current area selection box to move");
			return;
		}
		selectionBox = boxes.getFirst();
		selection.setSubRegionCornerPos(selectionBox, PositionUtils.Corner.CORNER_1, selectionCorner);
		selection.setSubRegionCornerPos(selectionBox, PositionUtils.Corner.CORNER_2, selectionCorner.offset(9, 2, 8));
	}

	static void tearDown() {
		if (placement != null) {
			DataManager.getSchematicPlacementManager().removeSchematicPlacement(placement);
			placement = null;
		}
		if (selectionBox != null) {
			selectionBox.setPos1(null);
			selectionBox.setPos2(null);
			selectionBox = null;
		}
	}

	static void openWorldMap(Minecraft mc) {
		try {
			Screen screen = (Screen) Class.forName("xaero.map.gui.GuiMap")
					.getConstructor(Screen.class, Screen.class, MapProcessor.class, Entity.class)
					.newInstance(null, null, WorldMapSession.getCurrentSession().getMapProcessor(), mc.getCameraEntity());
			Platform.setScreen(mc, screen);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	static void log(Minecraft mc, String label, boolean worldMap) {
		BlockPos player = mc.player.blockPosition();
		LOGGER.info("[litematica_map] {}: player block {} {} yaw {}", label, player.getX(), player.getZ(), mc.player.getYRot());
		for (LitematicaMapBoxes.MapBox box : LitematicaMapBoxes.collect()) {
			LOGGER.info("[litematica_map] {}: litematica box {} x {}..{} z {}..{} color #{} fill {}", label, box.name(),
					box.minX(), box.maxX(), box.minZ(), box.maxZ(), Integer.toHexString(box.color()), box.fill());
		}
		List<LitematicaMapBoxes.DrawnRect> rects = worldMap ? LitematicaMapBoxes.lastWorldMapRects : LitematicaMapBoxes.lastMinimapRects;
		if (rects.isEmpty()) {
			LOGGER.warn("[litematica_map] {}: nothing drawn", label);
		}
		for (LitematicaMapBoxes.DrawnRect rect : rects) {
			LOGGER.info("[litematica_map] {}: drawn {} ({}, {}) -> ({}, {})", label, rect.name(), rect.x1(), rect.y1(), rect.x2(), rect.y2());
		}
	}
}
