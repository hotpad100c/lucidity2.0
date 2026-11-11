package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.IConfigBase;
import ml.mypals.lucidity.config.ExplosionVisualizerConfigs;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs.Generic;
import ml.mypals.lucidity.config.LucidityConfigs.Other;
import ml.mypals.lucidity.config.VisualizerColors;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static ml.mypals.lucidity.config.FeatureToggle.*;
import static ml.mypals.lucidity.gui.v2.FeatureCategory.*;

public final class FeatureRegistry {
    public static final List<FeatureEntry> FEATURES = build(
            entry(ENTITIES, MOB_CHASE_RANGE),
            entry(ENTITIES, MOB_EYE_LINE),
            entry(ENTITIES, WARDEN_SONIC_BOOM_RANGE),
            entry(ENTITIES, BODY_YAW, VisualizerColors.YROT_COLOR, VisualizerColors.BODY_ROT_COLOR),
            entry(ENTITIES, EXTENDED_HITBOX),
            entry(ENTITIES, INVISIBLE_ENTITY_OVERRIDE, Generic.INVISIBLE_ENTITY_ALPHA),
            entry(ENTITIES, ITEM_MERG_RANGE_VISUALIZE, VisualizerColors.ITEM_MERG_RANGE_COLOR),
            entry(ENTITIES, MOB_SPAWN_VISUALIZE),
            entry(ENTITIES, BOAT_VIEW_RESTRICTION),
            entry(ENTITIES, TRAJECTORY,
                    VisualizerColors.SELF_TRAJECTORY_COLOR, VisualizerColors.PLAYER_TRAJECTORY_COLOR,
                    VisualizerColors.MOB_TRAJECTORY_COLOR, VisualizerColors.NEAR_TRAJECTORY_COLOR,
                    VisualizerColors.LINER_TRAJECTORY_COLOR, VisualizerColors.FAR_TRAJECTORY_COLOR),
            entry(ENTITIES, ARROW_CAMERA),
            entry(ENTITIES, RAID_VISUALIZE, Generic.RAID_VISUALIZE_RANGES, Generic.RAID_VISUALIZE_RAIDERS, Generic.RAID_VISUALIZE_VILLAGE_SECTIONS,
                    VisualizerColors.RAID_RANGE_COLOR, VisualizerColors.RAID_CENTER_TRAIL_COLOR, VisualizerColors.RAID_REMOVAL_RANGE_COLOR, VisualizerColors.RAID_RAIDER_COLOR,
                    VisualizerColors.RAID_WAVE_SPAWN_COLOR, VisualizerColors.RAID_VILLAGE_SECTION_COLOR),
            entry(ENTITIES, SPEAR_ATTACK_VISUALIZE, Generic.SPEAR_ATTACK_TARGETS, Generic.SPEAR_ATTACK_READOUT, Generic.SPEAR_ATTACK_MOBS,
                    VisualizerColors.SPEAR_ATTACK_RANGE_COLOR, VisualizerColors.SPEAR_ATTACK_CHARGE_COLOR, VisualizerColors.SPEAR_ATTACK_INACTIVE_COLOR,
                    VisualizerColors.SPEAR_ATTACK_TARGET_COLOR, VisualizerColors.SPEAR_ATTACK_MOB_COLOR),

            entry(BOSSES, ENDER_DRAGON_WAYPOINTS_VISUALIZE, VisualizerColors.ENDER_DRAGON_WAYPOINT_COLOR),
            entry(BOSSES, ENDER_DRAGON_DESTRUCTION_VISUALIZE, VisualizerColors.ENDER_DRAGON_DESTRUCTION_RANGE_COLOR),
            entry(BOSSES, WITHER_DESTRUCTION_VISUALIZE, VisualizerColors.WITHER_DESTRUCTION_RANGE_COLOR),

            entry(REDSTONE, SCULK_SENSOR_VISUALIZE, Generic.SCULK_DETECT_RANGE, VisualizerColors.SCULK_SENSOR_RANGE_COLOR),
            entry(REDSTONE, VIBRATION_TRACE),
            entry(REDSTONE, CONTAINER_SIGNAL_PREVIEW),
            entry(REDSTONE, BLOCK_EVENT_VISUALIZE, VisualizerColors.BLOCK_EVENT_COLOR),
            entry(REDSTONE, MICROTIMING_MARKER_VISUALIZER),
            entry(REDSTONE, B36_TARGET_PREVIEW),
            entry(REDSTONE, CREAKING_HEART_INDICATOR, VisualizerColors.CREAKING_HEART_INDICATOR_COLOR),
            entry(REDSTONE, SOUND_VISUALIZE, VisualizerColors.SOUND_COLOR),
            entry(REDSTONE, FALLING_BLOCK_PREVIEW),

            entry(BLOCKS, FLUID_SOURCE_HIGHLIGHT),
            entry(BLOCKS, FLUID_TRANSPARENCY_OVERRIDE, Generic.FLUID_TRANSPARENCY),
            entry(BLOCKS, BLOCK_NO_RANDOM_OFFSET),
            entry(BLOCKS, BETTER_BARRIER),
            entry(BLOCKS, BETTER_STRUCTURE_VOID),
            entry(BLOCKS, BETTER_LIGHT),
            entry(BLOCKS, FORCE_RENDER_TECHNICAL_BLOCKS),
            entry(BLOCKS, TREE_GROWTH_SPACE_VISUALIZE, Generic.TREE_GROWTH_SPACE_RANGE,
                    VisualizerColors.TREE_GROWTH_SPACE_COLOR, VisualizerColors.TREE_GROWTH_BLOCKER_COLOR),
            entry(BLOCKS, WORLD_EATER_MINE_HELPER, Generic.WORLD_EATER_MINE_HELPER_HEIGHT),
            entry(BLOCKS, ENHANCED_WORLD_BORDER, Generic.ENHANCED_WORLD_BORDER_DISTANCE, Generic.ENHANCED_WORLD_BORDER_ALPHA),
            entry(BLOCKS, VAULT_ITEM_DISPLAY),
            entry(BLOCKS, PLACEMENT_PREVIEW, VisualizerColors.PLACEMENT_PREVIEW_COLOR, VisualizerColors.PLACEMENT_PREVIEW_REMOVAL_COLOR,
                    Generic.PLACEMENT_PREVIEW_NEIGHBORS, Generic.PLACEMENT_PREVIEW_SEE_THROUGH),
            entry(BLOCKS, FLUID_FLOW_PREVIEW, VisualizerColors.FLUID_FLOW_PREVIEW_COLOR,
                    Generic.FLUID_FLOW_PREVIEW_SEE_THROUGH, Generic.FLUID_FLOW_PREVIEW_MAX_BLOCKS, Generic.FLUID_FLOW_PREVIEW_RADIUS),
            entry(BLOCKS, UNDO_REDO, Generic.UNDO_REDO_UNDO, Generic.UNDO_REDO_REDO,
                    Generic.UNDO_REDO_MAX_ENTRIES, Generic.UNDO_REDO_CLEAR_ON_LEAVE),

            entry(NAVIGATION, NETHER_COORDINATE_CACULATOR),
            entry(NAVIGATION, NETHER_PORTAL_PREVIEW, Generic.PORTAL_PREVIEW_RADIUS, Generic.PORTAL_PREVIEW_ALPHA,
                    Generic.PORTAL_PREVIEW_FADE_SECONDS, Generic.PORTAL_PREVIEW_DELETE_BROKEN),
            entry(NAVIGATION, LITEMATICA_MAP_BOXES, Generic.LITEMATICA_MAP_ENCLOSING_BOXES, Generic.LITEMATICA_MAP_SUB_REGION_BOXES,
                    Generic.LITEMATICA_MAP_SELECTION_BOXES, Generic.LITEMATICA_MAP_WORLD_MAP, Generic.LITEMATICA_MAP_USE_PLACEMENT_COLOR,
                    VisualizerColors.LITEMATICA_MAP_PLACEMENT_COLOR, VisualizerColors.LITEMATICA_MAP_SELECTION_COLOR,
                    Generic.LITEMATICA_MAP_FILL, Generic.LITEMATICA_MAP_FILL_ALPHA, Generic.LITEMATICA_MAP_LINE_WIDTH),

            entry(INTERFACE, COMMAND_HELPER),
            entry(INTERFACE, RENDER_KEY_PRESSES),
            entry(INTERFACE, ADVANCED_ADVANCED_TOOLTIP, Generic.BLOCK_TOOLTIP_ATTRIBUTES),
            entry(INTERFACE, MALILIB_MESSAGE_TOASTS, Generic.MESSAGE_TOAST_POSITION, Generic.MESSAGE_TOAST_ANIMATION_MS, Generic.MESSAGE_TOAST_ACTIONBAR),
            entry(INTERFACE, ZALGO_TEXT_DEOBF),
            entry(INTERFACE, BLOCK_STATE_ITEM_MODEL)
    );

    public static final List<IConfigBase> EXPLOSION_VISUALIZER = concat(ExplosionVisualizerConfigs.VALUES, List.of(
            VisualizerColors.EXPLOSION_DESTRUCTION_COLOR,
            VisualizerColors.EXPLOSION_CENTER_COLOR,
            VisualizerColors.SAMPLE_POINT_SAFE_COLOR,
            VisualizerColors.SAMPLE_POINT_EXPOSED_COLOR
    ));

    public static final List<IConfigBase> HOTKEYS_AND_OTHER = concat(List.of(Generic.OPEN_CONFIG_GUI), Other.OPTIONS);

    private FeatureRegistry() {
    }

    public static List<FeatureEntry> in(FeatureCategory category) {
        return FEATURES.stream().filter(entry -> entry.category() == category).toList();
    }

    private static FeatureEntry entry(FeatureCategory category, FeatureToggle toggle, IConfigBase... settings) {
        return new FeatureEntry(toggle, category, List.of(settings));
    }

    private static List<FeatureEntry> build(FeatureEntry... entries) {
        List<FeatureEntry> all = new ArrayList<>(List.of(entries));
        Set<FeatureToggle> placed = EnumSet.noneOf(FeatureToggle.class);
        all.forEach(entry -> placed.add(entry.toggle()));
        for (FeatureToggle toggle : FeatureToggle.VALUES) {
            if (!placed.contains(toggle)) {
                all.add(entry(UNSORTED, toggle));
            }
        }
        return List.copyOf(all);
    }

    private static List<IConfigBase> concat(List<? extends IConfigBase> first, List<? extends IConfigBase> second) {
        List<IConfigBase> all = new ArrayList<>(first);
        all.addAll(second);
        return List.copyOf(all);
    }
}
