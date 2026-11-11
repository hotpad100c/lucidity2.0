package ml.mypals.lucidity.selectiverendering.render.information;

import ml.mypals.lucidity.selectiverendering.SelectiveRendering;
import ml.mypals.lucidity.selectiverendering.config.entrypoint.ModHotkeys;
import ml.mypals.lucidity.selectiverendering.interaction.OperationActions;
import ml.mypals.lucidity.selectiverendering.matchingrule.BlockListMessage;
import ml.mypals.lucidity.selectiverendering.region.Region;
import ml.mypals.lucidity.selectiverendering.region.RegionStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** 显示魔杖状态、渲染模式、带图标的操作提示及规则修改消息，整体贴在左下角。 */
public final class WandHudRenderer {
	private static final int TEXT = 0xFFFFFFFF;
	private static final int TEXT_DIM = 0xFFD0D0D0;
	private static final int HINT = 0xFFC8C8C8;
	private static final int MARGIN = 6;
	private static final int LINE_GAP = 1;

	private static final int SOURCE_SIZE = 32;
	private static final int MODE_ICON = 24;
	private static final int ICON = 12;
	private static final int ICON_GAP = 2;
	private static final int ROW = ICON;
	private static final int TARGET_ICON = 18;
	private static final int SELECTED_ROW = TARGET_ICON;

	private static final Identifier HOTKEY = texture("hotkey");
	private static final Identifier MOUSE = texture("mouse");
	private static final Identifier MOUSE_LEFT = texture("mouse_left");
	private static final Identifier MOUSE_MIDDLE = texture("mouse_middle");
	private static final Identifier MOUSE_RIGHT = texture("mouse_right");

	private static int lastHeight;

	private WandHudRenderer() {
	}

	public static int lastHeight() {
		return lastHeight;
	}

	private record Hint(List<Identifier> icons, Component text) {
		static Hint of(Component text, Identifier... icons) {
			return new Hint(List.of(icons), text);
		}
	}

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		Font font = minecraft.font;

        BlockListMessage.render(graphics, font);

		RegionStore store = RegionStore.held();
		if (store == null) {
			lastHeight = 0;
			return;
		}

		Region selected = store.selectedRegion();
		List<Component> status = statusLines(store);
		List<Hint> hints = hints(store);

		int height = MODE_ICON + LINE_GAP
			+ (selected == null ? 0 : SELECTED_ROW + LINE_GAP)
			+ status.size() * (font.lineHeight + LINE_GAP)
			+ hints.size() * ROW;
		lastHeight = height + MARGIN;

		int x = MARGIN;
		int y = graphics.guiHeight() - height - MARGIN;

		y = modeRow(graphics, font, x, y, store);

		if (selected != null) {
			y = selectedRow(graphics, font, x, y, store, selected);
		}

		for (int index = 0; index < status.size(); index++) {
			graphics.text(font, status.get(index), x, y, index == 0 ? TEXT : TEXT_DIM, true);
			y += font.lineHeight + LINE_GAP;
		}

		for (Hint hint : hints) {
			int textX = x;

			for (Identifier icon : hint.icons()) {
				icon(graphics, icon, textX, y, ICON);
				textX += ICON + ICON_GAP;
			}

			graphics.text(font, hint.text(), textX + 2, y + (ICON - font.lineHeight) / 2 + 1, HINT, true);
			y += ROW;
		}
	}

	private static int modeRow(GuiGraphicsExtractor graphics, Font font, int x, int y, RegionStore store) {
		icon(graphics, texture("rendering_mode/" + store.modeIcon()), x, y, MODE_ICON);
		graphics.text(font, store.modeName(), x + MODE_ICON + 4, y + (MODE_ICON - font.lineHeight) / 2, TEXT, true);

		return y + MODE_ICON + LINE_GAP;
	}

	private static int selectedRow(GuiGraphicsExtractor graphics, Font font, int x, int y, RegionStore store, Region region) {
		int swatchTop = y + (SELECTED_ROW - 10) / 2;
		graphics.fill(x, swatchTop, x + 10, swatchTop + 10, 0xFF000000 | region.color());

		Component label = Component.translatable(
			SelectiveRendering.MOD_ID + ".hud.region_selected",
			String.valueOf(store.published().indexOf(region) + 1),
			String.valueOf(region.areas().size())
		);

		int textX = x + 14;
		graphics.text(font, label, textX, y + (SELECTED_ROW - font.lineHeight) / 2, TEXT, true);

		int iconX = textX + font.width(label) + 6;
		int iconY = y + (SELECTED_ROW - TARGET_ICON) / 2;

		for (String target : store.targetIcons(region)) {
			icon(graphics, texture("rendering_mode/" + target), iconX, iconY, TARGET_ICON);
			iconX += TARGET_ICON + ICON_GAP;
		}

		return y + SELECTED_ROW + LINE_GAP;
	}

	private static List<Component> statusLines(RegionStore store) {
		String prefix = SelectiveRendering.MOD_ID + ".hud.";

		List<Component> lines = new ArrayList<>();
		lines.add(regionLine(store, prefix));

		Component status = store.statusLine();
		if (status != null) {
			lines.add(status);
		}

		return lines;
	}

	private static Component regionLine(RegionStore store, String prefix) {
		BlockPos first = store.editor.getCorner(0);
		BlockPos second = store.editor.getCorner(1);

		if (first == null && second == null) {
			return Component.translatable(prefix + "region.empty");
		}

		return Component.translatable(prefix + "region", corner(first), corner(second));
	}

	private static String corner(BlockPos pos) {
		return pos == null ? "?" : pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
	}

	private static List<Hint> hints(RegionStore store) {
		String prefix = SelectiveRendering.MOD_ID + ".hint.";
		List<Hint> hints = new ArrayList<>();

		String region = ModHotkeys.regionKeyName();
		String operation = ModHotkeys.operationKeyName();

		if (ModHotkeys.regionHeld()) {
			hints.add(Hint.of(Component.translatable(prefix + "region"), HOTKEY, MOUSE_LEFT));
			hints.add(Hint.of(Component.translatable(prefix + "clip"), HOTKEY, MOUSE_RIGHT));
			hints.add(Hint.of(Component.translatable(prefix + "mode"), HOTKEY, MOUSE));
			return hints;
		}

		if (ModHotkeys.operationHeld()) {
			String scope = OperationActions.scope(store, store.selectedRegion());
			hints.add(Hint.of(Component.translatable(prefix + "operation_left", scope), HOTKEY, MOUSE_LEFT));
			hints.add(Hint.of(Component.translatable(prefix + "operation_right", scope), HOTKEY, MOUSE_RIGHT));
			hints.add(Hint.of(Component.translatable(prefix + "select_corner"), MOUSE_MIDDLE));
			hints.add(Hint.of(Component.translatable(prefix + "move_corner"), HOTKEY, MOUSE));
			return hints;
		}

		hints.add(Hint.of(Component.translatable(prefix + "corner1"), MOUSE_LEFT));
		hints.add(Hint.of(Component.translatable(prefix + "corner2"), MOUSE_RIGHT));
		hints.add(Hint.of(Component.translatable(prefix + "select_corner"), MOUSE_MIDDLE));
		hints.add(Hint.of(Component.translatable(prefix + "region_key", region), HOTKEY));
		hints.add(Hint.of(Component.translatable(prefix + "operation_key", operation), HOTKEY));

		for (Component extra : store.extraHints()) {
			hints.add(Hint.of(extra, HOTKEY));
		}

		return hints;
	}

	/** 32×32 的贴图缩放到 size 画出。 */
	private static void icon(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int size) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, size, size, SOURCE_SIZE, SOURCE_SIZE, SOURCE_SIZE, SOURCE_SIZE);
	}

	private static Identifier texture(String name) {
		return Identifier.fromNamespaceAndPath(SelectiveRendering.MOD_ID, "textures/gui/" + name + ".png");
	}
}
