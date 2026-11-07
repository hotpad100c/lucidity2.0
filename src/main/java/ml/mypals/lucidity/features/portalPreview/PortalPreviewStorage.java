package ml.mypals.lucidity.features.portalPreview;

import ml.mypals.lucidity.Lucidity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

public final class PortalPreviewStorage {
	static final ExecutorService IO = Executors.newSingleThreadExecutor(runnable -> {
		Thread thread = new Thread(runnable, "lucidity-portal-preview");
		thread.setDaemon(true);
		return thread;
	});

	private static final Map<Path, Set<BlockPos>> LISTINGS = new ConcurrentHashMap<>();

	private PortalPreviewStorage() {
	}

	@Nullable
	public static String worldFolder(Minecraft minecraft) {
		MinecraftServer server = minecraft.getSingleplayerServer();
		if (server != null) {
			Path name = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
			return name == null ? null : "singleplayer_" + sanitize(name.toString());
		}

		ServerData data = minecraft.getCurrentServer();
		return data == null ? null : "server_" + sanitize(data.ip);
	}

	private static String sanitize(String name) {
		return name.replaceAll("[^A-Za-z0-9._-]", "_");
	}

	private static Path dimensionFolder(String world, String dimension) {
		return FabricLoader.getInstance().getGameDir().resolve("lucidity").resolve("portal_preview").resolve(world).resolve(sanitize(dimension));
	}

	private static Path file(String world, PortalSnapshot.Key key) {
		BlockPos min = key.min();
		return dimensionFolder(world, key.dimension()).resolve(min.getX() + "_" + min.getY() + "_" + min.getZ() + ".nbt");
	}

	public static Set<BlockPos> keys(String world, String dimension) {
		return LISTINGS.computeIfAbsent(dimensionFolder(world, dimension), PortalPreviewStorage::list);
	}

	private static Set<BlockPos> list(Path folder) {
		Set<BlockPos> keys = ConcurrentHashMap.newKeySet();
		if (!Files.isDirectory(folder)) {
			return keys;
		}

		try (Stream<Path> files = Files.list(folder)) {
			files.forEach(path -> {
				String name = path.getFileName().toString();
				if (!name.endsWith(".nbt")) {
					return;
				}

				String[] parts = name.substring(0, name.length() - 4).split("_");
				if (parts.length != 3) {
					return;
				}

				try {
					keys.add(new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
				}
				catch (NumberFormatException ignored) {
				}
			});
		}
		catch (IOException exception) {
			Lucidity.LOGGER.warn("Failed to list portal previews in {}", folder, exception);
		}

		return keys;
	}

	public static void save(String world, PortalSnapshot snapshot) {
		PortalSnapshot.Key key = snapshot.key();
		keys(world, key.dimension()).add(key.min());
		CompoundTag tag = snapshot.write();

		IO.execute(() -> {
			Path path = file(world, key);
			try {
				Files.createDirectories(path.getParent());
				NbtIo.writeCompressed(tag, path);
			}
			catch (IOException exception) {
				Lucidity.LOGGER.warn("Failed to save portal preview {}", path, exception);
			}
		});
	}

	@Nullable
	public static PortalSnapshot load(String world, PortalSnapshot.Key key) {
		Path path = file(world, key);
		if (!Files.isRegularFile(path)) {
			return null;
		}

		try {
			return PortalSnapshot.read(NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap()));
		}
		catch (IOException | RuntimeException exception) {
			Lucidity.LOGGER.warn("Failed to read portal preview {}", path, exception);
			return null;
		}
	}

	public static void delete(String world, PortalSnapshot.Key key) {
		keys(world, key.dimension()).remove(key.min());

		IO.execute(() -> {
			try {
				Files.deleteIfExists(file(world, key));
			}
			catch (IOException exception) {
				Lucidity.LOGGER.warn("Failed to delete portal preview {}", key, exception);
			}
		});
	}
}
