package ml.mypals.lucidity.selectiverendering.config.region;

import ml.mypals.lucidity.selectiverendering.region.Region;

/** 任何能展示选区列表的配置界面（独立窗口或嵌入 Lucidity 的标签页）都实现这个，供 WidgetRegionRow 打开单个选区的编辑界面。 */
public interface RegionConfigHost {
	void openRegion(Region region, int index);
}
