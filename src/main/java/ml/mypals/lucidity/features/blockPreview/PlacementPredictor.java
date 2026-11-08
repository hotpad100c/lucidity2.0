package ml.mypals.lucidity.features.blockPreview;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PlacementPredictor {
	private PlacementPredictor() {
	}

	public static Map<BlockPos, BlockState> predict(Level level, Player player, InteractionHand hand, BlockHitResult hit, boolean neighbors) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(stack.getItem() instanceof BlockItem item) || !item.getBlock().isEnabled(level.enabledFeatures())) {
			return Map.of();
		}

		BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
		if (!context.canPlace()) {
			return Map.of();
		}

		context = item.updatePlacementContext(context);
		if (context == null) {
			return Map.of();
		}

		BlockState placed = ((BlockItemInvoker) item).lucidity$getPlacementState(context);
		if (placed == null) {
			return Map.of();
		}

		BlockPos pos = context.getClickedPos();
		BlockItemStateProperties properties = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
		if (!properties.isEmpty()) {
			placed = properties.apply(placed);
		}

		Map<BlockPos, BlockState> result = new LinkedHashMap<>();
		result.put(pos, placed);
		addOtherParts(level, pos, placed, result);

		Long2ObjectMap<BlockState> overlay = new Long2ObjectOpenHashMap<>();
		result.forEach((part, state) -> overlay.put(part.asLong(), state));
		LevelReader view = PreviewLevel.of(level, overlay);
		Map<BlockPos, BlockState> changed = new LinkedHashMap<>();
		if (placed.getBlock() instanceof BaseRailBlock) {
			Map<BlockPos, BlockState> written = new LinkedHashMap<>();
			RailPlacement.place(view, overlay, written, pos, level.hasNeighborSignal(pos));
			written.forEach((at, state) -> (result.containsKey(at) ? result : changed).put(at, state));
		}

		if (!neighbors) {
			return result;
		}

		RandomSource random = RandomSource.create(0);
		List<BlockPos> parts = List.copyOf(result.keySet());

		for (BlockPos part : parts) {
			for (Direction direction : Direction.values()) {
				BlockPos neighbor = part.relative(direction);
				if (result.containsKey(neighbor)) {
					continue;
				}

				BlockState before = view.getBlockState(neighbor);
				BlockState after = before.updateShape(view, PreviewLevel.NO_TICKS, neighbor, direction.getOpposite(), part, result.get(part), random);
				if (after != before) {
					changed.put(neighbor, after);
					overlay.put(neighbor.asLong(), after);
				}
			}
		}

		for (Map.Entry<BlockPos, BlockState> entry : changed.entrySet()) {
			for (BlockPos part : parts) {
				for (Direction direction : Direction.values()) {
					if (!part.relative(direction).equals(entry.getKey())) {
						continue;
					}

					BlockState before = result.get(part);
					BlockState after = before.updateShape(view, PreviewLevel.NO_TICKS, part, direction, entry.getKey(), entry.getValue(), random);
					if (after != before) {
						result.put(part, after);
						overlay.put(part.asLong(), after);
					}
				}
			}
		}

		result.putAll(changed);
		return result;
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
