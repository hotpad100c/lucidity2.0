package ml.mypals.lucidity.selectiverendering.config.entrypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ml.mypals.lucidity.LucidityModInfo;
import ml.mypals.lucidity.selectiverendering.SelectiveRendering;
import ml.mypals.lucidity.selectiverendering.SelectiveRenderingManager.Mode;
import ml.mypals.lucidity.selectiverendering.SelectiveRenderingManager;
import ml.mypals.lucidity.selectiverendering.config.presets.Preset;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** 磁盘配置的数据结构及读写入口；字段名对应 JSON 键。 */
public final class ModConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger(SelectiveRendering.MOD_ID);
	/** 和 Lucidity 共用同一份配置文件，数据落在这个顶层键下。 */
	private static final String FILE_NAME = LucidityModInfo.MOD_ID + ".json";
	private static final String SECTION_KEY = "SelectiveRendering";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static final int VERSION = 4;

	private static final long SAVE_DELAY_MS = 300L;

	private static final Object SAVE_LOCK = new Object();

	private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(runnable -> {
		Thread thread = new Thread(runnable, SelectiveRendering.MOD_ID + "-config-save");
		thread.setDaemon(true);
		return thread;
	});

	private static String pendingJson;

	private static String writtenJson;

	private static ModConfig instance = new ModConfig();

	static {
		Runtime.getRuntime().addShutdownHook(new Thread(ModConfig::writePending, SelectiveRendering.MOD_ID + "-config-shutdown"));
	}

	public int version = VERSION;

	public Mode mode = Mode.OFF;
	/** 透明度百分比：100 为完全隐藏，0 为不透明。 */
	public int transparency = 50;
	public List<String> rules = new ArrayList<>();

	/** 反转淡化条件，保留命中的方块并淡化其余方块。 */
	public boolean invert = SelectiveRenderingManager.DEFAULT_INVERT;

	/** 记录器名单，独立于渲染名单。 */
	public List<String> recorded = new ArrayList<>();

	public SelectiveRenderingManager.RecordMode recordMode = SelectiveRenderingManager.DEFAULT_RECORD_MODE;

	public SelectiveRenderingManager.RecordApplyMode recordApplyMode = SelectiveRenderingManager.DEFAULT_RECORD_APPLY_MODE;

	/** 角点坐标 [x,y,z]，null 表示未设置。 */
	public int[] regionPos1 = null;
	/** 角点坐标 [x,y,z]，null 表示未设置。 */
	public int[] regionPos2 = null;

	public List<RegionEntry> regionEntries = new ArrayList<>();

	public List<Preset> presets = new ArrayList<>();

	/** MaLiLib 序列化的快捷键配置。 */
	public JsonObject hotkeys = null;

	/** 旧版字段，仅用于迁移到 rules。 */
	public transient List<String> blocks = null;

	public String wand = "minecraft:breeze_rod";

	public boolean fullBright = SelectiveRenderingManager.DEFAULT_FULL_BRIGHT;
	public boolean buildHiddenMesh = SelectiveRenderingManager.DEFAULT_BUILD_HIDDEN_MESH;

	public boolean passThrough = SelectiveRenderingManager.DEFAULT_PASS_THROUGH;

	private ModConfig() {
	}

	/** 单个选区的落盘形式。 */
	public static final class RegionEntry {
		/** 每个范围 [minX,minY,minZ,maxX,maxY,maxZ] */
		public List<int[]> areas = new ArrayList<>();
		/** RGB，没有时读取时随机分配 */
		public Integer color;
		/** 旧版只有一个范围时的写法，只读取 */
		public int[] box;
		public boolean blocks = true;
		public boolean entities = false;
		public boolean particles = false;
		public List<String> rules = new ArrayList<>();
		public List<String> entityTypes = new ArrayList<>();
		public List<String> particleTypes = new ArrayList<>();
		/** -1 跟随全局，0..255 为这个选区自己的 alpha */
		public int alphaOverride = -1;
		public int offsetX;
		public int offsetY;
		public int offsetZ;
	}

	public static ModConfig get() {
		return instance;
	}

	/**
	 * 从 lucidity.json 的 SelectiveRendering 键读取。如果这个键不存在，但旧版独立的
	 * selective_rendering.json 还在（升级前的数据），改读那个文件做一次性迁移——旧文件不会被
	 * 删除，下次保存会把数据写进 lucidity.json，之后旧文件就是个没用的残留，可以手动删掉。
	 */
	public static void load() {
		JsonObject root = readRoot();
		JsonElement section = root != null ? root.get(SECTION_KEY) : null;

		if (section == null) {
			loadFromLegacyFile();
			return;
		}

		try {
			ModConfig loaded = GSON.fromJson(section, ModConfig.class);
			if (loaded != null) {
				migrate(loaded);
				instance = loaded;
			}
		} catch (Exception e) {
			LOGGER.error("Could not read {} section from {}, keeping defaults", SECTION_KEY, FILE_NAME, e);
		}
	}

	private static void loadFromLegacyFile() {
		Path legacy = FabricLoader.getInstance().getConfigDir().resolve(SelectiveRendering.MOD_ID + ".json");
		if (!Files.isRegularFile(legacy)) {
			return;
		}

		try (Reader reader = Files.newBufferedReader(legacy, StandardCharsets.UTF_8)) {
			ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
			if (loaded != null) {
				migrate(loaded);
				instance = loaded;
				LOGGER.info("Migrated settings from legacy {} into {}; the old file can be deleted", legacy.getFileName(), FILE_NAME);
			}
		} catch (Exception e) {
			LOGGER.error("Could not read legacy {}, keeping defaults", legacy.getFileName(), e);
		}
	}

	/** 迁移旧版字段并补齐空集合。 */
	private static void migrate(ModConfig config) {
		if (config.version < VERSION && config.rules == null) {
			config.rules = config.blocks == null ? new ArrayList<>() : config.blocks;
		}

		if (config.presets == null) {
			config.presets = new ArrayList<>();
		}

		if (config.recorded == null) {
			config.recorded = new ArrayList<>();
		}

		if (config.rules == null) {
			config.rules = new ArrayList<>();
		}

		if (config.regionEntries == null) {
			config.regionEntries = new ArrayList<>();
		}

		if (config.hotkeys != null && !config.hotkeys.isJsonObject()) {
			config.hotkeys = null;
		}

		config.blocks = null;
		config.version = VERSION;
	}

	/** 请求后台保存，合并防抖窗口内的重复请求。 */
	public static void save() {
		String json;

		synchronized (SAVE_LOCK) {
			json = GSON.toJson(instance);

			if (json.equals(pendingJson) || json.equals(writtenJson)) {
				return;
			}

			pendingJson = json;
		}

		SCHEDULER.schedule(ModConfig::writePending, SAVE_DELAY_MS, TimeUnit.MILLISECONDS);
	}

	/** 立即写入待保存内容，阻塞至完成。 */
	public static void flush() {
		writePending();
	}

	/**
	 * 把 SelectiveRendering 键合并进当前磁盘上的 lucidity.json 再整体写回（临时文件 + 原子替换），
	 * 这样不会覆盖 Lucidity 自己那部分设置在这之间写入的内容。
	 */
	private static void writePending() {
		String json;

		synchronized (SAVE_LOCK) {
			json = pendingJson;
			pendingJson = null;

			if (json == null || json.equals(writtenJson)) {
				return;
			}
		}

		try {
			Path path = path();
			Files.createDirectories(path.getParent());

			JsonObject root = readRoot();
			if (root == null) {
				root = new JsonObject();
			}
			root.add(SECTION_KEY, JsonParser.parseString(json));

			Path temp = Files.createTempFile(path.getParent(), FILE_NAME, ".tmp");

			try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				writer.write(GSON.toJson(root));
			}

			try {
				Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
			}

			synchronized (SAVE_LOCK) {
				writtenJson = json;
			}
		} catch (IOException e) {
			LOGGER.error("Could not write {}", FILE_NAME, e);
		}
	}

	private static JsonObject readRoot() {
		Path path = path();
		if (!Files.isRegularFile(path)) {
			return null;
		}

		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			JsonElement element = JsonParser.parseReader(reader);
			return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
		} catch (Exception e) {
			LOGGER.error("Could not read {}", FILE_NAME, e);
			return null;
		}
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}
}
