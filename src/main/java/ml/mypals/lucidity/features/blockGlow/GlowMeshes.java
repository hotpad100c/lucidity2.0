package ml.mypals.lucidity.features.blockGlow;

import ml.mypals.lucidity.selectiverendering.region.Area;
import ml.mypals.lucidity.selectiverendering.region.Region;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class GlowMeshes {
	private static final Map<UUID, Map<Long, GlowRenderer.Mesh>> MESHES = new HashMap<>();
	private static final Map<BlockPos, UUID> BLOCK_ENTITIES = new ConcurrentHashMap<>();
	private static final Set<SectionKey> DIRTY = ConcurrentHashMap.newKeySet();

	private static final AtomicInteger PROCESSED = new AtomicInteger();
	private static final AtomicInteger TOTAL = new AtomicInteger();

	private static volatile boolean fullRebuild;
	private static CompletableFuture<?> running;
	private static int generation;

	private record SectionKey(UUID region, long section) {
	}

	private record Built(SectionKey key, ByteBuffer data, int quads, Map<BlockPos, UUID> blockEntities) {
	}

	private GlowMeshes() {
	}

	static Map<UUID, Map<Long, GlowRenderer.Mesh>> meshes() {
		return MESHES;
	}

	static boolean hasMeshes() {
		return !MESHES.isEmpty();
	}

	public static UUID blockEntityRegion(BlockPos pos) {
		return BLOCK_ENTITIES.isEmpty() ? null : BLOCK_ENTITIES.get(pos);
	}

	public static int processed() {
		return PROCESSED.get();
	}

	public static int total() {
		return TOTAL.get();
	}

	public static boolean isBuilding() {
		return running != null && !running.isDone();
	}

	public static void requestFullRebuild() {
		fullRebuild = true;
	}

	public static void onBlockChanged(BlockPos pos) {
		if (BlockGlow.mode() == GlowMode.OFF) {
			return;
		}

		for (Region region : BlockGlow.STORE.published()) {
			if (!region.bounds().box().inflate(1.0).contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) {
				continue;
			}

			DIRTY.add(new SectionKey(region.id(), SectionPos.asLong(pos)));

			for (Direction direction : Direction.values()) {
				BlockPos neighbour = pos.relative(direction);
				if (region.contains(neighbour)) {
					DIRTY.add(new SectionKey(region.id(), SectionPos.asLong(neighbour)));
				}
			}
		}
	}

	public static void tick(Minecraft minecraft) {
		Level level = minecraft.level;
		if (level == null) {
			if (!MESHES.isEmpty() || !BLOCK_ENTITIES.isEmpty()) {
				clear();
			}

			return;
		}

		if (isBuilding()) {
			return;
		}

		if (fullRebuild) {
			fullRebuild = false;
			DIRTY.clear();
			start(level, allSections(), true);
		}
		else if (!DIRTY.isEmpty()) {
			List<SectionKey> keys = new ArrayList<>(DIRTY);
			DIRTY.removeAll(keys);
			start(level, keys, false);
		}
	}

	public static void clear() {
		generation++;
		MESHES.values().forEach(sections -> sections.values().forEach(GlowRenderer.Mesh::close));
		MESHES.clear();
		BLOCK_ENTITIES.clear();
		DIRTY.clear();
	}

	private static List<SectionKey> allSections() {
		List<SectionKey> keys = new ArrayList<>();
		if (BlockGlow.mode() == GlowMode.OFF) {
			return keys;
		}

		for (Region region : BlockGlow.STORE.published()) {
			Set<Long> sections = new LinkedHashSet<>();

			for (Area area : region.areas()) {
				for (int sx = SectionPos.blockToSectionCoord(area.min().getX()); sx <= SectionPos.blockToSectionCoord(area.max().getX()); sx++) {
					for (int sy = SectionPos.blockToSectionCoord(area.min().getY()); sy <= SectionPos.blockToSectionCoord(area.max().getY()); sy++) {
						for (int sz = SectionPos.blockToSectionCoord(area.min().getZ()); sz <= SectionPos.blockToSectionCoord(area.max().getZ()); sz++) {
							sections.add(SectionPos.asLong(sx, sy, sz));
						}
					}
				}
			}

			for (long section : sections) {
				keys.add(new SectionKey(region.id(), section));
			}
		}

		return keys;
	}

	private static void start(Level level, List<SectionKey> keys, boolean replaceAll) {
		BlockGlow.Rules rules = BlockGlow.rules();
		Map<UUID, Region> regions = new HashMap<>();
		BlockGlow.STORE.published().forEach(region -> regions.put(region.id(), region));

		int total = 0;
		for (SectionKey key : keys) {
			Region region = regions.get(key.region());
			if (region != null) {
				total += volume(region, key.section());
			}
		}

		PROCESSED.set(0);
		TOTAL.set(total);
		int started = generation;

		running = CompletableFuture
			.supplyAsync(() -> keys.parallelStream()
				.map(key -> build(level, regions.get(key.region()), key, rules))
				.toList(), Util.backgroundExecutor())
			.thenAcceptAsync(results -> {
				if (started == generation) {
					apply(results, replaceAll);
				}
			}, Minecraft.getInstance())
			.whenComplete((ignored, error) -> {
				if (error != null) {
					BlockGlow.LOGGER.error("Failed to build block glow meshes", error);
				}
			});
	}

	private static int volume(Region region, long section) {
		Area bounds = region.bounds();
		int minX = Math.max(SectionPos.sectionToBlockCoord(SectionPos.x(section)), bounds.min().getX());
		int minY = Math.max(SectionPos.sectionToBlockCoord(SectionPos.y(section)), bounds.min().getY());
		int minZ = Math.max(SectionPos.sectionToBlockCoord(SectionPos.z(section)), bounds.min().getZ());
		int maxX = Math.min(SectionPos.sectionToBlockCoord(SectionPos.x(section)) + 15, bounds.max().getX());
		int maxY = Math.min(SectionPos.sectionToBlockCoord(SectionPos.y(section)) + 15, bounds.max().getY());
		int maxZ = Math.min(SectionPos.sectionToBlockCoord(SectionPos.z(section)) + 15, bounds.max().getZ());
		return Math.max(0, maxX - minX + 1) * Math.max(0, maxY - minY + 1) * Math.max(0, maxZ - minZ + 1);
	}

	private static Built build(Level level, Region region, SectionKey key, BlockGlow.Rules rules) {
		if (region == null) {
			return new Built(key, null, 0, Map.of());
		}

		int originX = SectionPos.sectionToBlockCoord(SectionPos.x(key.section()));
		int originY = SectionPos.sectionToBlockCoord(SectionPos.y(key.section()));
		int originZ = SectionPos.sectionToBlockCoord(SectionPos.z(key.section()));
		Area bounds = region.bounds();
		int minX = Math.max(originX, bounds.min().getX());
		int minY = Math.max(originY, bounds.min().getY());
		int minZ = Math.max(originZ, bounds.min().getZ());
		int maxX = Math.min(originX + 15, bounds.max().getX());
		int maxY = Math.min(originY + 15, bounds.max().getY());
		int maxZ = Math.min(originZ + 15, bounds.max().getZ());

		GlowGeometry geometry = new GlowGeometry();
		Map<BlockPos, UUID> blockEntities = new HashMap<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					PROCESSED.incrementAndGet();
					pos.set(x, y, z);

					if (!region.contains(pos)) {
						continue;
					}

					BlockState state = level.getBlockState(pos);
					if (state.isAir() || !rules.glows(state, region)) {
						continue;
					}

					BlockPos immutable = pos.immutable();

					if (state.hasBlockEntity()) {
						blockEntities.put(immutable, region.id());
					}

					int faces = visibleFaces(level, immutable, region, rules);
					if (faces != 0) {
						geometry.block(level, immutable, state, faces, originX, originY, originZ);
					}
				}
			}
		}

		return new Built(key, geometry.quads() == 0 ? null : geometry.finish(), geometry.quads(), blockEntities);
	}

	/** 朝向同一选区里也在发光的完整方块的面会被挡住，不画；朝外的面保留，选区外壳始终闭合。 */
	private static int visibleFaces(Level level, BlockPos pos, Region region, BlockGlow.Rules rules) {
		int visible = 0;

		for (Direction direction : Direction.values()) {
			BlockPos neighbour = pos.relative(direction);
			boolean hidden = false;

			if (region.contains(neighbour)) {
				BlockState state = level.getBlockState(neighbour);
				hidden = state.isCollisionShapeFullBlock(level, neighbour) && rules.glows(state, region);
			}

			if (!hidden) {
				visible |= 1 << direction.ordinal();
			}
		}

		return visible;
	}

	private static void apply(List<Built> results, boolean replaceAll) {
		if (replaceAll) {
			MESHES.values().forEach(sections -> sections.values().forEach(GlowRenderer.Mesh::close));
			MESHES.clear();
			BLOCK_ENTITIES.clear();
		}

		for (Built built : results) {
			SectionKey key = built.key();
			Map<Long, GlowRenderer.Mesh> sections = MESHES.computeIfAbsent(key.region(), id -> new HashMap<>());
			GlowRenderer.Mesh old = sections.remove(key.section());
			if (old != null) {
				old.close();
			}

			if (!replaceAll) {
				BLOCK_ENTITIES.entrySet().removeIf(entry -> entry.getValue().equals(key.region()) && SectionPos.asLong(entry.getKey()) == key.section());
			}

			BLOCK_ENTITIES.putAll(built.blockEntities());

			if (built.data() != null) {
				sections.put(key.section(), new GlowRenderer.Mesh(
					SectionPos.sectionToBlockCoord(SectionPos.x(key.section())),
					SectionPos.sectionToBlockCoord(SectionPos.y(key.section())),
					SectionPos.sectionToBlockCoord(SectionPos.z(key.section())),
					built.data(),
					built.quads()
				));
			}

			if (sections.isEmpty()) {
				MESHES.remove(key.region());
			}
		}
	}
}
