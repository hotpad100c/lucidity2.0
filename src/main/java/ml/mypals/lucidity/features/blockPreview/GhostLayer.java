package ml.mypals.lucidity.features.blockPreview;

import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigColor;
import ml.mypals.lucidity.selectiverendering.render.hiding.RetainedTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.UUID;

final class GhostLayer {
	private final UUID id = UUID.randomUUID();
	private final ConfigColor color;
	private final ConfigBoolean seeThrough;
	private final boolean fluidsOnly;
	private Map<BlockPos, BlockState> shown = Map.of();
	private Level shownLevel;
	private int shownTint;
	private boolean shownSeeThrough;
	private boolean visible;

	GhostLayer(ConfigColor color, ConfigBoolean seeThrough, boolean fluidsOnly) {
		this.color = color;
		this.seeThrough = seeThrough;
		this.fluidsOnly = fluidsOnly;
	}

	void show(Level level, Map<BlockPos, BlockState> states) {
		if (states.isEmpty()) {
			hide();
			return;
		}

		int tint = color.getIntegerValue() & 0xFFFFFF;
		boolean through = seeThrough.getBooleanValue();
		if (visible && level == shownLevel && tint == shownTint && through == shownSeeThrough && states.equals(shown)) {
			return;
		}

		List<RetainedTerrain.External> externals = GhostBaker.bake(level, states, fluidsOnly, tint, id);
		RetainedTerrain.putExternal(id, externals, this::alpha, through);
		shown = Map.copyOf(states);
		shownLevel = level;
		shownTint = tint;
		shownSeeThrough = through;
		visible = true;
	}

	void hide() {
		if (visible) {
			RetainedTerrain.removeExternal(id);
			visible = false;
			shown = Map.of();
			shownLevel = null;
		}
	}

	boolean visible() {
		return visible;
	}

	Map<BlockPos, BlockState> shown() {
		return shown;
	}

	private int alpha() {
		return color.getIntegerValue() >>> 24;
	}
}
