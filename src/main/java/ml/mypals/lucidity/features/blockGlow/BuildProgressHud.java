package ml.mypals.lucidity.features.blockGlow;

import ml.mypals.lucidity.selectiverendering.SelectiveRendering;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public final class BuildProgressHud {
	private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("boss_bar/purple_background");
	private static final Identifier PROGRESS = Identifier.withDefaultNamespace("boss_bar/purple_progress");
	private static final int WIDTH = 182;
	private static final int HEIGHT = 5;
	private static final long HOLD_MS = 1000;
	private static final long FADE_MS = 2000;

	private static long startedAt;
	private static long finishedAt;

	private BuildProgressHud() {
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!BlockGlow.showProgress()) {
			return;
		}

		long now = System.currentTimeMillis();
		int total = GlowMeshes.total();
		int processed = GlowMeshes.processed();

		if (GlowMeshes.isBuilding()) {
			if (startedAt == 0) {
				startedAt = now;
			}

			finishedAt = 0;
		}
		else if (startedAt != 0) {
			finishedAt = now;
			startedAt = 0;
		}

		float alpha = 1.0F;
		if (startedAt == 0) {
			long since = now - finishedAt;
			if (finishedAt == 0 || since > HOLD_MS + FADE_MS) {
				return;
			}

			alpha = since <= HOLD_MS ? 1.0F : 1.0F - (since - HOLD_MS) / (float) FADE_MS;
		}

		if (total <= 0) {
			return;
		}

		Font font = Minecraft.getInstance().font;
		float percent = Math.min(100.0F, processed * 100.0F / total);
		int x = graphics.guiWidth() / 2 - WIDTH / 2;
		int y = 12;

		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, WIDTH, HEIGHT, alpha);
		int filled = (int) (WIDTH * percent / 100.0F);
		if (filled > 0) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PROGRESS, WIDTH, HEIGHT, 0, 0, x, y, filled, HEIGHT, ARGB.white(alpha));
		}

		String prefix = SelectiveRendering.MOD_ID + ".glow.progress.";
		Component title = Component.translatable(prefix + "title", String.format("%.1f", percent));
		graphics.text(font, title, graphics.guiWidth() / 2 - font.width(title) / 2, y - 9, ARGB.color(alpha, 0xFFFFFF), true);

		if (startedAt != 0) {
			long elapsed = Math.max(1, now - startedAt);
			Component details = Component.translatable(prefix + "details", String.valueOf(processed), String.valueOf(total), String.valueOf(processed * 1000L / elapsed));
			graphics.text(font, details, graphics.guiWidth() / 2 - font.width(details) / 2, y + HEIGHT + 2, ARGB.color(alpha, 0xAAAAAA), true);
		}
	}
}
