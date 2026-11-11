package ml.mypals.lucidity.features.blockGlow.flashback;

import com.moulberry.flashback.editor.ui.ReplayUI;
import com.moulberry.flashback.keyframe.KeyframeRegistry;
import com.moulberry.flashback.keyframe.KeyframeType;
import com.moulberry.flashback.keyframe.change.KeyframeChange;
import com.moulberry.flashback.keyframe.handler.KeyframeHandler;
import com.moulberry.flashback.keyframe.handler.MinecraftKeyframeHandler;
import imgui.moulberry90.ImGui;
import ml.mypals.lucidity.features.blockGlow.BlockGlow;
import ml.mypals.lucidity.features.blockGlow.GlowColorOverrides;
import ml.mypals.lucidity.selectiverendering.region.Region;
import net.minecraft.client.resources.language.I18n;

import java.util.List;

public class GlowKeyframeType implements KeyframeType<GlowKeyframe> {
	/** 沿用 GlowMyBlocks 的 id，旧回放里的关键帧照样能读。 */
	public static final String ID = "glowmyblocks_area_color";
	public static final GlowKeyframeType INSTANCE = new GlowKeyframeType();

	private GlowKeyframeType() {
	}

	public static void register() {
		KeyframeRegistry.register(INSTANCE);
	}

	@Override
	public Class<? extends KeyframeChange> keyframeChangeType() {
		return GlowKeyframeChange.class;
	}

	@Override
	public boolean allowApplyingDuplicateKeyframeChanges() {
		return true;
	}

	@Override
	public boolean supportsHandler(KeyframeHandler keyframeHandler) {
		return keyframeHandler instanceof MinecraftKeyframeHandler;
	}

	@Override
	public String icon() {
		return "G";
	}

	@Override
	public String name() {
		return I18n.get("selective_rendering.glow.flashback.keyframe");
	}

	@Override
	public String id() {
		return ID;
	}

	@Override
	public GlowKeyframe createDirect() {
		List<Region> regions = BlockGlow.STORE.published();
		if (regions.isEmpty()) {
			return new GlowKeyframe("", 255.0F, 255.0F, 255.0F, 255.0F);
		}

		Region first = regions.getFirst();
		int color = GlowColorOverrides.colorOf(first);
		return new GlowKeyframe(GlowColorOverrides.keyOf(first), (color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, 255.0F);
	}

	@Override
	public KeyframeCreatePopup<GlowKeyframe> createPopup() {
		List<Region> regions = BlockGlow.STORE.published();
		String[] key = {regions.isEmpty() ? "" : GlowColorOverrides.keyOf(regions.getFirst())};
		int seed = regions.isEmpty() ? 0xFFFFFF : GlowColorOverrides.colorOf(regions.getFirst());
		float[] rgba = {((seed >> 16) & 0xFF) / 255.0F, ((seed >> 8) & 0xFF) / 255.0F, (seed & 0xFF) / 255.0F, 1.0F};

		return () -> {
			String picked = GlowKeyframe.renderRegionSelector(key[0]);
			if (picked != null) {
				key[0] = picked;
			}

			ImGui.setNextItemWidth(200);
			ImGui.colorEdit4(I18n.get("selective_rendering.glow.flashback.color"), rgba);

			if (ImGui.button(I18n.get("flashback.add")) || ReplayUI.consumeConfirm()) {
				return new GlowKeyframe(key[0], rgba[0] * 255.0F, rgba[1] * 255.0F, rgba[2] * 255.0F, rgba[3] * 255.0F);
			}

			ImGui.sameLine();
			if (ImGui.button(I18n.get("gui.cancel")) || ReplayUI.consumeCancel()) {
				ImGui.closeCurrentPopup();
			}

			return null;
		};
	}
}
