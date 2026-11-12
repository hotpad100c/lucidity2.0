package ml.mypals.lucidity.config;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.*;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.KeybindSettings;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.JsonUtils;
import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.LucidityModInfo;
import ml.mypals.lucidity.features.messageToasts.MessageToastPosition;
import ml.mypals.lucidity.features.multiServerChat.MultiServerChat;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.gui.LucidityGuiConfigs;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LucidityConfigs implements IConfigHandler
{
    private static final String CONFIG_FILE_NAME = LucidityModInfo.MOD_ID + ".json";
    private static final int CONFIG_VERSION = 1;
    private static final String GENERIC_KEY = LucidityModInfo.MOD_ID+".config.generic";

    public static class Generic {
        public static final ConfigHotkey OPEN_CONFIG_GUI= new ConfigHotkey(
                "open_config",
                "X,V",
                KeybindSettings.RELEASE_EXCLUSIVE
        ).apply(GENERIC_KEY);
        public static final ConfigInteger SCULK_DETECT_RANGE= new ConfigInteger(
                "sculk_detect_range",
                18,
                0,
                32
        ).apply(GENERIC_KEY);
        public static final ConfigFloat FLUID_TRANSPARENCY = new ConfigFloat(
                "fluid_transparency",
                0.5f,
                0.0f,
                1.0f
        ).apply(GENERIC_KEY);

        public static final LucidityGuiConfigs.ExportableConfigStringList WORLD_EATER_MINE_HELPER_TARGETS = new LucidityGuiConfigs.ExportableConfigStringList(
                "world_eater_helper_target",
                ImmutableList.of(
                        "#c:clusters",
                        "#c:budding_blocks",
                        "#malilib:immovable_blocks",
                        "#malilib:ore_blocks",
                        "minecraft:kelp",
                        "minecraft:ancient_debris",
                        "%[waterlogged=true]",
                        "minecraft:kelp"
                )
        ).apply(GENERIC_KEY);
        public static final LucidityGuiConfigs.ConfigImportExportButtons EXPORT_WORLD_EATER_MINE_HELPER_TARGETS = new LucidityGuiConfigs.ConfigImportExportButtons(WORLD_EATER_MINE_HELPER_TARGETS).apply(GENERIC_KEY);
        public static final ConfigFloat WORLD_EATER_MINE_HELPER_HEIGHT = new ConfigFloat(
                "world_eater_helper_render_height",
                7f,
                0,Float.MAX_VALUE
        ).apply(GENERIC_KEY);

        public static final ConfigFloat INVISIBLE_ENTITY_ALPHA = new ConfigFloat(
                "invisible_entity_alpha",
                0.2f,
                0f,
                1f
        ).apply(GENERIC_KEY);

        public static final ConfigInteger TREE_GROWTH_SPACE_RANGE = new ConfigInteger(
                "tree_growth_space_range",
                16,
                1,
                64
        ).apply(GENERIC_KEY);

        public static final ConfigStringList BLOCK_TOOLTIP_ATTRIBUTES = new ConfigStringList(
                "block_tooltip_attributes",
                ImmutableList.of(
                        "mapColorProvider",
                        "collidable",
                        "soundGroup",
                        "luminance",
                        "resistance",
                        "hardness",
                        "toolRequired",
                        "randomTicks",
                        "slipperiness",
                        "velocityMultiplier",
                        "jumpVelocityMultiplier",
                        "lootTableKey",
                        "opaque",
                        "isAir",
                        "burnable",
                        "forceSolid",
                        "forceNotSolid",
                        "pistonBehavior",
                        "blockBreakParticles",
                        "instrument",
                        "replaceable",
                        "solidBlockPredicate",
                        "dynamicBounds",
                        "offsetter"
                )
        ).apply(GENERIC_KEY);


        public static final ConfigInteger PORTAL_PREVIEW_RADIUS = new ConfigInteger(
                "portal_preview_radius",
                20,
                4,
                32
        ).apply(GENERIC_KEY);
        public static final ConfigFloat PORTAL_PREVIEW_ALPHA = new ConfigFloat(
                "portal_preview_alpha",
                0.6f,
                0f,
                1f
        ).apply(GENERIC_KEY);
        public static final ConfigFloat PORTAL_PREVIEW_FADE_SECONDS = new ConfigFloat(
                "portal_preview_fade_seconds",
                1f,
                0f,
                10f
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean PORTAL_PREVIEW_DELETE_BROKEN = new ConfigBoolean(
                "portal_preview_delete_broken",
                false
        ).apply(GENERIC_KEY);

        public static final ConfigInteger ENHANCED_WORLD_BORDER_DISTANCE = new ConfigInteger(
                "enhanced_world_border_distance",
                32,
                1,
                256
        ).apply(GENERIC_KEY);
        public static final ConfigFloat ENHANCED_WORLD_BORDER_ALPHA = new ConfigFloat(
                "enhanced_world_border_alpha",
                1f,
                0f,
                1f
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean PLACEMENT_PREVIEW_NEIGHBORS = new ConfigBoolean(
                "placement_preview_neighbors",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean PLACEMENT_PREVIEW_SEE_THROUGH = new ConfigBoolean(
                "placement_preview_see_through",
                false
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean FLUID_FLOW_PREVIEW_SEE_THROUGH = new ConfigBoolean(
                "fluid_flow_preview_see_through",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigInteger FLUID_FLOW_PREVIEW_MAX_BLOCKS = new ConfigInteger(
                "fluid_flow_preview_max_blocks",
                2048,
                16,
                32768
        ).apply(GENERIC_KEY);
        public static final ConfigInteger FLUID_FLOW_PREVIEW_RADIUS = new ConfigInteger(
                "fluid_flow_preview_radius",
                32,
                1,
                128
        ).apply(GENERIC_KEY);
        public static final ConfigOptionList MESSAGE_TOAST_POSITION = new ConfigOptionList(
                "message_toast_position",
                MessageToastPosition.TOP_RIGHT
        ).apply(GENERIC_KEY);
        public static final ConfigInteger MESSAGE_TOAST_ANIMATION_MS = new ConfigInteger(
                "message_toast_animation_ms",
                250,
                0,
                2000
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean MESSAGE_TOAST_ACTIONBAR = new ConfigBoolean(
                "message_toast_actionbar",
                true
        ).apply(GENERIC_KEY);

        public static final ConfigHotkey UNDO_REDO_UNDO = new ConfigHotkey(
                "undo_redo_undo",
                "LEFT_ALT,Z",
                KeybindSettings.DEFAULT
        ).apply(GENERIC_KEY);
        public static final ConfigHotkey UNDO_REDO_REDO = new ConfigHotkey(
                "undo_redo_redo",
                "LEFT_ALT,Y",
                KeybindSettings.DEFAULT
        ).apply(GENERIC_KEY);
        public static final ConfigInteger UNDO_REDO_MAX_ENTRIES = new ConfigInteger(
                "undo_redo_max_entries",
                100,
                1,
                1000
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean UNDO_REDO_CLEAR_ON_LEAVE = new ConfigBoolean(
                "undo_redo_clear_on_leave",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean RAID_VISUALIZE_RANGES = new ConfigBoolean(
                "raid_visualize_ranges",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean RAID_VISUALIZE_RAIDERS = new ConfigBoolean(
                "raid_visualize_raiders",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean RAID_VISUALIZE_VILLAGE_SECTIONS = new ConfigBoolean(
                "raid_visualize_village_sections",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean SPEAR_ATTACK_TARGETS = new ConfigBoolean(
                "spear_attack_targets",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean SPEAR_ATTACK_READOUT = new ConfigBoolean(
                "spear_attack_readout",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean SPEAR_ATTACK_MOBS = new ConfigBoolean(
                "spear_attack_mobs",
                true
        ).apply(GENERIC_KEY);

        public static final ConfigBoolean LITEMATICA_MAP_ENCLOSING_BOXES = new ConfigBoolean(
                "litematica_map_enclosing_boxes",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean LITEMATICA_MAP_SUB_REGION_BOXES = new ConfigBoolean(
                "litematica_map_sub_region_boxes",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean LITEMATICA_MAP_SELECTION_BOXES = new ConfigBoolean(
                "litematica_map_selection_boxes",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean LITEMATICA_MAP_WORLD_MAP = new ConfigBoolean(
                "litematica_map_world_map",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean LITEMATICA_MAP_USE_PLACEMENT_COLOR = new ConfigBoolean(
                "litematica_map_use_placement_color",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigBoolean LITEMATICA_MAP_FILL = new ConfigBoolean(
                "litematica_map_fill",
                true
        ).apply(GENERIC_KEY);
        public static final ConfigFloat LITEMATICA_MAP_FILL_ALPHA = new ConfigFloat(
                "litematica_map_fill_alpha",
                0.25f,
                0f,
                1f
        ).apply(GENERIC_KEY);
        public static final ConfigInteger LITEMATICA_MAP_LINE_WIDTH = new ConfigInteger(
                "litematica_map_line_width",
                1,
                1,
                8
        ).apply(GENERIC_KEY);

        public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
                OPEN_CONFIG_GUI,
                SCULK_DETECT_RANGE,
                FLUID_TRANSPARENCY,
                WORLD_EATER_MINE_HELPER_TARGETS,
                EXPORT_WORLD_EATER_MINE_HELPER_TARGETS,
                WORLD_EATER_MINE_HELPER_HEIGHT,
                INVISIBLE_ENTITY_ALPHA,
                PORTAL_PREVIEW_RADIUS,
                PORTAL_PREVIEW_ALPHA,
                PORTAL_PREVIEW_FADE_SECONDS,
                PORTAL_PREVIEW_DELETE_BROKEN,
                TREE_GROWTH_SPACE_RANGE,
                BLOCK_TOOLTIP_ATTRIBUTES,
                ENHANCED_WORLD_BORDER_DISTANCE,
                ENHANCED_WORLD_BORDER_ALPHA,
                PLACEMENT_PREVIEW_NEIGHBORS,
                PLACEMENT_PREVIEW_SEE_THROUGH,
                FLUID_FLOW_PREVIEW_SEE_THROUGH,
                FLUID_FLOW_PREVIEW_MAX_BLOCKS,
                FLUID_FLOW_PREVIEW_RADIUS,
                MESSAGE_TOAST_POSITION,
                MESSAGE_TOAST_ANIMATION_MS,
                MESSAGE_TOAST_ACTIONBAR,
                UNDO_REDO_UNDO,
                UNDO_REDO_REDO,
                UNDO_REDO_MAX_ENTRIES,
                UNDO_REDO_CLEAR_ON_LEAVE,
                RAID_VISUALIZE_RANGES,
                RAID_VISUALIZE_RAIDERS,
                RAID_VISUALIZE_VILLAGE_SECTIONS,
                SPEAR_ATTACK_TARGETS,
                SPEAR_ATTACK_READOUT,
                SPEAR_ATTACK_MOBS,
                LITEMATICA_MAP_ENCLOSING_BOXES,
                LITEMATICA_MAP_SUB_REGION_BOXES,
                LITEMATICA_MAP_SELECTION_BOXES,
                LITEMATICA_MAP_WORLD_MAP,
                LITEMATICA_MAP_USE_PLACEMENT_COLOR,
                LITEMATICA_MAP_FILL,
                LITEMATICA_MAP_FILL_ALPHA,
                LITEMATICA_MAP_LINE_WIDTH
        );
        public static final List<IHotkey> HOTKEY_LIST = ImmutableList.of(
                OPEN_CONFIG_GUI,
                UNDO_REDO_UNDO,
                UNDO_REDO_REDO
        );
    }

    private static final String OTHER = LucidityModInfo.MOD_ID+".config.other";
    public static class Other {
        public static final ConfigBoolean YACL_STYLE = new ConfigBoolean(
                "yacl_like_config",
                false
        ).apply(OTHER);
        public static final ConfigBoolean EXPORTABLE_LIST = new ConfigBoolean(
                "exportable_list",
                false
        ).apply(OTHER);
        public static final ConfigStringList IST = new ConfigStringList(
                "exportable_list_111",ImmutableList.of("1","2","333")
        ).apply(OTHER);
        public static final ConfigInteger SIDEBAR_WIDTH = new ConfigInteger(
                "config_sidebar_width",
                0,
                0,
                400
        ).apply(OTHER);
        public static final ConfigColor SIDEBAR_SELECTED_COLOR = new ConfigColor(
                "config_sidebar_selected_color",
                "#FF8CE68C"
        ).apply(OTHER);
        public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
                YACL_STYLE,
                EXPORTABLE_LIST,
                IST,
                SIDEBAR_WIDTH,
                SIDEBAR_SELECTED_COLOR
        );
    }
    @Override
    public void onConfigsChanged() {
        IConfigHandler.super.onConfigsChanged();
    }

    public static void loadFromFile()
    {
        Path configFile = FileUtils.getConfigDirectoryAsPath().resolve(CONFIG_FILE_NAME);

        if (Files.exists(configFile) && Files.isReadable(configFile))
        {
            JsonElement element = JsonUtils.parseJsonFileAsPath(configFile);

            if (element != null && element.isJsonObject())
            {
                JsonObject root = element.getAsJsonObject();
                ConfigUtils.readConfigBase(root, "ExplosionVisualizer", ExplosionVisualizerConfigs.VALUES);
                ConfigUtils.readConfigBase(root, "Generic", LucidityConfigs.Generic.OPTIONS);
                ConfigUtils.readConfigBase(root, "Colors", VisualizerColors.VALUES);
                ConfigUtils.readHotkeyToggleOptions(root, "FeatureHotKeys","FeatureToggles", FeatureToggle.VALUES);
                ConfigUtils.readConfigBase(root,"ImageRendering",ImageRendererConfigs.VALUES);
                ConfigUtils.readConfigBase(root, "Other", LucidityConfigs.Other.OPTIONS);
                ConfigUtils.readConfigBase(root, "ShaderBypass", BypassTarget.CONFIGS);
                ConfigUtils.readConfigBase(root, "MultiServerChat", MultiServerChat.CONFIGS);
                Lucidity.onConfigLoaded();
            }
        }
    }

    public static void saveToFile()
    {
        Path dir = FileUtils.getConfigDirectoryAsPath();

        if (!Files.exists(dir))
        {
            FileUtils.createDirectoriesIfMissing(dir);
        }

        if (Files.isDirectory(dir))
        {
            // 不能整体覆盖：selective-rendering 的设置也存在这个文件的 "SelectiveRendering" 键下。
            JsonObject root = readExistingRoot(dir.resolve(CONFIG_FILE_NAME));
            ConfigUtils.writeConfigBase(root, "ExplosionVisualizer", ExplosionVisualizerConfigs.VALUES);
            ConfigUtils.writeConfigBase(root, "Generic", LucidityConfigs.Generic.OPTIONS);
            ConfigUtils.writeConfigBase(root, "Colors", VisualizerColors.VALUES);
            ConfigUtils.writeHotkeyToggleOptions(root, "FeatureHotKeys","FeatureToggles", FeatureToggle.VALUES);
            ConfigUtils.writeConfigBase(root,"ImageRendering",ImageRendererConfigs.VALUES);
            ConfigUtils.writeConfigBase(root, "Other", LucidityConfigs.Other.OPTIONS);
            ConfigUtils.writeConfigBase(root, "ShaderBypass", BypassTarget.CONFIGS);
            ConfigUtils.writeConfigBase(root, "MultiServerChat", MultiServerChat.CONFIGS);
            JsonUtils.writeJsonToFileAsPath(root, dir.resolve(CONFIG_FILE_NAME));
        }
    }

    private static JsonObject readExistingRoot(Path configFile)
    {
        if (Files.exists(configFile) && Files.isReadable(configFile))
        {
            JsonElement element = JsonUtils.parseJsonFileAsPath(configFile);

            if (element != null && element.isJsonObject())
            {
                return element.getAsJsonObject();
            }
        }

        return new JsonObject();
    }

    @Override
    public void load()
    {
        loadFromFile();
    }

    @Override
    public void save()
    {
        saveToFile();
    }
}
