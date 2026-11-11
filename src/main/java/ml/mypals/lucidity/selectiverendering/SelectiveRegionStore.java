package ml.mypals.lucidity.selectiverendering;

import ml.mypals.lucidity.selectiverendering.config.entrypoint.ModConfigScreen;
import ml.mypals.lucidity.selectiverendering.interaction.ProjectionControls;
import ml.mypals.lucidity.selectiverendering.lighting.LightSuppression;
import ml.mypals.lucidity.selectiverendering.recording.BlockChangeRecorder;
import ml.mypals.lucidity.selectiverendering.region.Area;
import ml.mypals.lucidity.selectiverendering.region.Region;
import ml.mypals.lucidity.selectiverendering.region.RegionStore;
import ml.mypals.lucidity.selectiverendering.render.hiding.HiddenSections;
import ml.mypals.lucidity.selectiverendering.render.hiding.RebuildScheduler;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

final class SelectiveRegionStore extends RegionStore {
	SelectiveRegionStore(Object lock) {
		super(lock);
	}

	@Override
	public List<Region> published() {
		return SelectiveRenderingManager.config().regions();
	}

	@Override
	public boolean isWandHeld() {
		return SelectiveRendering.isWandHeld();
	}

	@Override
	public void commit() {
		SelectiveRenderingManager.commit();
	}

	@Override
	public void commitAndRemember() {
		SelectiveRenderingManager.commitAndRemember();
	}

	@Override
	public void cornersChanged() {
		SelectiveRenderingManager.updateRegion();
		SelectiveRenderingManager.commit();
	}

	@Override
	protected void changed(List<Area> touched, List<Area> retired, boolean fullRebuild) {
		if (!SelectiveRenderingManager.getMode().usesRegion()) {
			return;
		}

		if (fullRebuild) {
			if (!retired.isEmpty()) {
				LightSuppression.retire(retired);
			}

			RebuildScheduler.rebuildChunks();
			return;
		}

		for (Area area : touched) {
			HiddenSections.mark(area.box());
		}

		if (!retired.isEmpty()) {
			LightSuppression.retire(retired);
		}

		LightSuppression.relight();
	}

	@Override
	protected boolean affectsWorld(Region old, Region updated) {
		return !old.areas().equals(updated.areas())
			|| old.options().blocks() != updated.options().blocks()
			|| !old.options().ruleSources().equals(updated.options().ruleSources())
			|| alphaCategory(old.options().alphaOverride()) != alphaCategory(updated.options().alphaOverride());
	}

	private static int alphaCategory(int override) {
		int alpha = override < 0 ? SelectiveRenderingManager.config().alpha() : override;

		if (alpha >= 255) {
			return 2;
		}

		if (alpha <= 0 && !SelectiveRenderingManager.isBuildHiddenMesh()) {
			return 0;
		}

		return 1;
	}

	@Override
	public Component modeName() {
		Component name = SelectiveRenderingManager.getMode().displayName();

		if (SelectiveRenderingManager.isInvert()) {
			name = name.copy().append(" · ").append(Component.translatable(SelectiveRendering.MOD_ID + ".hud.invert"));
		}

		return name;
	}

	@Override
	public String modeIcon() {
		return SelectiveRenderingManager.getMode().icon();
	}

	@Override
	public void cycleMode(int direction) {
		SelectiveRenderingManager.cycleMode(direction);
	}

	@Override
	public boolean toggleGlobalRule(String source) {
		if (SelectiveRenderingManager.hasRule(source)) {
			SelectiveRenderingManager.removeRule(source);
			return false;
		}

		SelectiveRenderingManager.addRule(source);
		return true;
	}

	@Override
	public boolean scrollSelected(Region selected, Direction direction, int amount) {
		ProjectionControls.scroll(selected, direction, amount);
		return true;
	}

	@Override
	public List<String> targetIcons(Region region) {
		List<String> icons = new ArrayList<>();

		if (region.options().blocks()) {
			icons.add("wand_mode_blocks");
		}

		if (region.options().entities()) {
			icons.add("wand_mode_entities");
		}

		if (region.options().particles()) {
			icons.add("wand_mode_particles");
		}

		return icons;
	}

	@Override
	public Component statusLine() {
		return BlockChangeRecorder.isRecording()
			? Component.translatable(SelectiveRendering.MOD_ID + ".hud.recording", String.valueOf(BlockChangeRecorder.count()))
			: Component.empty();
	}

	@Override
	public List<Component> extraHints() {
		String prefix = SelectiveRendering.MOD_ID + ".hint.";
		String record = ModConfigScreen.recordKeyName();
		String config = ModConfigScreen.configKeyName();
		List<Component> hints = new ArrayList<>();

		if (record != null) {
			hints.add(Component.translatable(prefix + "record", record));
		}

		if (config != null) {
			hints.add(Component.translatable(prefix + "config", config));
		}

		return hints;
	}
}
