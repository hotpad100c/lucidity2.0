package ml.mypals.lucidity.selectiverendering.config.region;

import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;

import java.util.List;

@FunctionalInterface
public interface RegionSettings {
	List<ConfigOptionWrapper> rows(RegionHandle handle);
}
