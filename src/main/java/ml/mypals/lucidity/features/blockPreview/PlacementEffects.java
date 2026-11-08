package ml.mypals.lucidity.features.blockPreview;

import com.google.common.base.MoreObjects;
import ml.mypals.lucidity.mixin.features.blockPreview.CarvedPumpkinBlockInvoker;
import ml.mypals.lucidity.mixin.features.blockPreview.WitherSkullBlockInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.CopperChestBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

final class PlacementEffects {
	private static final int TRIPWIRE_REACH = 42;

	private PlacementEffects() {
	}

	static void onPlace(PreviewSandbox sandbox, BlockPos pos) {
		BlockState state = sandbox.get(pos);
		if (state.getBlock() instanceof BaseRailBlock) {
			RailPlacement.place(sandbox, pos, sandbox.level.hasNeighborSignal(pos));
		}
		else if (state.is(Blocks.SPONGE)) {
			absorbWater(sandbox, pos);
		}
		else if (state.is(Blocks.WET_SPONGE) && sandbox.level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
			sandbox.set(pos, Blocks.SPONGE.defaultBlockState());
		}
		else if (state.getBlock() instanceof CarvedPumpkinBlock pumpkin) {
			spawnGolem(sandbox, pos, (CarvedPumpkinBlockInvoker) pumpkin);
		}
		else if (state.is(Blocks.TRIPWIRE)) {
			updateTripwireSource(sandbox, pos, state);
		}
	}

	static void afterPlace(PreviewSandbox sandbox, BlockPos pos) {
		BlockState state = sandbox.get(pos);
		if (state.is(Blocks.TRIPWIRE_HOOK)) {
			calculateHook(sandbox, pos, state, -1, null);
		}
		else if ((state.is(Blocks.WITHER_SKELETON_SKULL) || state.is(Blocks.WITHER_SKELETON_WALL_SKULL))
			&& pos.getY() >= sandbox.level.getMinY() && sandbox.level.getDifficulty() != Difficulty.PEACEFUL) {
			BlockPattern.BlockPatternMatch match = WitherSkullBlockInvoker.lucidity$getOrCreateWitherFull().find(sandbox.view, pos);
			if (match != null) {
				clear(sandbox, match);
			}
		}
	}

	private static void absorbWater(PreviewSandbox sandbox, BlockPos start) {
		int count = BlockPos.breadthFirstTraversal(start, 6, 65, (pos, consumer) -> {
			for (Direction direction : Direction.values()) {
				consumer.accept(pos.relative(direction));
			}
		}, pos -> {
			if (pos.equals(start)) {
				return BlockPos.TraversalNodeStatus.ACCEPT;
			}

			BlockState state = sandbox.get(pos);
			if (!state.getFluidState().is(FluidTags.WATER)) {
				return BlockPos.TraversalNodeStatus.SKIP;
			}

			if (state.getBlock() instanceof LiquidBlock) {
				sandbox.set(pos, Blocks.AIR.defaultBlockState());
			}
			else if (state.getBlock() instanceof BucketPickup && state.hasProperty(BlockStateProperties.WATERLOGGED)) {
				sandbox.set(pos, state.setValue(BlockStateProperties.WATERLOGGED, false));
			}
			else if (state.getBlock() instanceof BucketPickup || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)
				|| state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS)) {
				sandbox.set(pos, Blocks.AIR.defaultBlockState());
			}
			else {
				return BlockPos.TraversalNodeStatus.SKIP;
			}

			return BlockPos.TraversalNodeStatus.ACCEPT;
		});

		if (count > 1) {
			sandbox.set(start, Blocks.WET_SPONGE.defaultBlockState());
		}
	}

	private static void spawnGolem(PreviewSandbox sandbox, BlockPos pos, CarvedPumpkinBlockInvoker pumpkin) {
		BlockPattern.BlockPatternMatch match = pumpkin.lucidity$getOrCreateSnowGolemFull().find(sandbox.view, pos);
		if (match == null) {
			match = pumpkin.lucidity$getOrCreateIronGolemFull().find(sandbox.view, pos);
		}

		if (match != null) {
			clear(sandbox, match);
			return;
		}

		match = pumpkin.lucidity$getOrCreateCopperGolemFull().find(sandbox.view, pos);
		if (match != null) {
			BlockPos copper = match.getBlock(0, 1, 0).getPos();
			BlockState copperState = match.getBlock(0, 1, 0).getState();
			Direction facing = match.getBlock(0, 0, 0).getState().getValue(BlockStateProperties.HORIZONTAL_FACING);
			clear(sandbox, match);
			sandbox.set(copper, CopperChestBlock.getFromCopperBlock(copperState.getBlock(), facing, sandbox.level, copper));
		}
	}

	private static void clear(PreviewSandbox sandbox, BlockPattern.BlockPatternMatch match) {
		for (int x = 0; x < match.getWidth(); x++) {
			for (int y = 0; y < match.getHeight(); y++) {
				sandbox.set(match.getBlock(x, y, 0).getPos(), Blocks.AIR.defaultBlockState());
			}
		}
	}

	private static void updateTripwireSource(PreviewSandbox sandbox, BlockPos pos, BlockState wire) {
		for (Direction direction : new Direction[]{Direction.SOUTH, Direction.WEST}) {
			for (int i = 1; i < TRIPWIRE_REACH; i++) {
				BlockPos test = pos.relative(direction, i);
				BlockState state = sandbox.get(test);
				if (state.is(Blocks.TRIPWIRE_HOOK)) {
					if (state.getValue(BlockStateProperties.HORIZONTAL_FACING) == direction.getOpposite()) {
						calculateHook(sandbox, test, state, i, wire);
					}
					break;
				}

				if (!state.is(Blocks.TRIPWIRE)) {
					break;
				}
			}
		}
	}

	private static void calculateHook(PreviewSandbox sandbox, BlockPos pos, BlockState state, int wireSource, BlockState wireSourceState) {
		Direction direction = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
		boolean wasAttached = state.getValue(BlockStateProperties.ATTACHED);
		boolean attached = true;
		boolean powered = false;
		int receiver = 0;
		BlockState[] wires = new BlockState[TRIPWIRE_REACH];

		for (int i = 1; i < TRIPWIRE_REACH; i++) {
			BlockState wire = sandbox.get(pos.relative(direction, i));
			if (wire.is(Blocks.TRIPWIRE_HOOK)) {
				if (wire.getValue(BlockStateProperties.HORIZONTAL_FACING) == direction.getOpposite()) {
					receiver = i;
				}
				break;
			}

			if (!wire.is(Blocks.TRIPWIRE) && i != wireSource) {
				attached = false;
			}
			else {
				if (i == wireSource) {
					wire = MoreObjects.firstNonNull(wireSourceState, wire);
				}

				boolean armed = !wire.getValue(BlockStateProperties.DISARMED);
				powered |= armed && wire.getValue(BlockStateProperties.POWERED);
				wires[i] = wire;
				if (i == wireSource) {
					attached &= armed;
				}
			}
		}

		attached &= receiver > 1;
		powered &= attached;
		BlockState hook = state.getBlock().defaultBlockState().trySetValue(BlockStateProperties.ATTACHED, attached).trySetValue(BlockStateProperties.POWERED, powered);
		if (receiver > 0) {
			sandbox.set(pos.relative(direction, receiver), hook.setValue(BlockStateProperties.HORIZONTAL_FACING, direction.getOpposite()));
		}

		sandbox.set(pos, hook.setValue(BlockStateProperties.HORIZONTAL_FACING, direction));
		if (wasAttached != attached) {
			for (int i = 1; i < receiver; i++) {
				BlockPos test = pos.relative(direction, i);
				BlockState current = sandbox.get(test);
				if (wires[i] != null && (current.is(Blocks.TRIPWIRE) || current.is(Blocks.TRIPWIRE_HOOK))) {
					sandbox.set(test, wires[i].trySetValue(BlockStateProperties.ATTACHED, attached));
				}
			}
		}
	}
}
