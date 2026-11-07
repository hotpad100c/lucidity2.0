package ml.mypals.lucidity.features.portalPreview;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class PortalSnapshot {
	private static final int FORMAT = 1;
	private static final int OFFSET = 512;

	public record Key(String dimension, BlockPos min) {
	}

	public final String dimension;
	public final PortalFrame frame;
	public final int radius;
	public final String biome;
	public final List<BlockState> palette;
	public final int[] positions;
	public final int[] states;
	@Nullable
	public Key partner;

	private PortalSnapshot(String dimension, PortalFrame frame, int radius, String biome, List<BlockState> palette, int[] positions, int[] states, @Nullable Key partner) {
		this.dimension = dimension;
		this.frame = frame;
		this.radius = radius;
		this.biome = biome;
		this.palette = palette;
		this.positions = positions;
		this.states = states;
		this.partner = partner;
	}

	public Key key() {
		return new Key(dimension, frame.min());
	}

	public static String dimensionOf(Level level) {
		return level.dimension().identifier().toString();
	}

	public static PortalSnapshot capture(Level level, PortalFrame frame, int radius) {
		double cx = frame.centerX();
		double cy = frame.centerY();
		double cz = frame.centerZ();
		double limit = (double) radius * radius;

		List<BlockState> palette = new ArrayList<>();
		Object2IntOpenHashMap<BlockState> indices = new Object2IntOpenHashMap<>();
		indices.defaultReturnValue(-1);
		IntArrayList positions = new IntArrayList();
		IntArrayList states = new IntArrayList();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		BlockPos min = frame.min();

		for (int x = (int) Math.floor(cx - radius); x <= (int) Math.ceil(cx + radius); x++) {
			for (int y = Math.max(level.getMinY(), (int) Math.floor(cy - radius)); y <= Math.min(level.getMaxY(), (int) Math.ceil(cy + radius)); y++) {
				for (int z = (int) Math.floor(cz - radius); z <= (int) Math.ceil(cz + radius); z++) {
					double dx = x + 0.5 - cx;
					double dy = y + 0.5 - cy;
					double dz = z + 0.5 - cz;
					if (dx * dx + dy * dy + dz * dz > limit) {
						continue;
					}

					BlockState state = level.getBlockState(cursor.set(x, y, z));
					if (state.isAir()) {
						continue;
					}

					int index = indices.getInt(state);
					if (index < 0) {
						index = palette.size();
						palette.add(state);
						indices.put(state, index);
					}

					positions.add(pack(x - min.getX(), y - min.getY(), z - min.getZ()));
					states.add(index);
				}
			}
		}

		String biome = level.getBiome(BlockPos.containing(cx, frame.min().getY(), cz)).unwrapKey()
			.map(key -> key.identifier().toString())
			.orElse("minecraft:plains");

		return new PortalSnapshot(dimensionOf(level), frame, radius, biome, palette, positions.toIntArray(), states.toIntArray(), null);
	}

	public boolean inside(int x, int y, int z) {
		double dx = x + 0.5 - frame.centerX();
		double dy = y + 0.5 - frame.centerY();
		double dz = z + 0.5 - frame.centerZ();
		return dx * dx + dy * dy + dz * dz <= (double) radius * radius;
	}

	private static int pack(int dx, int dy, int dz) {
		return ((dx + OFFSET) & 1023) << 20 | ((dy + OFFSET) & 1023) << 10 | ((dz + OFFSET) & 1023);
	}

	public BlockPos position(int index) {
		int packed = positions[index];
		return frame.min().offset((packed >> 20 & 1023) - OFFSET, (packed >> 10 & 1023) - OFFSET, (packed & 1023) - OFFSET);
	}

	public CompoundTag write() {
		CompoundTag tag = new CompoundTag();
		tag.putInt("Format", FORMAT);
		tag.putString("Dimension", dimension);
		tag.putIntArray("Portal", new int[]{
			frame.min().getX(), frame.min().getY(), frame.min().getZ(),
			frame.max().getX(), frame.max().getY(), frame.max().getZ()
		});
		tag.putString("Axis", frame.axis().getName());
		tag.putInt("Radius", radius);
		tag.putString("Biome", biome);

		ListTag paletteTag = new ListTag();
		for (BlockState state : palette) {
			paletteTag.add(NbtUtils.writeBlockState(state));
		}

		tag.put("Palette", paletteTag);
		tag.putIntArray("Positions", positions);
		tag.putIntArray("States", states);

		if (partner != null) {
			CompoundTag partnerTag = new CompoundTag();
			partnerTag.putString("Dimension", partner.dimension());
			partnerTag.putIntArray("Min", new int[]{partner.min().getX(), partner.min().getY(), partner.min().getZ()});
			tag.put("Partner", partnerTag);
		}

		return tag;
	}

	@Nullable
	public static PortalSnapshot read(CompoundTag tag) {
		if (tag.getIntOr("Format", 0) != FORMAT) {
			return null;
		}

		int[] portal = tag.getIntArray("Portal").orElse(null);
		int[] positions = tag.getIntArray("Positions").orElse(null);
		int[] states = tag.getIntArray("States").orElse(null);
		Direction.Axis axis = Direction.Axis.byName(tag.getStringOr("Axis", "x"));
		if (portal == null || portal.length != 6 || positions == null || states == null || positions.length != states.length || axis == null) {
			return null;
		}

		List<BlockState> palette = new ArrayList<>();
		for (Tag entry : tag.getListOrEmpty("Palette")) {
			palette.add(entry instanceof CompoundTag compound ? NbtUtils.readBlockState(BuiltInRegistries.BLOCK, compound) : null);
		}

		for (int state : states) {
			if (state < 0 || state >= palette.size() || palette.get(state) == null) {
				return null;
			}
		}

		Key partner = tag.getCompound("Partner").flatMap(partnerTag -> partnerTag.getIntArray("Min")
			.filter(min -> min.length == 3)
			.map(min -> new Key(partnerTag.getStringOr("Dimension", ""), new BlockPos(min[0], min[1], min[2]))))
			.orElse(null);

		PortalFrame frame = new PortalFrame(new BlockPos(portal[0], portal[1], portal[2]), new BlockPos(portal[3], portal[4], portal[5]), axis);
		return new PortalSnapshot(tag.getStringOr("Dimension", ""), frame, tag.getIntOr("Radius", 0), tag.getStringOr("Biome", "minecraft:plains"),
			palette, positions, states, partner);
	}
}
