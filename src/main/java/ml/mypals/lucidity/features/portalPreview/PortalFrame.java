package ml.mypals.lucidity.features.portalPreview;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public record PortalFrame(BlockPos min, BlockPos max, Direction.Axis axis) {
	private static final int MAX_BLOCKS = 21 * 21;

	@Nullable
	public static PortalFrame find(BlockGetter level, BlockPos start) {
		BlockState origin = level.getBlockState(start);
		if (!origin.is(Blocks.NETHER_PORTAL)) {
			return null;
		}

		Direction.Axis axis = origin.getValue(NetherPortalBlock.AXIS);
		Direction along = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Direction[] steps = {Direction.UP, Direction.DOWN, along, along.getOpposite()};

		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		Set<BlockPos> seen = new HashSet<>();
		queue.add(start.immutable());
		seen.add(start.immutable());

		int minX = start.getX(), minY = start.getY(), minZ = start.getZ();
		int maxX = minX, maxY = minY, maxZ = minZ;

		while (!queue.isEmpty() && seen.size() < MAX_BLOCKS) {
			BlockPos pos = queue.poll();
			minX = Math.min(minX, pos.getX());
			minY = Math.min(minY, pos.getY());
			minZ = Math.min(minZ, pos.getZ());
			maxX = Math.max(maxX, pos.getX());
			maxY = Math.max(maxY, pos.getY());
			maxZ = Math.max(maxZ, pos.getZ());

			for (Direction step : steps) {
				BlockPos next = pos.relative(step);
				if (seen.contains(next)) {
					continue;
				}

				BlockState state = level.getBlockState(next);
				if (state.is(Blocks.NETHER_PORTAL) && state.getValue(NetherPortalBlock.AXIS) == axis) {
					seen.add(next);
					queue.add(next);
				}
			}
		}

		return new PortalFrame(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ), axis);
	}

	@Nullable
	public static PortalFrame touching(BlockGetter level, AABB box) {
		for (BlockPos pos : BlockPos.betweenClosed(
			(int) Math.floor(box.minX), (int) Math.floor(box.minY), (int) Math.floor(box.minZ),
			(int) Math.floor(box.maxX), (int) Math.floor(box.maxY), (int) Math.floor(box.maxZ))) {
			if (level.getBlockState(pos).is(Blocks.NETHER_PORTAL)) {
				return find(level, pos);
			}
		}

		return null;
	}

	public boolean contains(BlockPos pos) {
		return pos.getX() >= min.getX() && pos.getX() <= max.getX()
			&& pos.getY() >= min.getY() && pos.getY() <= max.getY()
			&& pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
	}

	public double centerX() {
		return (min.getX() + max.getX() + 1) / 2.0;
	}

	public double centerY() {
		return (min.getY() + max.getY() + 1) / 2.0;
	}

	public double centerZ() {
		return (min.getZ() + max.getZ() + 1) / 2.0;
	}
}
