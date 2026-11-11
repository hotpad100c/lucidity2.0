package ml.mypals.lucidity.selectiverendering.region;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 一套选区和它的魔杖选择状态。选择性渲染和方块发光各有一套，编辑、撤销、魔杖、线框、HUD 和选区设置界面共用。
 * regions 和角点只在持有 lock 时改，改完调用 commit 发布快照。
 */
public abstract class RegionStore {
	private static final List<RegionStore> STORES = new CopyOnWriteArrayList<>();

	public final Object lock;
	public final List<Region> regions = new ArrayList<>();
	public volatile BlockPos corner1;
	public volatile BlockPos corner2;
	public volatile int selectedCorner = -1;
	public volatile UUID selectedRegionId;

	public final RegionEditor editor = new RegionEditor(this);
	public final RegionHistory history = new RegionHistory(this);

	protected RegionStore(Object lock) {
		this.lock = lock;
	}

	public static void register(RegionStore store) {
		STORES.add(store);
	}

	/** 手里魔杖对应的那套选区；两套魔杖相同时先注册的优先。 */
	@Nullable
	public static RegionStore held() {
		for (RegionStore store : STORES) {
			if (store.isWandHeld()) {
				return store;
			}
		}

		return null;
	}

	public abstract List<Region> published();

	public abstract boolean isWandHeld();

	/** 调用方须持有 lock。 */
	public abstract void commit();

	/** 调用方须持有 lock。 */
	public void commitAndRemember() {
		commit();
		history.record();
	}

	/** 角点变化后调用；调用方须持有 lock。 */
	public void cornersChanged() {
		commit();
	}

	protected abstract void changed(List<Area> touched, List<Area> retired, boolean fullRebuild);

	protected boolean affectsWorld(Region old, Region updated) {
		return !old.areas().equals(updated.areas()) || !old.options().ruleSources().equals(updated.options().ruleSources());
	}

	public Region newRegion(List<Area> areas) {
		return Region.create(areas);
	}

	public abstract Component modeName();

	public abstract String modeIcon();

	public abstract void cycleMode(int direction);

	public abstract boolean toggleGlobalRule(String source);

	public boolean hasEntityLists() {
		return true;
	}

	/** 有选中选区时滚轮的专属操作（选择性渲染：移动投影）；返回是否处理了。 */
	public boolean scrollSelected(Region selected, net.minecraft.core.Direction direction, int amount) {
		return false;
	}

	public List<String> targetIcons(Region region) {
		return List.of();
	}

	@Nullable
	public Component statusLine() {
		return null;
	}

	public List<Component> extraHints() {
		return List.of();
	}

	@Nullable
	public Region selectedRegion() {
		UUID id = selectedRegionId;

		if (id != null) {
			for (Region region : published()) {
				if (region.id().equals(id)) {
					return region;
				}
			}
		}

		return null;
	}

	@Nullable
	public Region find(UUID id) {
		for (Region region : published()) {
			if (region.id().equals(id)) {
				return region;
			}
		}

		return null;
	}

	@Nullable
	public AABB selectionBox() {
		Area selection = editor.selection();
		return selection == null ? null : selection.box();
	}
}
