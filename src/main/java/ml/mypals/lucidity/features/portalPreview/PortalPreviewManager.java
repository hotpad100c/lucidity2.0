package ml.mypals.lucidity.features.portalPreview;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.selectiverendering.render.hiding.RetainedTerrain;
import ml.mypals.lucidity.selectiverendering.render.hiding.ShaderPackState;
import ml.mypals.lucidity.utils.LucidityMiscHelpers;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class PortalPreviewManager {
	private static final int RECAPTURE_TICKS = 100;
	private static final int DEPARTURE_GRACE_TICKS = 40;
	private static final int ARRIVAL_TIMEOUT_TICKS = 600;
	private static final int PORTAL_SPAN = 21;

	private record Departure(String world, PortalSnapshot snapshot, ClientLevel level, int capturedAt, int lastInside) {
	}

	private static final class Preview {
		final UUID id = UUID.randomUUID();
		final PortalSnapshot.Key portal;
		@Nullable
		CompletableFuture<PortalPreviewBaker.Baked> job;
		@Nullable
		PortalPreviewBaker.Baked baked;
		long changedAt = -1;
		float startLevel;
		boolean fadingOut;

		Preview(PortalSnapshot.Key portal) {
			this.portal = portal;
		}

		boolean shown() {
			return changedAt >= 0;
		}

		float level() {
			if (!shown()) {
				return 0.0F;
			}

			float fade = LucidityConfigs.Generic.PORTAL_PREVIEW_FADE_SECONDS.getFloatValue();
			float progress = fade <= 0 ? 1.0F : (System.nanoTime() - changedAt) / 1.0E9F / fade;
			return fadingOut ? Math.max(0.0F, startLevel - progress) : Math.min(1.0F, startLevel + progress);
		}

		void fade(boolean out) {
			startLevel = level();
			fadingOut = out;
			changedAt = System.nanoTime();
		}

		int alpha() {
			float level = ShaderPackState.active() ? 1.0F : level();
			return Math.round(255 * LucidityConfigs.Generic.PORTAL_PREVIEW_ALPHA.getFloatValue() * level);
		}

		void reveal() {
			if (baked == null) {
				return;
			}

			float radius = ShaderPackState.active() ? level() * baked.maxDistance() : Float.MAX_VALUE;
			boolean changed = false;
			for (PortalPreviewBaker.Cell cell : baked.cells()) {
				changed |= cell.reveal(radius);
			}

			if (!changed) {
				return;
			}

			List<RetainedTerrain.External> sources = new ArrayList<>();
			for (PortalPreviewBaker.Cell cell : baked.cells()) {
				if (cell.current() != null) {
					sources.add(cell.current());
				}
			}

			RetainedTerrain.putExternal(id, sources, this::alpha, true);
		}
	}

	@Nullable
	private static Departure departure;
	@Nullable
	private static Departure arrivalFrom;
	private static int arrivalStart;
	@Nullable
	private static PortalFrame arrivalFrame;
	@Nullable
	private static ClientLevel lastLevel;
	@Nullable
	private static Preview preview;
	private static final Set<BlockPos> REMOVED_PORTAL_BLOCKS = new HashSet<>();
	private static final LongSet LOADED_CHUNKS = new LongOpenHashSet();
	private static int ticks;
	private static boolean useReleased = true;

	private PortalPreviewManager() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(PortalPreviewManager::tick);
		UseBlockCallback.EVENT.register(PortalPreviewManager::onUse);
		ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
			if (enabled() && LucidityConfigs.Generic.PORTAL_PREVIEW_DELETE_BROKEN.getBooleanValue()) {
				LOADED_CHUNKS.add(chunkKey(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ()));
			}
		});
	}

	private static boolean enabled() {
		return FeatureToggle.NETHER_PORTAL_PREVIEW.getBooleanValue();
	}

	public static void onBlockChanged(BlockPos pos, boolean wasPortal, boolean isPortal) {
		if (wasPortal && !isPortal && enabled()) {
			REMOVED_PORTAL_BLOCKS.add(pos.immutable());
		}
	}

	private static void tick(Minecraft minecraft) {
		ticks++;
		if (!minecraft.options.keyUse.isDown()) {
			useReleased = true;
		}

		ClientLevel level = minecraft.level;
		if (level != lastLevel) {
			onLevelChanged(lastLevel, level);
			lastLevel = level;
		}

		if (level == null || minecraft.player == null || !enabled()) {
			hide();
			departure = null;
			arrivalFrom = null;
			REMOVED_PORTAL_BLOCKS.clear();
			LOADED_CHUNKS.clear();
			return;
		}

		String world = PortalPreviewStorage.worldFolder(minecraft);
		if (world == null) {
			return;
		}

		trackDeparture(minecraft, level, world);
		trackArrival(minecraft, level, world);
		updatePreview(minecraft, level);
		checkRemovedPortals(level, world);
	}

	private static void onLevelChanged(@Nullable ClientLevel previous, @Nullable ClientLevel next) {
		hide();
		REMOVED_PORTAL_BLOCKS.clear();
		LOADED_CHUNKS.clear();

		Departure left = departure;
		Departure pending = arrivalFrom;
		departure = null;
		arrivalFrom = null;
		arrivalFrame = null;
		if (next == null) {
			return;
		}

		String arrived = PortalSnapshot.dimensionOf(next);
		if (left != null && previous != null && left.level() == previous && ticks - left.lastInside() <= DEPARTURE_GRACE_TICKS
			&& !PortalSnapshot.dimensionOf(previous).equals(arrived)) {
			arrivalFrom = left;
			arrivalStart = ticks;
		}
		else if (pending != null && !pending.snapshot().dimension.equals(arrived)) {
			arrivalFrom = pending;
		}
	}

	private static int radius() {
		return LucidityConfigs.Generic.PORTAL_PREVIEW_RADIUS.getIntegerValue();
	}

	private static void trackDeparture(Minecraft minecraft, ClientLevel level, String world) {
		PortalFrame frame = PortalFrame.touching(level, minecraft.player.getBoundingBox());
		if (frame == null) {
			return;
		}

		Departure known = departure;
		boolean fresh = known != null && known.level() == level && known.snapshot().frame.equals(frame)
			&& known.snapshot().radius == radius() && ticks - known.capturedAt() < RECAPTURE_TICKS;
		if (fresh) {
			departure = new Departure(known.world(), known.snapshot(), level, known.capturedAt(), ticks);
			return;
		}

		if (chunksLoaded(level, frame, radius())) {
			departure = new Departure(world, PortalSnapshot.capture(level, frame, radius()), level, ticks, ticks);
		}
		else if (known != null && known.level() == level && known.snapshot().frame.equals(frame)) {
			departure = new Departure(known.world(), known.snapshot(), level, known.capturedAt(), ticks);
		}
	}

	private static void trackArrival(Minecraft minecraft, ClientLevel level, String world) {
		Departure from = arrivalFrom;
		if (from == null) {
			return;
		}

		if (ticks - arrivalStart > ARRIVAL_TIMEOUT_TICKS || !from.world().equals(world)) {
			arrivalFrom = null;
			return;
		}

		PortalFrame touched = PortalFrame.touching(level, minecraft.player.getBoundingBox().inflate(1.0));
		if (touched != null) {
			arrivalFrame = touched;
		}

		PortalFrame frame = arrivalFrame == null ? null : PortalFrame.find(level, arrivalFrame.min());
		if (frame == null || !chunksLoaded(level, frame, from.snapshot().radius)) {
			return;
		}

		PortalSnapshot there = from.snapshot();
		PortalSnapshot here = PortalSnapshot.capture(level, frame, there.radius);
		there.partner = here.key();
		here.partner = there.key();
		PortalPreviewStorage.save(world, there);
		PortalPreviewStorage.save(world, here);
		arrivalFrom = null;
	}

	private static boolean chunksLoaded(Level level, PortalFrame frame, int radius) {
		int minX = SectionPos.blockToSectionCoord((int) Math.floor(frame.centerX() - radius));
		int maxX = SectionPos.blockToSectionCoord((int) Math.ceil(frame.centerX() + radius));
		int minZ = SectionPos.blockToSectionCoord((int) Math.floor(frame.centerZ() - radius));
		int maxZ = SectionPos.blockToSectionCoord((int) Math.ceil(frame.centerZ() + radius));

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!level.hasChunk(x, z)) {
					return false;
				}
			}
		}

		return true;
	}

	private static InteractionResult onUse(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (!level.isClientSide() || hand != InteractionHand.MAIN_HAND || !enabled()
			|| !player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()
			|| !level.getBlockState(hit.getBlockPos()).is(Blocks.NETHER_PORTAL)) {
			return InteractionResult.PASS;
		}

		if (useReleased) {
			useReleased = false;
			toggle(player, (ClientLevel) level, hit.getBlockPos());
		}

		return InteractionResult.FAIL;
	}

	private static void toggle(Player player, ClientLevel level, BlockPos pos) {
		PortalFrame frame = PortalFrame.find(level, pos);
		if (frame == null) {
			return;
		}

		PortalSnapshot.Key key = new PortalSnapshot.Key(PortalSnapshot.dimensionOf(level), frame.min());
		Preview shown = preview;
		if (shown != null && shown.portal.equals(key) && shown.shown()) {
			shown.fade(!shown.fadingOut);
			return;
		}

		hide();
		if (shown != null && shown.portal.equals(key)) {
			return;
		}

		String world = PortalPreviewStorage.worldFolder(Minecraft.getInstance());
		if (world == null || !PortalPreviewStorage.keys(world, key.dimension()).contains(key.min())) {
			LucidityMiscHelpers.overlayMessage(player, Component.translatable("lucidity.portal_preview.no_record"));
			return;
		}

		Preview next = new Preview(key);
		next.job = CompletableFuture.supplyAsync(() -> {
			PortalSnapshot here = PortalPreviewStorage.load(world, key);
			if (here == null || here.partner == null) {
				return null;
			}

			PortalSnapshot there = PortalPreviewStorage.load(world, here.partner);
			return there == null ? null : PortalPreviewBaker.bake(there, frame, next.id, level);
		}, PortalPreviewStorage.IO);
		preview = next;
	}

	private static void updatePreview(Minecraft minecraft, ClientLevel level) {
		Preview current = preview;
		if (current == null) {
			return;
		}

		if (!level.getBlockState(current.portal.min()).is(Blocks.NETHER_PORTAL)) {
			hide();
			return;
		}

		if (current.fadingOut && current.level() <= 0.0F) {
			hide();
			return;
		}

		if (current.job != null && current.job.isDone()) {
			try {
				current.baked = current.job.join();
			}
			catch (RuntimeException exception) {
				Lucidity.LOGGER.warn("Failed to bake portal preview", exception);
			}

			current.job = null;
			if (current.baked == null) {
				preview = null;
				LucidityMiscHelpers.overlayMessage(minecraft.player, Component.translatable("lucidity.portal_preview.no_record"));
				return;
			}

			current.changedAt = System.nanoTime();
		}

		current.reveal();
	}

	private static void hide() {
		Preview current = preview;
		preview = null;
		if (current == null) {
			return;
		}

		if (current.job != null) {
			current.job.cancel(false);
		}

		RetainedTerrain.removeExternal(current.id);
	}

	private static void checkRemovedPortals(ClientLevel level, String world) {
		if (REMOVED_PORTAL_BLOCKS.isEmpty() && LOADED_CHUNKS.isEmpty()) {
			return;
		}

		if (!LucidityConfigs.Generic.PORTAL_PREVIEW_DELETE_BROKEN.getBooleanValue()) {
			REMOVED_PORTAL_BLOCKS.clear();
			LOADED_CHUNKS.clear();
			return;
		}

		String dimension = PortalSnapshot.dimensionOf(level);
		for (BlockPos key : List.copyOf(PortalPreviewStorage.keys(world, dimension))) {
			if (!near(key) || !level.hasChunk(SectionPos.blockToSectionCoord(key.getX()), SectionPos.blockToSectionCoord(key.getZ()))
				|| level.getBlockState(key).is(Blocks.NETHER_PORTAL)) {
				continue;
			}

			PortalPreviewStorage.delete(world, new PortalSnapshot.Key(dimension, key));
		}

		REMOVED_PORTAL_BLOCKS.clear();
		LOADED_CHUNKS.clear();
	}

	private static long chunkKey(int blockX, int blockZ) {
		return (long) SectionPos.blockToSectionCoord(blockX) << 32 | (SectionPos.blockToSectionCoord(blockZ) & 0xFFFFFFFFL);
	}

	private static boolean near(BlockPos key) {
		if (LOADED_CHUNKS.contains(chunkKey(key.getX(), key.getZ()))) {
			return true;
		}

		for (BlockPos pos : REMOVED_PORTAL_BLOCKS) {
			if (pos.getX() >= key.getX() && pos.getX() < key.getX() + PORTAL_SPAN
				&& pos.getY() >= key.getY() && pos.getY() < key.getY() + PORTAL_SPAN
				&& pos.getZ() >= key.getZ() && pos.getZ() < key.getZ() + PORTAL_SPAN) {
				return true;
			}
		}

		return false;
	}
}
