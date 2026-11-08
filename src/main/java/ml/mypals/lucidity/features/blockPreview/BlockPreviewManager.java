package ml.mypals.lucidity.features.blockPreview;

import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs.Generic;
import ml.mypals.lucidity.config.VisualizerColors;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BlockPreviewManager {
	private static final int INVALIDATION_MARGIN = 6;
	private static final GhostLayer PLACEMENT = new GhostLayer(VisualizerColors.PLACEMENT_PREVIEW_COLOR, Generic.PLACEMENT_PREVIEW_SEE_THROUGH::getBooleanValue, false);
	private static final GhostLayer PLACEMENT_CHANGES = new GhostLayer(VisualizerColors.PLACEMENT_PREVIEW_COLOR, () -> true, false);
	private static final GhostLayer PLACEMENT_REMOVALS = new GhostLayer(VisualizerColors.PLACEMENT_PREVIEW_REMOVAL_COLOR, () -> true, false);
	private static final GhostLayer FLUID = new GhostLayer(VisualizerColors.FLUID_FLOW_PREVIEW_COLOR, Generic.FLUID_FLOW_PREVIEW_SEE_THROUGH::getBooleanValue, true);

	public record FluidSource(BlockPos pos, BlockState state, FlowingFluid fluid) {
	}

	private record FluidKey(Level level, FluidSource source, int maxBlocks, int radius) {
	}

	@Nullable
	private static FluidKey fluidKey;
	private static FluidFlowSimulator.Result fluidResult = FluidFlowSimulator.Result.EMPTY;
	private static boolean fluidDirty;
	private static int minX, minY, minZ, maxX, maxY, maxZ;

	private BlockPreviewManager() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(BlockPreviewManager::tick);
	}

	public static void onBlockChanged(BlockPos pos) {
		if (fluidKey != null && pos.getX() >= minX && pos.getX() <= maxX && pos.getY() >= minY && pos.getY() <= maxY
			&& pos.getZ() >= minZ && pos.getZ() <= maxZ) {
			fluidDirty = true;
		}
	}

	public static Map<BlockPos, BlockState> shownPlacement() {
		Map<BlockPos, BlockState> shown = new LinkedHashMap<>(PLACEMENT.shown());
		shown.putAll(PLACEMENT_CHANGES.shown());
		return shown;
	}

	public static Map<BlockPos, BlockState> shownRemovals() {
		return PLACEMENT_REMOVALS.shown();
	}

	public static Map<BlockPos, BlockState> shownFluid() {
		return FLUID.shown();
	}

	public static FluidFlowSimulator.Result lastFluidResult() {
		return fluidResult;
	}

	private static void tick(Minecraft minecraft) {
		Player player = minecraft.player;
		Level level = minecraft.level;
		BlockHitResult hit = minecraft.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK ? block : null;
		if (level == null || player == null || player.isSpectator() || hit == null) {
			hidePlacement();
			hideFluid();
			return;
		}

		updatePlacement(level, player, hit);
		updateFluid(level, player, hit);
	}

	private static void updatePlacement(Level level, Player player, BlockHitResult hit) {
		InteractionHand hand = placementHand(player);
		if (!FeatureToggle.PLACEMENT_PREVIEW.getBooleanValue() || hand == null || !mayUse(level, player, hit, player.getItemInHand(hand))) {
			hidePlacement();
			return;
		}

		PlacementPredictor.Prediction prediction = PlacementPredictor.predict(level, player, hand, hit, Generic.PLACEMENT_PREVIEW_NEIGHBORS.getBooleanValue());
		Map<BlockPos, BlockState> fresh = new LinkedHashMap<>();
		Map<BlockPos, BlockState> changes = new LinkedHashMap<>();
		prediction.placed().forEach((pos, state) -> (level.getBlockState(pos).canBeReplaced() ? fresh : changes).put(pos, state));
		PLACEMENT.show(level, fresh);
		PLACEMENT_CHANGES.show(level, changes);
		PLACEMENT_REMOVALS.show(level, prediction.removed());
	}

	private static void hidePlacement() {
		PLACEMENT.hide();
		PLACEMENT_CHANGES.hide();
		PLACEMENT_REMOVALS.hide();
	}

	@Nullable
	private static InteractionHand placementHand(Player player) {
		ItemStack main = player.getMainHandItem();
		if (main.getItem() instanceof BlockItem) {
			return InteractionHand.MAIN_HAND;
		}

		return !(main.getItem() instanceof BucketItem) && player.getOffhandItem().getItem() instanceof BlockItem ? InteractionHand.OFF_HAND : null;
	}

	private static boolean mayUse(Level level, Player player, BlockHitResult hit, ItemStack stack) {
		return level.mayInteract(player, hit.getBlockPos()) && player.mayUseItemAt(hit.getBlockPos().relative(hit.getDirection()), hit.getDirection(), stack);
	}

	private static void updateFluid(Level level, Player player, BlockHitResult hit) {
		FluidSource source = FeatureToggle.FLUID_FLOW_PREVIEW.getBooleanValue() ? fluidSource(level, player, hit) : null;
		if (source == null) {
			hideFluid();
			return;
		}

		FluidKey key = new FluidKey(level, source, Generic.FLUID_FLOW_PREVIEW_MAX_BLOCKS.getIntegerValue(), Generic.FLUID_FLOW_PREVIEW_RADIUS.getIntegerValue());
		if (!key.equals(fluidKey) || fluidDirty) {
			fluidResult = FluidFlowSimulator.simulate(level, source.fluid(), source.pos(), source.state(), key.maxBlocks(), key.radius());
			fluidKey = key;
			fluidDirty = false;
			bound(source.pos(), fluidResult.changed());
		}

		FLUID.show(level, fluidResult.changed());
	}

	private static void hideFluid() {
		FLUID.hide();
		fluidKey = null;
		fluidResult = FluidFlowSimulator.Result.EMPTY;
	}

	private static void bound(BlockPos source, Map<BlockPos, BlockState> cells) {
		minX = maxX = source.getX();
		minY = maxY = source.getY();
		minZ = maxZ = source.getZ();
		for (BlockPos pos : cells.keySet()) {
			minX = Math.min(minX, pos.getX());
			minY = Math.min(minY, pos.getY());
			minZ = Math.min(minZ, pos.getZ());
			maxX = Math.max(maxX, pos.getX());
			maxY = Math.max(maxY, pos.getY());
			maxZ = Math.max(maxZ, pos.getZ());
		}

		minX -= INVALIDATION_MARGIN;
		minY -= INVALIDATION_MARGIN;
		minZ -= INVALIDATION_MARGIN;
		maxX += INVALIDATION_MARGIN;
		maxY += INVALIDATION_MARGIN;
		maxZ += INVALIDATION_MARGIN;
	}

	@Nullable
	public static FluidSource fluidSource(Level level, Player player, BlockHitResult hit) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof BucketItem)) {
			stack = player.getOffhandItem();
		}

		if (!(stack.getItem() instanceof BucketItem bucket) || !(bucket.getContent() instanceof FlowingFluid fluid) || !mayUse(level, player, hit, stack)) {
			return null;
		}

		BlockPos clicked = hit.getBlockPos();
		BlockPos pos = level.getBlockState(clicked).getBlock() instanceof LiquidBlockContainer && bucket.getContent() == Fluids.WATER
			? clicked : clicked.relative(hit.getDirection());
		return resolve(level, player, pos, hit, fluid);
	}

	// Mirrors BucketItem.emptyContents without touching the world.
	@Nullable
	private static FluidSource resolve(Level level, Player player, BlockPos pos, @Nullable BlockHitResult hit, FlowingFluid fluid) {
		BlockState state = level.getBlockState(pos);
		boolean mayReplace = state.canBeReplaced(fluid);
		boolean placeLiquid = mayReplace || state.getBlock() instanceof LiquidBlockContainer container && container.canPlaceLiquid(player, level, pos, state, fluid);
		if (!state.isAir() && !(placeLiquid && (!player.isShiftKeyDown() || hit == null))) {
			return hit == null ? null : resolve(level, player, hit.getBlockPos().relative(hit.getDirection()), null, fluid);
		}

		if (fluid.is(FluidTags.WATER) && level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
			return null;
		}

		if (state.getBlock() instanceof LiquidBlockContainer && fluid == Fluids.WATER) {
			return state.hasProperty(BlockStateProperties.WATERLOGGED) ? new FluidSource(pos, state.setValue(BlockStateProperties.WATERLOGGED, true), fluid) : null;
		}

		return new FluidSource(pos, fluid.defaultFluidState().createLegacyBlock(), fluid);
	}
}
