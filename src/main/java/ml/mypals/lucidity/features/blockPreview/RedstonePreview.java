package ml.mypals.lucidity.features.blockPreview;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class RedstonePreview {
	private static final int MAX_WIRES = 1024;
	private static final int MAX_ROUNDS = 12;

	private final PreviewSandbox sandbox;

	private RedstonePreview(PreviewSandbox sandbox) {
		this.sandbox = sandbox;
	}

	static void settle(PreviewSandbox sandbox) {
		new RedstonePreview(sandbox).run();
	}

	private void run() {
		Set<BlockPos> seeds = new LinkedHashSet<>(sandbox.changed().keySet());
		for (int round = 0; round < MAX_ROUNDS && !seeds.isEmpty(); round++) {
			Map<BlockPos, BlockState> before = new HashMap<>(sandbox.changed());
			Set<BlockPos> around = around(seeds);
			updateWires(around);
			Set<BlockPos> touched = new LinkedHashSet<>(around);
			touched.addAll(around(changedSince(before)));
			for (BlockPos pos : touched) {
				respond(pos);
			}

			seeds = changedSince(before);
		}
	}

	private Set<BlockPos> changedSince(Map<BlockPos, BlockState> before) {
		Set<BlockPos> result = new LinkedHashSet<>();
		sandbox.changed().forEach((pos, state) -> {
			if (before.get(pos) != state) {
				result.add(pos);
			}
		});
		return result;
	}

	private static Set<BlockPos> around(Set<BlockPos> positions) {
		Set<BlockPos> result = new LinkedHashSet<>();
		for (BlockPos pos : positions) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dy = -2; dy <= 2; dy++) {
					for (int dz = -2; dz <= 2; dz++) {
						if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= 2) {
							result.add(pos.offset(dx, dy, dz));
						}
					}
				}
			}
		}

		return result;
	}

	private boolean isWire(BlockPos pos) {
		return sandbox.get(pos).is(Blocks.REDSTONE_WIRE);
	}

	private boolean isConductor(BlockPos pos) {
		return sandbox.get(pos).isRedstoneConductor(sandbox.view, pos);
	}

	private void updateWires(Set<BlockPos> around) {
		Set<BlockPos> network = new LinkedHashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		for (BlockPos pos : around) {
			if (isWire(pos) && network.add(pos.immutable())) {
				queue.add(pos.immutable());
			}
		}

		while (!queue.isEmpty()) {
			if (network.size() > MAX_WIRES) {
				return;
			}

			for (BlockPos next : connectedWires(queue.poll())) {
				if (network.add(next)) {
					queue.add(next);
				}
			}
		}

		Object2IntOpenHashMap<BlockPos> power = new Object2IntOpenHashMap<>();
		List<List<BlockPos>> buckets = new ArrayList<>();
		for (int i = 0; i <= 15; i++) {
			buckets.add(new ArrayList<>());
		}

		for (BlockPos wire : network) {
			int input = blockSignal(wire);
			power.put(wire, input);
			buckets.get(input).add(wire);
		}

		for (int level = 15; level > 1; level--) {
			for (int i = 0; i < buckets.get(level).size(); i++) {
				BlockPos wire = buckets.get(level).get(i);
				if (power.getInt(wire) != level) {
					continue;
				}

				for (BlockPos next : connectedWires(wire)) {
					if (power.getInt(next) < level - 1) {
						power.put(next, level - 1);
						buckets.get(level - 1).add(next);
					}
				}
			}
		}

		for (BlockPos wire : network) {
			BlockState state = sandbox.get(wire);
			int target = power.getInt(wire);
			if (state.getValue(BlockStateProperties.POWER) != target) {
				sandbox.set(wire, state.setValue(BlockStateProperties.POWER, target));
			}
		}
	}

	private List<BlockPos> connectedWires(BlockPos pos) {
		List<BlockPos> result = new ArrayList<>(4);
		boolean coveredAbove = isConductor(pos.above());
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos neighbor = pos.relative(direction);
			if (isWire(neighbor)) {
				result.add(neighbor);
			}

			boolean conductor = isConductor(neighbor);
			if (conductor && !coveredAbove && isWire(neighbor.above())) {
				result.add(neighbor.above());
			}
			else if (!conductor && isWire(neighbor.below())) {
				result.add(neighbor.below());
			}
		}

		return result;
	}

	private int blockSignal(BlockPos pos) {
		int best = 0;
		for (Direction direction : Direction.values()) {
			best = Math.max(best, signalIgnoringWires(pos.relative(direction), direction));
			if (best >= 15) {
				return 15;
			}
		}

		return best;
	}

	private int signalIgnoringWires(BlockPos pos, Direction direction) {
		BlockState state = sandbox.get(pos);
		if (state.is(Blocks.REDSTONE_WIRE)) {
			return 0;
		}

		int signal = state.getSignal(sandbox.view, pos, direction);
		if (state.isRedstoneConductor(sandbox.view, pos)) {
			for (Direction side : Direction.values()) {
				BlockPos source = pos.relative(side);
				BlockState sourceState = sandbox.get(source);
				if (!sourceState.is(Blocks.REDSTONE_WIRE)) {
					signal = Math.max(signal, sourceState.getDirectSignal(sandbox.view, source, side));
				}
			}
		}

		return signal;
	}

	private boolean powered(BlockPos pos) {
		return sandbox.view.hasNeighborSignal(pos);
	}

	private void respond(BlockPos pos) {
		BlockState state = sandbox.get(pos);
		if (state.getBlock() instanceof RedstoneLampBlock) {
			boolean signal = powered(pos);
			if (signal != state.getValue(BlockStateProperties.LIT)) {
				sandbox.set(pos, state.setValue(BlockStateProperties.LIT, signal));
			}
		}
		else if (state.getBlock() instanceof DoorBlock) {
			boolean lower = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
			BlockPos other = lower ? pos.above() : pos.below();
			boolean signal = powered(pos) || powered(other);
			if (signal != state.getValue(BlockStateProperties.POWERED)) {
				sandbox.set(pos, state.setValue(BlockStateProperties.POWERED, signal).setValue(BlockStateProperties.OPEN, signal));
				BlockState otherState = sandbox.get(other);
				if (otherState.is(state.getBlock())) {
					sandbox.set(other, otherState.setValue(BlockStateProperties.POWERED, signal).setValue(BlockStateProperties.OPEN, signal));
				}
			}
		}
		else if (state.getBlock() instanceof TrapDoorBlock || state.getBlock() instanceof FenceGateBlock) {
			boolean signal = powered(pos);
			if (signal != state.getValue(BlockStateProperties.POWERED)) {
				sandbox.set(pos, state.setValue(BlockStateProperties.POWERED, signal).setValue(BlockStateProperties.OPEN, signal));
			}
		}
		else if (state.getBlock() instanceof CopperBulbBlock) {
			boolean signal = powered(pos);
			if (signal != state.getValue(BlockStateProperties.POWERED)) {
				BlockState next = state.getValue(BlockStateProperties.POWERED) ? state : state.cycle(BlockStateProperties.LIT);
				sandbox.set(pos, next.setValue(BlockStateProperties.POWERED, signal));
			}
		}
		else if (state.getBlock() instanceof TntBlock) {
			if (powered(pos) && sandbox.gameRule(GameRules.TNT_EXPLODES)) {
				sandbox.set(pos, Blocks.AIR.defaultBlockState());
			}
		}
		else if (state.getBlock() instanceof PoweredRailBlock) {
			boolean signal = powered(pos) || railSignal(pos, state, true, 0) || railSignal(pos, state, false, 0);
			if (signal != state.getValue(BlockStateProperties.POWERED)) {
				sandbox.set(pos, state.setValue(BlockStateProperties.POWERED, signal));
			}
		}
	}

	private boolean railSignal(BlockPos pos, BlockState state, boolean forward, int depth) {
		if (depth >= 8) {
			return false;
		}

		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		boolean checkBelow = true;
		RailShape shape = state.getValue(BlockStateProperties.RAIL_SHAPE_STRAIGHT);
		switch (shape) {
			case NORTH_SOUTH -> z += forward ? 1 : -1;
			case EAST_WEST -> x += forward ? -1 : 1;
			case ASCENDING_EAST -> {
				if (forward) {
					x--;
				}
				else {
					x++;
					y++;
					checkBelow = false;
				}
				shape = RailShape.EAST_WEST;
			}
			case ASCENDING_WEST -> {
				if (forward) {
					x--;
					y++;
					checkBelow = false;
				}
				else {
					x++;
				}
				shape = RailShape.EAST_WEST;
			}
			case ASCENDING_NORTH -> {
				if (forward) {
					z++;
				}
				else {
					z--;
					y++;
					checkBelow = false;
				}
				shape = RailShape.NORTH_SOUTH;
			}
			case ASCENDING_SOUTH -> {
				if (forward) {
					z++;
					y++;
					checkBelow = false;
				}
				else {
					z--;
				}
				shape = RailShape.NORTH_SOUTH;
			}
			default -> {
			}
		}

		return sameRailWithPower(state, new BlockPos(x, y, z), forward, depth, shape)
			|| checkBelow && sameRailWithPower(state, new BlockPos(x, y - 1, z), forward, depth, shape);
	}

	private boolean sameRailWithPower(BlockState rail, BlockPos pos, boolean forward, int depth, RailShape direction) {
		BlockState state = sandbox.get(pos);
		if (!state.is(rail.getBlock())) {
			return false;
		}

		RailShape shape = state.getValue(BlockStateProperties.RAIL_SHAPE_STRAIGHT);
		if (direction == RailShape.EAST_WEST && (shape == RailShape.NORTH_SOUTH || shape == RailShape.ASCENDING_NORTH || shape == RailShape.ASCENDING_SOUTH)
			|| direction == RailShape.NORTH_SOUTH && (shape == RailShape.EAST_WEST || shape == RailShape.ASCENDING_EAST || shape == RailShape.ASCENDING_WEST)) {
			return false;
		}

		if (!state.getValue(BlockStateProperties.POWERED)) {
			return false;
		}

		return powered(pos) || railSignal(pos, state, forward, depth + 1);
	}
}
