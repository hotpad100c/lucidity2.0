package ml.mypals.lucidity.features.blockPreview;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRule;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

final class PreviewSandbox {
	final Level level;
	final LevelReader view;
	private final Long2ObjectMap<BlockState> overlay = new Long2ObjectOpenHashMap<>();
	private final Map<BlockPos, BlockState> changed = new LinkedHashMap<>();
	private final Map<BlockPos, BlockState> removed = new LinkedHashMap<>();

	PreviewSandbox(Level level) {
		this.level = level;
		this.view = PreviewLevel.of(level, overlay);
	}

	BlockState get(BlockPos pos) {
		return view.getBlockState(pos);
	}

	void set(BlockPos pos, BlockState state) {
		BlockState old = get(pos);
		if (old == state) {
			return;
		}

		BlockPos key = pos.immutable();
		if (state.isAir() && !old.isAir()) {
			removed.putIfAbsent(key, old);
		}
		else if (!state.isAir()) {
			removed.remove(key);
		}

		overlay.put(key.asLong(), state);
		changed.put(key, state);
	}

	Map<BlockPos, BlockState> changed() {
		return changed;
	}

	<T> T gameRule(GameRule<T> rule) {
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		ServerLevel serverLevel = server == null ? null : server.getLevel(level.dimension());
		return serverLevel == null ? rule.defaultValue() : serverLevel.getGameRules().get(rule);
	}

	PlacementPredictor.Prediction prediction(Predicate<BlockPos> include) {
		Map<BlockPos, BlockState> placed = new LinkedHashMap<>();
		changed.forEach((pos, state) -> {
			if (include.test(pos) && !state.isAir() && state != level.getBlockState(pos)) {
				placed.put(pos, state);
			}
		});

		Map<BlockPos, BlockState> gone = new LinkedHashMap<>();
		removed.forEach((pos, state) -> {
			if (include.test(pos)) {
				gone.put(pos, state);
			}
		});

		return new PlacementPredictor.Prediction(placed, gone);
	}
}
