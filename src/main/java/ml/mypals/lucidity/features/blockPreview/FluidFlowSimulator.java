package ml.mypals.lucidity.features.blockPreview;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import ml.mypals.lucidity.mixin.features.blockPreview.FlowingFluidInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FluidFlowSimulator {
	private static final int SOURCE_PRIORITY = 9;

	public record Result(BlockPos source, Map<BlockPos, BlockState> changed, Map<BlockPos, Integer> hops, boolean truncated, int steps) {
		public static final Result EMPTY = new Result(BlockPos.ZERO, Map.of(), Map.of(), false, 0);
	}

	private final Level level;
	private final FlowingFluid fluid;
	private final FlowingFluidInvoker invoker;
	private final Long2ObjectMap<BlockState> overlay = new Long2ObjectOpenHashMap<>();
	private final LevelReader view;
	private final BlockPos source;
	private final int maxBlocks;
	private final int radius;
	private final int dropOff;
	private final int slopeFindDistance;
	private final boolean convertsToSource;
	private final LongArrayFIFOQueue[] queues = new LongArrayFIFOQueue[SOURCE_PRIORITY + 1];
	private final Long2IntOpenHashMap hops = new Long2IntOpenHashMap();
	private boolean truncated;

	private FluidFlowSimulator(Level level, FlowingFluid fluid, BlockPos source, int maxBlocks, int radius) {
		this.level = level;
		this.fluid = fluid;
		this.invoker = (FlowingFluidInvoker) fluid;
		this.view = PreviewLevel.of(level, overlay);
		this.source = source;
		this.maxBlocks = maxBlocks;
		this.radius = radius;
		this.dropOff = invoker.lucidity$getDropOff(level);
		this.slopeFindDistance = invoker.lucidity$getSlopeFindDistance(level);
		this.convertsToSource = convertsToSource(level, fluid, invoker);
		for (int i = 0; i < queues.length; i++) {
			queues[i] = new LongArrayFIFOQueue();
		}
	}

	public static Result simulate(Level level, FlowingFluid fluid, BlockPos source, BlockState sourceState, int maxBlocks, int radius) {
		FluidFlowSimulator simulator = new FluidFlowSimulator(level, fluid, source, maxBlocks, radius);
		return simulator.run(sourceState);
	}

	private static boolean convertsToSource(Level level, FlowingFluid fluid, FlowingFluidInvoker invoker) {
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		ServerLevel serverLevel = server == null ? null : server.getLevel(level.dimension());
		if (serverLevel != null) {
			return invoker.lucidity$canConvertToSource(serverLevel);
		}

		if (fluid.is(FluidTags.LAVA)) {
			return GameRules.LAVA_SOURCE_CONVERSION.defaultValue();
		}

		return GameRules.WATER_SOURCE_CONVERSION.defaultValue();
	}

	private Result run(BlockState sourceState) {
		hops.put(source.asLong(), 0);
		set(source, sourceState);

		int steps = 0;
		int maxSteps = maxBlocks * 32;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		while (steps < maxSteps) {
			long next = poll();
			if (next == Long.MIN_VALUE) {
				break;
			}

			steps++;
			pos.set(next);
			tick(pos.immutable());
		}

		if (steps >= maxSteps) {
			truncated = true;
		}

		Map<BlockPos, BlockState> changed = new LinkedHashMap<>();
		Map<BlockPos, Integer> distances = new LinkedHashMap<>();
		for (Long2ObjectMap.Entry<BlockState> entry : overlay.long2ObjectEntrySet()) {
			BlockPos at = BlockPos.of(entry.getLongKey());
			if (!level.getFluidState(at).equals(entry.getValue().getFluidState())) {
				changed.put(at, entry.getValue());
				distances.put(at, hops.getOrDefault(entry.getLongKey(), -1));
			}
		}

		return new Result(source, changed, distances, truncated, steps);
	}

	private long poll() {
		for (int priority = SOURCE_PRIORITY; priority >= 0; priority--) {
			if (!queues[priority].isEmpty()) {
				return queues[priority].dequeueLong();
			}
		}

		return Long.MIN_VALUE;
	}

	private void schedule(BlockPos pos) {
		FluidState state = view.getFluidState(pos);
		if (state.getType().isSame(fluid)) {
			queues[state.isSource() ? SOURCE_PRIORITY : Math.min(state.getAmount(), 8)].enqueue(pos.asLong());
		}
	}

	private boolean set(BlockPos pos, BlockState state) {
		if (!overlay.containsKey(pos.asLong()) && (overlay.size() >= maxBlocks || outOfRange(pos))) {
			truncated = true;
			return false;
		}

		overlay.put(pos.asLong(), state);
		schedule(pos);
		for (Direction direction : Direction.values()) {
			schedule(pos.relative(direction));
		}

		return true;
	}

	private boolean outOfRange(BlockPos pos) {
		return Math.abs(pos.getX() - source.getX()) > radius || Math.abs(pos.getZ() - source.getZ()) > radius
			|| level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos);
	}

	private void tick(BlockPos pos) {
		BlockState state = view.getBlockState(pos);
		FluidState current = state.getFluidState();
		if (!current.getType().isSame(fluid)) {
			return;
		}

		if (!current.isSource()) {
			FluidState updated = getNewLiquid(pos, state);
			if (!updated.isEmpty() && !updated.equals(current)) {
				if (!set(pos, updated.createLegacyBlock())) {
					return;
				}

				state = view.getBlockState(pos);
				current = updated;
			}
		}

		spread(pos, state, current);
	}

	private void spread(BlockPos pos, BlockState state, FluidState current) {
		BlockPos belowPos = pos.below();
		BlockState belowState = view.getBlockState(belowPos);
		FluidState belowFluid = belowState.getFluidState();
		if (canMaybePassThrough(pos, state, Direction.DOWN, belowPos, belowState, belowFluid)) {
			FluidState newBelow = getNewLiquid(belowPos, belowState);
			Fluid newBelowType = newBelow.getType();
			if (belowFluid.canBeReplacedWith(view, belowPos, newBelowType, Direction.DOWN)
				&& FlowingFluidInvoker.lucidity$canHoldSpecificFluid(view, belowPos, belowState, newBelowType)) {
				spreadTo(pos, belowPos, belowState, newBelow);
				if (sourceNeighborCount(pos) >= 3) {
					spreadToSides(pos, current, state);
				}

				return;
			}
		}

		if (current.isSource() || !isWaterHole(pos, state, belowPos, belowState)) {
			spreadToSides(pos, current, state);
		}
	}

	private void spreadToSides(BlockPos pos, FluidState current, BlockState state) {
		int neighbor = current.getValue(FlowingFluid.FALLING) ? 7 : current.getAmount() - dropOff;
		if (neighbor <= 0) {
			return;
		}

		int lowest = 1000;
		Map<Direction, FluidState> spreads = new LinkedHashMap<>();
		SpreadContext context = null;
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos testPos = pos.relative(direction);
			BlockState testState = view.getBlockState(testPos);
			FluidState testFluid = testState.getFluidState();
			if (!canMaybePassThrough(pos, state, direction, testPos, testState, testFluid)) {
				continue;
			}

			FluidState newFluid = getNewLiquid(testPos, testState);
			if (!FlowingFluidInvoker.lucidity$canHoldSpecificFluid(view, testPos, testState, newFluid.getType())) {
				continue;
			}

			if (context == null) {
				context = new SpreadContext();
			}

			int distance = context.isHole(testPos) ? 0 : slopeDistance(testPos, 1, direction.getOpposite(), testState, context);
			if (distance < lowest) {
				spreads.clear();
			}

			if (distance <= lowest) {
				if (testFluid.canBeReplacedWith(view, testPos, newFluid.getType(), direction)) {
					spreads.put(direction, newFluid);
				}

				lowest = distance;
			}
		}

		for (Map.Entry<Direction, FluidState> entry : spreads.entrySet()) {
			BlockPos target = pos.relative(entry.getKey());
			spreadTo(pos, target, view.getBlockState(target), entry.getValue());
		}
	}

	private void spreadTo(BlockPos from, BlockPos pos, BlockState state, FluidState target) {
		if (target.isEmpty()) {
			return;
		}

		FluidState existing = state.getFluidState();
		if (!existing.isEmpty() && !existing.getType().isSame(fluid)) {
			return;
		}

		BlockState next;
		if (state.getBlock() instanceof LiquidBlockContainer) {
			if (!state.hasProperty(BlockStateProperties.WATERLOGGED) || target.getType() != Fluids.WATER) {
				return;
			}

			next = state.setValue(BlockStateProperties.WATERLOGGED, true);
		}
		else {
			next = target.createLegacyBlock();
		}

		if (next.equals(state)) {
			return;
		}

		if (!hops.containsKey(pos.asLong())) {
			hops.put(pos.asLong(), hops.getOrDefault(from.asLong(), 0) + 1);
		}

		set(pos, next);
	}

	private FluidState getNewLiquid(BlockPos pos, BlockState state) {
		int highest = 0;
		int sources = 0;

		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos relative = pos.relative(direction);
			BlockState neighbor = view.getBlockState(relative);
			FluidState neighborFluid = neighbor.getFluidState();
			if (neighborFluid.getType().isSame(fluid) && FlowingFluidInvoker.lucidity$canPassThroughWall(direction, view, pos, state, relative, neighbor)) {
				if (neighborFluid.isSource()) {
					sources++;
				}

				highest = Math.max(highest, neighborFluid.getAmount());
			}
		}

		if (sources >= 2 && convertsToSource) {
			BlockState below = view.getBlockState(pos.below());
			if (below.isSolid() || isSourceOfThis(below.getFluidState())) {
				return fluid.getSource(false);
			}
		}

		BlockPos abovePos = pos.above();
		BlockState above = view.getBlockState(abovePos);
		FluidState aboveFluid = above.getFluidState();
		if (!aboveFluid.isEmpty() && aboveFluid.getType().isSame(fluid)
			&& FlowingFluidInvoker.lucidity$canPassThroughWall(Direction.UP, view, pos, state, abovePos, above)) {
			return fluid.getFlowing(8, true);
		}

		int amount = highest - dropOff;
		return amount <= 0 ? Fluids.EMPTY.defaultFluidState() : fluid.getFlowing(amount, false);
	}

	private int slopeDistance(BlockPos pos, int pass, Direction from, BlockState state, SpreadContext context) {
		int lowest = 1000;

		for (Direction direction : Direction.Plane.HORIZONTAL) {
			if (direction == from) {
				continue;
			}

			BlockPos testPos = pos.relative(direction);
			BlockState testState = context.getBlockState(testPos);
			if (!canMaybePassThrough(pos, state, direction, testPos, testState, testState.getFluidState())
				|| !FlowingFluidInvoker.lucidity$canHoldSpecificFluid(view, testPos, testState, fluid.getFlowing())) {
				continue;
			}

			if (context.isHole(testPos)) {
				return pass;
			}

			if (pass < slopeFindDistance) {
				lowest = Math.min(lowest, slopeDistance(testPos, pass + 1, direction.getOpposite(), testState, context));
			}
		}

		return lowest;
	}

	private boolean isWaterHole(BlockPos top, BlockState topState, BlockPos bottom, BlockState bottomState) {
		if (!FlowingFluidInvoker.lucidity$canPassThroughWall(Direction.DOWN, view, top, topState, bottom, bottomState)) {
			return false;
		}

		return bottomState.getFluidState().getType().isSame(fluid)
			|| FlowingFluidInvoker.lucidity$canHoldAnyFluid(bottomState) && FlowingFluidInvoker.lucidity$canHoldSpecificFluid(view, bottom, bottomState, fluid.getFlowing());
	}

	private boolean canMaybePassThrough(BlockPos from, BlockState fromState, Direction direction, BlockPos to, BlockState toState, FluidState toFluid) {
		return !isSourceOfThis(toFluid) && !outOfRange(to)
			&& FlowingFluidInvoker.lucidity$canHoldAnyFluid(toState)
			&& FlowingFluidInvoker.lucidity$canPassThroughWall(direction, view, from, fromState, to, toState);
	}

	private boolean isSourceOfThis(FluidState state) {
		return state.getType().isSame(fluid) && state.isSource();
	}

	private int sourceNeighborCount(BlockPos pos) {
		int count = 0;
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			if (isSourceOfThis(view.getFluidState(pos.relative(direction)))) {
				count++;
			}
		}

		return count;
	}

	private final class SpreadContext {
		private final Long2ObjectOpenHashMap<BlockState> states = new Long2ObjectOpenHashMap<>();
		private final Long2BooleanOpenHashMap holes = new Long2BooleanOpenHashMap();

		BlockState getBlockState(BlockPos pos) {
			return states.computeIfAbsent(pos.asLong(), key -> view.getBlockState(pos));
		}

		boolean isHole(BlockPos pos) {
			return holes.computeIfAbsent(pos.asLong(), key -> {
				BlockPos below = pos.below();
				return isWaterHole(pos, getBlockState(pos), below, view.getBlockState(below));
			});
		}
	}
}
