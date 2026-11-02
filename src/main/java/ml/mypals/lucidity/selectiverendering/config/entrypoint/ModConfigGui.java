package ml.mypals.lucidity.selectiverendering.config.entrypoint;

import java.util.List;

import ml.mypals.lucidity.selectiverendering.config.*;
import ml.mypals.lucidity.selectiverendering.config.presets.PresetRowConfig;
import ml.mypals.lucidity.selectiverendering.config.presets.WidgetPresetHeader;
import ml.mypals.lucidity.selectiverendering.config.presets.WidgetPresetRow;
import ml.mypals.lucidity.selectiverendering.config.region.GuiRegionConfigs;
import ml.mypals.lucidity.selectiverendering.config.region.RegionConfigHost;
import ml.mypals.lucidity.selectiverendering.config.region.RegionRowConfig;
import ml.mypals.lucidity.selectiverendering.config.region.WidgetRegionRow;
import ml.mypals.lucidity.selectiverendering.config.suggest.SuggestingStringList;
import ml.mypals.lucidity.selectiverendering.config.suggest.WidgetSuggestingList;
import net.minecraft.client.gui.screens.Screen;

import ml.mypals.lucidity.selectiverendering.SelectiveRendering;
import ml.mypals.lucidity.selectiverendering.region.Region;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;

public final class ModConfigGui extends GuiConfigsBase implements RegionConfigHost {
	private static int scroll = -1;

	private final Screen previous;

	public ModConfigGui(Screen parent) {
		super(10, 50, SelectiveRendering.MOD_ID, parent, SelectiveRendering.MOD_ID + ".config.title");

		this.previous = parent;
		this.setParent(parent);
	}

	@Override
	public void initGui() {
		super.initGui();

		if (scroll >= 0) {
			this.getListWidget().getScrollbar().setValue(scroll);
			this.getListWidget().refreshEntries();
			scroll = -1;
		}
	}

	@Override
	public void openRegion(Region region, int index) {
		scroll = this.getListWidget().getScrollbar().getValue();
		GuiBase.openGui(new GuiRegionConfigs(new ModConfigGui(this.previous), region, index));
	}

	@Override
	public List<ConfigOptionWrapper> getConfigs() {
		return ModConfigs.buildFullConfigList();
	}

	@Override
	protected WidgetListConfigOptions createListWidget(int listX, int listY) {
		return new WidgetListConfigOptions(listX, listY,
				this.getBrowserWidth(), this.getBrowserHeight(), this.getConfigWidth(), 0.f, this.useKeybindSearch(), this) {
			@Override
			protected WidgetConfigOption createListEntryWidget(int x, int y, int listIndex, boolean isOdd, ConfigOptionWrapper entry) {
				if (entry.getType() == ConfigOptionWrapper.Type.LABEL && ModConfigs.presetsHeading().equals(entry.getLabel())) {
					return new WidgetPresetHeader(x, y, this.browserEntryWidth, this.browserEntryHeight,
							this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
				}

				if (entry.getConfig() instanceof SuggestingStringList) {
					return new WidgetSuggestingList(x, y, this.browserEntryWidth, this.browserEntryHeight,
							this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
				}

				if (entry.getConfig() instanceof RegionRowConfig) {
					return new WidgetRegionRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
							this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
				}

				if (entry.getConfig() instanceof PresetRowConfig) {
					return new WidgetPresetRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
							this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
				}

				if (entry.getConfig() instanceof ModConfigs.ModeConfig) {
					return new WidgetModeRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
							this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
				}

				return super.createListEntryWidget(x, y, listIndex, isOdd, entry);
			}

			@Override
			public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks) {
				super.drawContents(ctx, mouseX, mouseY, partialTicks);

				for (WidgetConfigOption widget : this.listWidgets) {
					if (widget instanceof WidgetModeRow row) {
						row.drawOpenDropdown(ctx, mouseX, mouseY);
					}
				}
			}
		};
	}
}
