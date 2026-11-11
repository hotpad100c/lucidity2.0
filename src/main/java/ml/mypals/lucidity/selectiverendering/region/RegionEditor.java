package ml.mypals.lucidity.selectiverendering.region;

import ml.mypals.lucidity.selectiverendering.util.Log;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 编辑一套选区的双角点、选区和选区里的范围，由 store 负责发布、保存和刷新世界。 */
public final class RegionEditor {
	private static final int MAX_SUBTRACT_FRAGMENTS = 4096;

	private final RegionStore store;

	RegionEditor(RegionStore store) {
		this.store = store;
	}

	/** 射线命中的范围，以及它所属的选区。 */
	public record Hit(Region region, Area area) {
	}

	public BlockPos getCorner(int index) {
		return index == 0 ? store.corner1 : store.corner2;
	}

	public void setCorner(int index, BlockPos pos) {
		synchronized (store.lock) {
			if (index == 0) {
				store.corner1 = pos.immutable();
			}
			else {
				store.corner2 = pos.immutable();
			}

			store.selectedCorner = index;
			store.cornersChanged();
		}
	}

	public void clearCorners() {
		synchronized (store.lock) {
			store.corner1 = null;
			store.corner2 = null;
			store.selectedCorner = -1;
			store.cornersChanged();
		}
	}

	public boolean isCornerSelected(int index) {
		return store.selectedCorner == index;
	}

	/** 中键：对着角点选角点，对着选区选选区，对着空气清空选择。 */
	public void selectAlongRay(Vec3 start, Vec3 end) {
		synchronized (store.lock) {
			int corner = closestCorner(start, end);
			if (corner >= 0) {
				store.selectedCorner = corner;
				return;
			}

			Hit hit = pickArea(start, end);
			if (hit != null) {
				store.selectedRegionId = hit.region().id();
				return;
			}

			store.selectedCorner = -1;
			store.selectedRegionId = null;
		}
	}

	private int closestCorner(Vec3 start, Vec3 end) {
		int closest = -1;
		double closestDistance = Double.MAX_VALUE;

		for (int index = 0; index < 2; index++) {
			BlockPos pos = getCorner(index);
			if (pos == null) {
				continue;
			}

			Optional<Vec3> hit = cornerBox(pos).clip(start, end);
			if (hit.isEmpty()) {
				continue;
			}

			double distance = start.distanceToSqr(hit.get());
			if (distance < closestDistance) {
				closestDistance = distance;
				closest = index;
			}
		}

		return closest;
	}

	private AABB cornerBox(BlockPos pos) {
		return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0);
	}

	/** 沿指定方向移动当前选中的角点。 */
	public void moveSelectedCorner(Direction direction, int amount) {
		synchronized (store.lock) {
			int index = store.selectedCorner;
			if (index < 0) {
				return;
			}

			BlockPos pos = index == 0 ? store.corner1 : store.corner2;
			if (pos == null) {
				return;
			}

			BlockPos moved = pos.relative(direction, amount).immutable();
			if (index == 0) {
				store.corner1 = moved;
			}
			else {
				store.corner2 = moved;
			}

			store.cornersChanged();
		}
	}

	@Nullable
	public Area selection() {
		BlockPos first = store.corner1;
		BlockPos second = store.corner2;

		return first == null || second == null ? null : Area.of(first, second);
	}

	public void addAreaFromSelection() {
		Area selection = selection();
		if (selection != null) {
			addAreas(List.of(selection));
		}
	}

	/** 有选中的选区就并入它，否则建一个新选区。返回新增的范围数。 */
	public int addAreas(List<Area> areas) {
		List<Area> added = new ArrayList<>();

		synchronized (store.lock) {
			Region selected = store.selectedRegion();
			List<Area> existing = selected == null ? List.of() : selected.areas();

			for (Area area : areas) {
				if (!existing.contains(area) && !added.contains(area)) {
					added.add(area);
				}
			}

			if (added.isEmpty()) {
				return 0;
			}

			if (selected == null) {
				store.regions.add(store.newRegion(added));
			}
			else {
				List<Area> merged = new ArrayList<>(existing);
				merged.addAll(added);
				store.regions.set(store.regions.indexOf(selected), selected.withAreas(merged));
			}

			store.commitAndRemember();
		}

		Log.debug("[state] {} area(s) added", added.size());
		changed(added, List.of(), false);
		return added.size();
	}

	/** 用 updated 替换 old（按 id 定位）；范围、方块开关或本地方块名单变了才会重建并重算光照。 */
	public boolean updateRegion(Region old, Region updated) {
		synchronized (store.lock) {
			int index = store.regions.indexOf(old);
			if (index < 0) {
				return false;
			}

			store.regions.set(index, updated);
			store.commitAndRemember();
		}

		if (store.affectsWorld(old, updated)) {
			List<Area> touched = new ArrayList<>(old.areas());
			touched.addAll(updated.areas());
			changed(touched, old.areas(), false);
		}

		return true;
	}

	/** 把选区的投影位移改变 (dx, dy, dz)，返回改变后的位移（x, y, z）；选区已不存在时返回 null。 */
	@Nullable
	public int[] moveProjection(Region region, int dx, int dy, int dz) {
		Region current = latest(region);
		if (current == null) {
			return null;
		}

		RegionOptions options = current.options();
		int x = options.offsetX() + dx;
		int y = options.offsetY() + dy;
		int z = options.offsetZ() + dz;

		updateRegion(current, current.withOptions(options.withOffset(x, y, z)));

		// 第一次出现位移时，区块编译才开始为它收集四边形，范围内的区段要重建一次。
		if (!options.hasOffset()) {
			changed(current.areas(), List.of(), false);
		}

		return new int[]{x, y, z};
	}

	public void resetProjection(Region region) {
		Region current = latest(region);
		if (current != null && current.options().hasOffset()) {
			updateRegion(current, current.withOptions(current.options().withOffset(0, 0, 0)));
		}
	}

	@Nullable
	private Region latest(Region region) {
		synchronized (store.lock) {
			for (Region candidate : store.regions) {
				if (candidate.equals(region)) {
					return candidate;
				}
			}
		}

		return null;
	}

	/** 增删选区本地方块名单里的一项，返回是否是加入。 */
	public boolean toggleLocalRule(Region region, String source) {
		return toggleLocal(region, source, RegionOptions::ruleSources, RegionOptions::withRuleSources);
	}

	/** 增删选区本地实体名单里的一项，返回是否是加入。 */
	public boolean toggleLocalEntityType(Region region, String source) {
		return toggleLocal(region, source, RegionOptions::entityTypes, RegionOptions::withEntityTypes);
	}

	private boolean toggleLocal(
		Region region,
		String source,
		java.util.function.Function<RegionOptions, List<String>> read,
		java.util.function.BiFunction<RegionOptions, List<String>, RegionOptions> write
	) {
		Region current = null;
		List<String> entries;
		boolean removed;

		synchronized (store.lock) {
			for (Region candidate : store.regions) {
				if (candidate.equals(region)) {
					current = candidate;
					break;
				}
			}

			if (current == null) {
				return false;
			}

			entries = new ArrayList<>(read.apply(current.options()));
			removed = entries.removeIf(entry -> entry.equalsIgnoreCase(source));

			if (!removed) {
				entries.add(source);
			}
		}

		updateRegion(current, current.withOptions(write.apply(current.options(), entries)));
		return !removed;
	}

	/** 把一个范围从选区里独立出去，成为新的选区，保留原选区的设置。只剩一个范围时不能独立。 */
	public boolean detachArea(Region region, Area area) {
		synchronized (store.lock) {
			int index = store.regions.indexOf(region);
			if (index < 0 || region.areas().size() < 2 || !region.areas().contains(area)) {
				return false;
			}

			List<Area> rest = new ArrayList<>(region.areas());
			rest.remove(area);

			Region detached = new Region(java.util.UUID.randomUUID(), Region.randomColor(), List.of(area), region.options());

			store.regions.set(index, region.withAreas(rest));
			store.regions.add(index + 1, detached);
			store.commitAndRemember();
		}

		return true;
	}

	/**
	 * 把 source 的所有范围并入 target，设置以 target 为准，名单取并集；source 随即消失。
	 */
	public void mergeRegion(Region source, Region target) {
		if (source.equals(target)) {
			return;
		}

		synchronized (store.lock) {
			int sourceIndex = store.regions.indexOf(source);
			int targetIndex = store.regions.indexOf(target);
			if (sourceIndex < 0 || targetIndex < 0) {
				return;
			}

			store.regions.set(targetIndex, Region.merge(target, source));
			store.regions.remove(source);

			if (source.id().equals(store.selectedRegionId)) {
				store.selectedRegionId = target.id();
			}

			store.commitAndRemember();
		}

		changed(source.areas(), source.areas(), false);
	}

	/**
	 * 删除指定选区并保存、重建及还原光照。
	 */
	public void removeRegions(List<Region> targets) {
		List<Area> dropped = new ArrayList<>();

		synchronized (store.lock) {
			boolean any = false;

			for (Region region : targets) {
				if (store.regions.remove(region)) {
					dropped.addAll(region.areas());
					any = true;
				}
			}

			if (!any) {
				return;
			}

			dropSelectionIfGone();
			store.commitAndRemember();
		}

		Log.debug("[state] {} area(s) removed with their regions", dropped.size());
		changed(dropped, dropped, false);
	}

	/** 返回射线命中的最近范围，未命中时返回 null。 */
	@Nullable
	public Hit pickArea(Vec3 start, Vec3 end) {
		synchronized (store.lock) {
			Hit closest = null;
			double closestDistance = Double.MAX_VALUE;

			for (Region region : store.regions) {
				for (Area area : region.areas()) {
					Optional<Vec3> hit = area.box().clip(start, end);
					if (hit.isEmpty()) {
						continue;
					}

					double distance = start.distanceToSqr(hit.get());
					if (distance < closestDistance) {
						closestDistance = distance;
						closest = new Hit(region, area);
					}
				}
			}

			return closest;
		}
	}

	/**
	 * 删除射线命中的最近范围（选区的最后一个范围被删掉时选区也消失），未命中则添加当前选区。
	 */
	public void toggleAreaAlongRay(Vec3 start, Vec3 end) {
		Hit hit = pickArea(start, end);
		if (hit != null) {
			removeArea(hit.region(), hit.area());
		} else {
			addAreaFromSelection();
		}
	}

	public void removeArea(Region region, Area area) {
		synchronized (store.lock) {
			int index = store.regions.indexOf(region);
			if (index < 0 || !region.areas().contains(area)) {
				return;
			}

			List<Area> rest = new ArrayList<>(region.areas());
			rest.remove(area);

			if (rest.isEmpty()) {
				store.regions.remove(index);
				dropSelectionIfGone();
			}
			else {
				store.regions.set(index, region.withAreas(rest));
			}

			store.commitAndRemember();
		}

		changed(List.of(area), List.of(area), false);
	}

	/**
	 * 用当前双角点选区裁剪所有选区，裁出的新部分仍留在原来的选区里，保留当前角点。
	 */
	public void clipRegions() {
		Area cut = selection();
		if (cut != null) {
			cut(List.of(cut), true);
		}
	}

	/** 记录器的裁剪模式：用记录到的范围裁剪所有选区。 */
	public boolean subtractAreas(List<Area> cuts) {
		return !cuts.isEmpty() && cut(cuts, false);
	}

	/** local 为真时只重建被裁剪的范围，否则整体重建。 */
	private boolean cut(List<Area> cuts, boolean local) {
		List<Area> before = new ArrayList<>();

		synchronized (store.lock) {
			if (store.regions.isEmpty()) {
				return false;
			}

			List<Region> next = new ArrayList<>();
			int fragments = 0;

			for (Region region : store.regions) {
				before.addAll(region.areas());

				List<Area> current = region.areas();

				for (Area cut : cuts) {
					List<Area> after = new ArrayList<>(current.size() + 4);

					for (Area area : current) {
						after.addAll(area.subtract(cut));
					}

					current = after;
				}

				fragments += current.size();

				if (!current.isEmpty()) {
					next.add(region.withAreas(current));
				}
			}

			if (fragments > MAX_SUBTRACT_FRAGMENTS) {
				Log.warn("[state] 裁剪产生的碎片过多（>{}），已放弃：选区形状过于破碎", MAX_SUBTRACT_FRAGMENTS);
				return false;
			}

			store.regions.clear();
			store.regions.addAll(next);
			dropSelectionIfGone();
			store.commitAndRemember();
		}

		Log.debug("[state] regions clipped by {} area(s): {} area(s) before", cuts.size(), before.size());
		changed(before, before, !local);
		return true;
	}

	/** 撤销 / 重做后整体刷新 */
	void refreshAfterRestore(List<Region> before, List<Region> after) {
		List<Area> areas = new ArrayList<>();
		before.forEach(region -> areas.addAll(region.areas()));
		after.forEach(region -> areas.addAll(region.areas()));

		changed(areas, areas, true);
	}

	private void dropSelectionIfGone() {
		java.util.UUID id = store.selectedRegionId;

		if (id != null && store.regions.stream().noneMatch(region -> region.id().equals(id))) {
			store.selectedRegionId = null;
		}
	}

	private void changed(List<Area> touched, List<Area> retired, boolean fullRebuild) {
		store.changed(touched, retired, fullRebuild);
	}
}
