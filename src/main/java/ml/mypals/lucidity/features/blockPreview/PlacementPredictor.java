package ml.mypals.lucidity.features.blockPreview;

import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.mixin.features.blockPreview.BlockItemInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class PlacementPredictor {
	private PlacementPredictor() {
	}

	public record Prediction(Map<BlockPos, BlockState> placed, Map<BlockPos, BlockState> removed) {
		public static final Prediction EMPTY = new Prediction(Map.of(), Map.of());
	}

	public static Prediction predict(Level level, Player player, InteractionHand hand, BlockHitResult hit, boolean others) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(stack.getItem() instanceof BlockItem item) || !item.getBlock().isEnabled(level.enabledFeatures())) {
			return Prediction.EMPTY;
		}

		BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
		if (!context.canPlace()) {
			return Prediction.EMPTY;
		}

		context = item.updatePlacementContext(context);
		if (context == null) {
			return Prediction.EMPTY;
		}

		BlockState placed = ((BlockItemInvoker) item).lucidity$getPlacementState(context);
		if (placed == null) {
			return Prediction.EMPTY;
		}

		BlockPos pos = context.getClickedPos();
		BlockItemStateProperties properties = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
		if (!properties.isEmpty()) {
			placed = properties.apply(placed);
		}

		Map<BlockPos, BlockState> parts = new LinkedHashMap<>();
		parts.put(pos, placed);
		addOtherParts(level, pos, placed, parts);

		PreviewSandbox sandbox = new PreviewSandbox(level);
		parts.forEach(sandbox::set);
		try {
			PlacementEffects.onPlace(sandbox, pos);
			updateShapes(sandbox, Set.copyOf(sandbox.changed().keySet()));
			PlacementEffects.afterPlace(sandbox, pos);
			RedstonePreview.settle(sandbox);
		}
		catch (RuntimeException exception) {
			if (!warned) {
				warned = true;
				Lucidity.LOGGER.warn("Placement preview could not follow every update of {}", placed, exception);
			}
		}

		return sandbox.prediction(at -> others || parts.containsKey(at));
	}

	private static boolean warned;

	private static void updateShapes(PreviewSandbox sandbox, Set<BlockPos> sources) {
		RandomSource random = RandomSource.create(0);
		Set<BlockPos> neighbors = new LinkedHashSet<>();
		for (BlockPos source : sources) {
			for (Direction direction : Direction.values()) {
				BlockPos neighbor = source.relative(direction);
				if (sources.contains(neighbor)) {
					continue;
				}

				BlockState before = sandbox.get(neighbor);
				BlockState after = before.updateShape(sandbox.view, PreviewLevel.NO_TICKS, neighbor, direction.getOpposite(), source, sandbox.get(source), random);
				if (after != before) {
					sandbox.set(neighbor, after);
					neighbors.add(neighbor);
				}
			}
		}

		for (BlockPos neighbor : neighbors) {
			for (Direction direction : Direction.values()) {
				BlockPos source = neighbor.relative(direction);
				if (!sources.contains(source)) {
					continue;
				}

				BlockState before = sandbox.get(source);
				BlockState after = before.updateShape(sandbox.view, PreviewLevel.NO_TICKS, source, direction.getOpposite(), neighbor, sandbox.get(neighbor), random);
				if (after != before) {
					sandbox.set(source, after);
				}
			}
		}
	}

	private static void addOtherParts(Level level, BlockPos pos, BlockState placed, Map<BlockPos, BlockState> result) {
		if (placed.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && placed.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER) {
			BlockPos above = pos.above();
			BlockState upper = placed.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
			if (upper.hasProperty(BlockStateProperties.WATERLOGGED)) {
				upper = upper.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(above).getType() == Fluids.WATER);
			}

			result.put(above, upper);
		}

		if (placed.hasProperty(BlockStateProperties.BED_PART) && placed.getValue(BlockStateProperties.BED_PART) == BedPart.FOOT) {
			result.put(pos.relative(placed.getValue(BlockStateProperties.HORIZONTAL_FACING)), placed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD));
		}
	}
}
