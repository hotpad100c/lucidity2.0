package ml.mypals.lucidity.config;

import fi.dy.masa.malilib.config.options.ConfigColor;
import ml.mypals.lucidity.LucidityModInfo;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VisualizerColors{

    private static final String COLORS_KEY = LucidityModInfo.MOD_ID+".config.colors";
    public static final List<@NotNull ConfigColor> VALUES = new ArrayList<>();
    public static final ConfigColor SCULK_SENSOR_RANGE_COLOR
            = register("sculk_sensor_color", new Color( 84, 154, 172,100));

    public static final ConfigColor YROT_COLOR
            = register("y_rot_color", new Color(0, 255, 0,100));

    public static final ConfigColor BODY_ROT_COLOR
            = register("body_rot_color", new Color(255, 0, 0,100));
    //new
    public static final ConfigColor CREAKING_HEART_INDICATOR_COLOR
            = register("creaking_heart_indicator_color",new Color(255, 129, 0,100));

    public static final ConfigColor ITEM_MERG_RANGE_COLOR =
            register("item_merg_range_visualize_color",new Color(255,255,0,100));


    public static final ConfigColor WITHER_DESTRUCTION_RANGE_COLOR =
            register("wither_destruction_range_color",new Color(255, 0, 0,100));


    public static final ConfigColor ENDER_DRAGON_DESTRUCTION_RANGE_COLOR =
            register("ender_dragon_destruction_color",new Color(137, 101, 255,100));


    public static final ConfigColor ENDER_DRAGON_WAYPOINT_COLOR =
            register("ender_dragon_waypoint_color",new Color(255, 0, 118, 240));

    //new
    public static final ConfigColor EXPLOSION_DESTRUCTION_COLOR =
            register("explosion_destruction_color",new Color(255, 122, 30, 70));
    public static final ConfigColor EXPLOSION_CENTER_COLOR =
            register("explosion_center_color",new Color(220, 255, 0, 255));

    public static final ConfigColor SAMPLE_POINT_SAFE_COLOR =
            register("sample_point_safe_color",new Color(0, 255, 30, 165));

    public static final ConfigColor SAMPLE_POINT_EXPOSED_COLOR =
            register("sample_point_exposed_color",new Color(255, 0, 0, 240));

    public static final ConfigColor BLOCK_EVENT_COLOR =
            register("block_event_color",new Color(81, 211, 138, 255));

    public static final ConfigColor SOUND_COLOR =
            register("sound_color",new Color(151, 73, 228, 255));

    public static final ConfigColor TREE_GROWTH_SPACE_COLOR =
            register("tree_growth_space_color",new Color(60, 200, 90, 50));

    public static final ConfigColor TREE_GROWTH_BLOCKER_COLOR =
            register("tree_growth_blocker_color",new Color(255, 40, 40, 140));
    public static final ConfigColor MOB_TRAJECTORY_COLOR =
            register("mob_trajectory_color",Color.ORANGE);
    public static final ConfigColor SELF_TRAJECTORY_COLOR =
            register("self_trajectory_color",Color.GREEN);
    public static final ConfigColor PLAYER_TRAJECTORY_COLOR =
            register("player_trajectory_color",Color.MAGENTA);
    public static final ConfigColor LINER_TRAJECTORY_COLOR =
            register("liner_trajectory_color",Color.RED);
    public static final ConfigColor FAR_TRAJECTORY_COLOR =
            register("far_trajectory_color",Color.YELLOW);
    public static final ConfigColor NEAR_TRAJECTORY_COLOR =
            register("near_trajectory_color",Color.CYAN);

    public static final ConfigColor PLACEMENT_PREVIEW_COLOR =
            register("placement_preview_color",new Color(255, 255, 255, 150));
    public static final ConfigColor PLACEMENT_PREVIEW_REMOVAL_COLOR =
            register("placement_preview_removal_color",new Color(255, 60, 60, 130));
    public static final ConfigColor FLUID_FLOW_PREVIEW_COLOR =
            register("fluid_flow_preview_color",new Color(255, 255, 255, 150));

    public static final ConfigColor RAID_RANGE_COLOR =
            register("raid_range_color",new Color(255, 170, 0, 255));
    public static final ConfigColor RAID_CENTER_TRAIL_COLOR =
            register("raid_center_trail_color",new Color(80, 200, 255, 255));
    public static final ConfigColor RAID_REMOVAL_RANGE_COLOR =
            register("raid_removal_range_color",new Color(220, 40, 40, 255));
    public static final ConfigColor RAID_RAIDER_COLOR =
            register("raid_raider_color",new Color(255, 90, 90, 200));
    public static final ConfigColor RAID_WAVE_SPAWN_COLOR =
            register("raid_wave_spawn_color",new Color(180, 90, 255, 255));
    public static final ConfigColor RAID_VILLAGE_SECTION_COLOR =
            register("raid_village_section_color",new Color(80, 220, 120, 160));

    public static final ConfigColor SPEAR_ATTACK_RANGE_COLOR =
            register("spear_attack_range_color",new Color(255, 255, 255, 220));
    public static final ConfigColor SPEAR_ATTACK_CHARGE_COLOR =
            register("spear_attack_charge_color",new Color(255, 70, 40, 255));
    public static final ConfigColor SPEAR_ATTACK_INACTIVE_COLOR =
            register("spear_attack_inactive_color",new Color(140, 140, 140, 200));
    public static final ConfigColor SPEAR_ATTACK_TARGET_COLOR =
            register("spear_attack_target_color",new Color(255, 200, 0, 255));
    public static final ConfigColor SPEAR_ATTACK_MOB_COLOR =
            register("spear_attack_mob_color",new Color(190, 90, 255, 220));

    public static final ConfigColor LITEMATICA_MAP_PLACEMENT_COLOR =
            register("litematica_map_placement_color",new Color(0, 200, 255, 255));
    public static final ConfigColor LITEMATICA_MAP_SELECTION_COLOR =
            register("litematica_map_selection_color",new Color(255, 255, 255, 255));

    public static ConfigColor register(String name, Color defaultValue) {
        return register(new ConfigColor(name, toHexRGBA(defaultValue)).apply(COLORS_KEY));
    }
    public static ConfigColor register(ConfigColor color) {
        VALUES.add(color);
        return color;
    }
    public static String toHexRGBA(int r,int g,int b,int a) {
        return String.format(
            "#%02X%02X%02X%02X",
            a,r,g,b
        );
    }
    public static String toHexRGBA(Color color) {
        return toHexRGBA(color.getRed(),color.getGreen(),color.getBlue(),color.getAlpha());
    }
}


