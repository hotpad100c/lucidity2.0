package ml.mypals.lucidity.datagen.lang;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class LucidityLanguageGenerator {
    public LucidityLanguageProviderManager languageProviderManager;
    private CompletableFuture<HolderLookup.Provider> registries;
    public LucidityLanguageGenerator(CompletableFuture<HolderLookup.Provider> registries) {
        languageProviderManager = new LucidityLanguageProviderManager(registries);
    }

    public void generateTranslations(FabricDataGenerator.Pack pack) {
        //=====DECLARE======
        languageProviderManager
                .declareProvider("en_us")
                .declareProvider("zh_cn");
        //======INFO========
        languageProviderManager.addTranslation("lucidity.info.singleplayer_only","Only accurate/usable in single-player","仅单人游戏准确/可用");
        languageProviderManager.addTranslation("lucidity.title.configs","Lucidity %s","我的视界 %s");
        //======TABS========
        languageProviderManager.addTranslation("lucidity.config_gui.other","Other","其它");
        languageProviderManager.addTranslation("lucidity.config_gui.explosion_visualizer","Explosion Visualizer","爆炸可视化");
        languageProviderManager.addTranslation("lucidity.config_gui.colors","Colors","颜色");
        languageProviderManager.addTranslation("lucidity.config_gui.generic","Generic","通用");
        languageProviderManager.addTranslation("lucidity.config_gui.features","Features","功能");
        languageProviderManager.addTranslation("lucidity.config_gui.selective_rendering","Selective Rendering","选择性渲染");
        languageProviderManager.addTranslation("lucidity.config_gui.block_glow","Block Glow","方块发光");
        languageProviderManager.addTranslation("lucidity.config_gui.image_rendering","ImageRendering","图片渲染");
        // ===== Generic Configs =====
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.open_config",
                "Open Config Screen",
                "打开配置界面"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.open_config",
                "Open the Lucidity configuration screen",
                "打开 Lucidity 的配置界面"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.other.name.yacl_like_config",
                "Use YACL-style Config Screen",
                "使用 YACL 风格的配置界面"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.other.comment.yacl_like_config",
                "Use a YACL-style layout for the configuration screen",
                "使用 YACL 风格的配置界面布局"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.sculk_detect_range",
                "Sculk Detection Range",
                "幽匿探测范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.sculk_detect_range",
                "Maximum range for detecting sculk-related events",
                "检测幽匿相关事件的最大范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.world_eater_helper_render_height",
                "World Eater Helper Render Height",
                "世界吞噬者助手渲染高度"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.world_eater_helper_render_height",
                "Vertical render height offset for the World Eater Helper (Due to technical limitations, the maximum supported value is 7.8).",
                "世界吞噬者助手渲染高度偏移（由于技术限制，最大仅支持 7.8）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.world_eater_helper_target",
                "World Eater Helper Detection Target",
                "世界吞噬者助手探测目标"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.world_eater_helper_target",
                """
                        Target blocks detected by the World Eater Helper. Supported expressions:
                        Block ID: a specific block
                        Block ID[block states]: a block matching the specified states
                        #Block Tag: any block with the specified tag
                        #Block Tag[block states]: any block with the specified tag and states
                        any / * / ? / %[block states]: any block matching the specified states""",
                """
                        世界吞噬者助手的探测目标。支持以下表达方式：
                        方块名：指定方块
                        方块名[方块状态]：符合指定方块状态的方块
                        #方块标签：属于指定标签的任意方块
                        #方块标签[方块状态]：属于指定标签且符合指定状态的方块
                        any / * / ? / %[方块状态]：任意符合指定状态的方块"""
        );

        // Fluid Transparency Override
        languageProviderManager.addTranslation("lucidity.config.generic.name.fluid_transparency", "Fluid Transparency", "流体透明度");
        languageProviderManager.addTranslation("lucidity.config.generic.comment.fluid_transparency", "Fluid transparency when Fluid Transparency Override is enabled", "覆盖流体渲染使用的透明度");

        // ===== Selective Rendering =====
        languageProviderManager.addTranslation(
                "category.selective_renderings",
                "Selective Renderings",
                "选择性渲染"
        );
        languageProviderManager.addTranslation(
                "key.selective_renderings.addSelection",
                "Add Selection Area",
                "添加选区"
        );
        languageProviderManager.addTranslation(
                "key.selective_renderings.renderingMode",
                "Switch Render Mode",
                "切换渲染模式"
        );
        languageProviderManager.addTranslation(
                "key.selective_renderings.removeSelection",
                "Remove Selection Area",
                "删除选区"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.wand",
                "Selection Wand",
                "选择魔杖"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.wand",
                "Item used to select areas, blocks, entities, or particles",
                "用于选择区域、方块、实体或粒子的物品"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.force_light_update",
                "Force Light Update",
                "强制光照更新"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.force_light_update",
                "Force light recalculation when selective rendering is applied",
                "在应用选择性渲染时强制重新计算光照"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.selected_areas",
                "Selected Areas",
                "已选择的区域"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.selected_areas",
                "List of selected areas used for selective rendering. Format: x1,y1,z1:x2,y2,z2, optionally followed by :transparency (0-255) to give that area its own transparency instead of the global one",
                "用于选择性渲染的已选区域列表。格式 x1,y1,z1:x2,y2,z2，可在末尾再加 :透明度（0-255），让该选区用自己的透明度而不是全局透明度"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.selected_blocks",
                "Selected Blocks",
                "已选择的方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.selected_blocks",
                "List of selected blocks used for selective rendering",
                "用于选择性渲染的已选方块列表"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.selected_entities",
                "Selected Entities",
                "已选择的实体"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.selected_entities",
                "List of selected entities used for selective rendering",
                "用于选择性渲染的已选实体列表"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.selected_particles",
                "Selected Particles",
                "已选择的粒子"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.selected_particles",
                "List of selected particles used for selective rendering",
                "用于选择性渲染的已选粒子列表"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.block_mode",
                "Block Rendering Mode",
                "方块渲染模式"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.block_mode",
                "Control how blocks are selectively rendered",
                "控制方块的选择性渲染方式"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.entity_mode",
                "Entity Rendering Mode",
                "实体渲染模式"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.entity_mode",
                "Control how entities are selectively rendered",
                "控制实体的选择性渲染方式"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.particle_mod",
                "Particle Rendering Mode",
                "粒子渲染模式"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.particle_mod",
                "Control how particles are selectively rendered",
                "控制粒子的选择性渲染方式"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.name.apply_target",
                "Apply Target",
                "应用目标"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.apply_target",
                "Choose which targets selective rendering applies to",
                "选择选择性渲染所作用的目标"
        );
        // ===== Rendering Mode =====
        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.off",
                "Off",
                "关闭"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.inside_specific",
                "Inside Area · Specific",
                "选区内 · 指定类型"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.inside_non_specific",
                "Inside Area · Non-specific",
                "选区内 · 非指定类型"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.inside_all",
                "Inside Area · All",
                "选区内 · 全部"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.outside_specific",
                "Outside Area · Specific",
                "选区外 · 指定类型"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.outside_non_specific",
                "Outside Area · Non-specific",
                "选区外 · 非指定类型"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.outside_all",
                "Outside Area · All",
                "选区外 · 全部"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.any_specific",
                "Any Area · Specific",
                "所有区域 · 指定类型"
        );

        languageProviderManager.addTranslation(
                "config.lucidity.render_mode.any_non_specific",
                "Any Area · Non-specific",
                "所有区域 · 非指定类型"
        );

        // ===== Wand HUD Tooltips =====

        languageProviderManager.addTranslation(
                "lucidity.info.wand.switchWandMode",
                "Switch wand mode",
                "切换魔杖模式"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.switchRenderingNext",
                "Next rendering mode",
                "下一个渲染模式"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.switchRenderingLast",
                "Previous rendering mode",
                "上一个渲染模式"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.addSpecific",
                "Add selected target",
                "添加选中的目标"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.addArea",
                "Add area",
                "添加区域"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.delete",
                "Delete area",
                "删除区域"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.cut",
                "Cut area",
                "剪切区域"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.selectP1",
                "Select first position",
                "选择第一个点"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.selectP2",
                "Select second position",
                "选择第二个点"
        );

        // ===== Wand Apply Target =====

        languageProviderManager.addTranslation(
                "lucidity.info.wand.apply_to_blocks",
                "Apply to Blocks",
                "作用于方块"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.apply_to_entities",
                "Apply to Entities",
                "作用于实体"
        );

        languageProviderManager.addTranslation(
                "lucidity.info.wand.apply_to_particles",
                "Apply to Particles",
                "作用于粒子"
        );
        // ===== Info =====
        languageProviderManager.addTranslation(
                "lucidity.info.cant_add_area",
                "Cannot add area",
                "无法添加区域"
        );
        languageProviderManager.addTranslation(
                "lucidity.info.add_type",
                "Added type: ",
                "已添加类型："
        );

        languageProviderManager.addTranslation(
                "lucidity.info.removed_type",
                "Removed type: ",
                "已移除类型："
        );
        languageProviderManager.addTranslation(
                "lucidity.info.clear",
                "Selection cleared",
                "已清除选择"
        );


        // ===== Color Configs =====

       languageProviderManager.addTranslation(
                "lucidity.config.colors.name.sculk_sensor_color",
                "Sculk Sensor Range Color",
                "幽匿传感器范围颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.sculk_sensor_color",
                "Color used to render the sculk sensor detection range",
                "用于渲染幽匿传感器探测范围的颜色"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.y_rot_color",
                "Y-axis Rotation Color",
                "Y 轴旋转颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.y_rot_color",
                "Color used to visualize Y-axis rotation",
                "用于可视化 Y 轴旋转的颜色"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.body_rot_color",
                "Body Rotation Color",
                "身体旋转颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.body_rot_color",
                "Color used to visualize entity body rotation",
                "用于可视化实体身体旋转的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.explosion_destruction_color",
                "Explosion Destruction Color",
                "爆炸破坏颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.explosion_destruction_color",
                "Color for visualizing blocks destroyed by explosions",
                "用于可视化被爆炸破坏的方块的颜色"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.explosion_center_color",
                "Explosion Center Color",
                "爆炸中心颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.explosion_center_color",
                "Color for the explosion center point marker",
                "爆炸中心点标记的颜色"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.sample_point_safe_color",
                "Sample Point Safe Color",
                "安全采样点颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.sample_point_safe_color",
                "Color for entity sample points protected from explosion damage",
                "受保护免受爆炸伤害的实体采样点的颜色"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.sample_point_exposed_color",
                "Sample Point Exposed Color",
                "暴露采样点颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.sample_point_exposed_color",
                "Color for entity sample points exposed to explosion damage",
                "暴露于爆炸伤害的实体采样点的颜色"
        );

// Creaking Heart Indicator Color
        languageProviderManager.addTranslation("lucidity.config.colors.name.creaking_heart_indicator_color", "Creaking Heart Indicator Color", "嘎枝之心指示器颜色");
        languageProviderManager.addTranslation("lucidity.config.colors.comment.creaking_heart_indicator_color", "Color for the creaking heart indicator overlay", "嘎枝之心指示器覆盖层的颜色");

// Item Merge Range Color
        languageProviderManager.addTranslation("lucidity.config.colors.name.item_merg_range_visualize_color", "Item Merge Range Color", "物品合并范围颜色");
        languageProviderManager.addTranslation("lucidity.config.colors.comment.item_merg_range_visualize_color", "Color for visualizing item merge range", "物品合并范围可视化的颜色");

// Wither Destruction Range Color
        languageProviderManager.addTranslation("lucidity.config.colors.name.wither_destruction_range_color", "Wither Destruction Range Color", "凋零破坏范围颜色");
        languageProviderManager.addTranslation("lucidity.config.colors.comment.wither_destruction_range_color", "Color for the wither's destruction range visualization", "凋零破坏范围可视化的颜色");

// Ender Dragon Destruction Range Color
        languageProviderManager.addTranslation("lucidity.config.colors.name.ender_dragon_destruction_color", "Ender Dragon Destruction Range Color", "末影龙破坏范围颜色");
        languageProviderManager.addTranslation("lucidity.config.colors.comment.ender_dragon_destruction_color", "Color for the ender dragon's destruction range visualization", "末影龙破坏范围可视化的颜色");

// Ender Dragon Waypoint Color
        languageProviderManager.addTranslation("lucidity.config.colors.name.ender_dragon_waypoint_color", "Ender Dragon Waypoint Color", "末影龙路径点颜色");
        languageProviderManager.addTranslation("lucidity.config.colors.comment.ender_dragon_waypoint_color", "Color for ender dragon waypoint markers", "末影龙路径点标记的颜色");

        // ===== features =====
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.container_signal_preview",
                "Container Signal Preview",
                "容器信号预览"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.container_signal_preview",
                "Preview redstone signal strength from containers",
                "预览容器的红石信号强度"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.extended_hitbox_visualize",
                "Extended Hitbox Visualize",
                "扩展碰撞箱可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.extended_hitbox_visualize",
                "Visualize extended hitboxes of entities",
                "可视化实体的扩展碰撞箱"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.sculk_sensor_range",
                "Sculk Sensor Range",
                "幽匿传感器范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.sculk_sensor_range",
                "Visualize the detection range of sculk sensors",
                "可视化幽匿传感器的探测范围"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.depth_map_overlay",
                "Depth map Overlay",
                "深度图覆盖"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.depth_map_overlay",
                "Render depth_map on screen",
                "渲染深度图"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.vibration_trace",
                "Vibration Trace",
                "震动传播可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.vibration_trace",
                "Show vibration propagation paths",
                "展示震动的传播路径"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.zalgo_text_deobfuscate",
                "Text Deobfuscation",
                "& k乱码文本去混淆"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.zalgo_text_deobfuscate",
                "Removes visual obfuscation effects from & k text",
                "移除& k乱码文本的视觉混淆效果"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.falling_block_preview",
                "Falling Block Preview",
                "下落方块预览"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.falling_block_preview",
                "Previews the landing position of falling blocks",
                "预览下落方块的最终落点位置"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.sound_visualize",
                "Sound Visualize",
                "声音可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.sound_visualize",
                "Visualizes sound events in the world",
                "将游戏中的声音事件以可视化方式显示"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.block_event_visualize",
                "Block Event Visualize",
                "方块事件可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.block_event_visualize",
                "Displays block-related events visually",
                "以可视化形式显示方块相关事件"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.void_alarm",
                "Void Alarm",
                "虚空警报"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.void_alarm",
                "Render red glass on void",
                "在虚空上渲染红色玻璃"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.mob_spawn_visualize",
                "Mob Spawn Visualize",
                "生物生成可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.mob_spawn_visualize",
                "Visualizes mob spawn",
                "可视化生物生成游走"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.invisible_entity_transparency_override",
                "Invisible Entity Transparency Override",
                "隐形实体透明度覆盖"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.invisible_entity_transparency_override",
                "Overrides the transparency of invisible entities to make them visible",
                "覆盖隐形实体的透明度，使其可见"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.carpet_tis_microtiming_visual_enhance",
                "Microtiming Marker Visual Enhancement",
                "微时序标记视觉增强"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.carpet_tis_microtiming_visual_enhance",
                "Enhances the visual display of Carpet TIS microtiming markers when mouse hovered on \"#\" in chat",
                "鼠标悬浮于输出的\"#\"时增强 Carpet TIS 微时序标记的可视化显示"
        );


        languageProviderManager.addTranslation(
                "lucidity.config.features.name.boat_restriction",
                "Boat View Restriction",
                "船只视角限制"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.boat_restriction",
                "Visualize view restrictions while riding a boat",
                "可视化乘坐船只时的视角限制"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.body_yaw",
                "Body Yaw",
                "身体朝向"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.body_yaw",
                "Visualize entity body yaw direction",
                "可视化实体身体的朝向角度"
        );

        // Fluid Transparency Override
        languageProviderManager.addTranslation("lucidity.config.features.name.fluid_transparency_override", "Fluid Transparency Override", "流体透明度覆盖");
        languageProviderManager.addTranslation("lucidity.config.features.comment.fluid_transparency_override", "Override fluid rendering to make it transparent", "覆盖流体渲染使其透明");

// Creaking Heart Indicator
        languageProviderManager.addTranslation("lucidity.config.features.name.creaking_heart_indicator", "Creaking Heart Indicator", "嘎枝之心指示器");
        languageProviderManager.addTranslation("lucidity.config.features.comment.creaking_heart_indicator", "Display indicator for creaking heart blocks", "显示嘎枝之心方块的指示器");

// Item Merge Range Visualize
        languageProviderManager.addTranslation("lucidity.config.features.name.item_merg_range_visualize", "Item Merge Range Visualizer", "物品合并范围可视化");
        languageProviderManager.addTranslation("lucidity.config.features.comment.item_merg_range_visualize", "Visualize the range within which items can merge", "可视化物品可以合并的范围");

// Ender Dragon Waypoints Visualize
        languageProviderManager.addTranslation("lucidity.config.features.name.ender_dragon_waypoints_visualize", "Ender Dragon Waypoints Visualizer", "末影龙路径点可视化");
        languageProviderManager.addTranslation("lucidity.config.features.comment.ender_dragon_waypoints_visualize", "Visualize ender dragon flight waypoints", "可视化末影龙的飞行路径点");

// Ender Dragon Destruction Visualize
        languageProviderManager.addTranslation("lucidity.config.features.name.ender_dragon_destruction_visualize", "Ender Dragon Destruction Visualizer", "末影龙破坏范围可视化");
        languageProviderManager.addTranslation("lucidity.config.features.comment.ender_dragon_destruction_visualize", "Visualize the ender dragon's block destruction range", "可视化末影龙的方块破坏范围");

// Wither Destruction Visualize
        languageProviderManager.addTranslation("lucidity.config.features.name.wither_destruction_visualize", "Wither Destruction Visualizer", "凋零破坏范围可视化");
        languageProviderManager.addTranslation("lucidity.config.features.comment.wither_destruction_visualize", "Visualize the wither's block destruction range", "可视化凋零的方块破坏范围");

// Nether Coordinate Calculator
        languageProviderManager.addTranslation("lucidity.config.features.name.coordinate_caculator", "Nether Coordinate Calculator", "下界坐标计算器");
        languageProviderManager.addTranslation("lucidity.config.features.comment.coordinate_caculator", "Calculate and display corresponding coordinates between Overworld and Nether", "计算并显示主世界与下界之间的对应坐标");

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.world_eater_mine_helper",
                "World Eater Mine Helper",
                "世吞助手"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.world_eater_mine_helper",
                "Renders additional models above specific blocks to make them more noticeable. Inspired by the OMMC mod, but more powerful.",
                "在特定方块的上方渲染额外模型使其变得显眼，源自 OMMC 模组，但更加强大"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.vault_item_display",
                "Trial Vault Content Highlighter",
                "显眼试试炼宝库内容"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.vault_item_display",
                "Highlights the content inside trial spawners and vaults, making it easier to see.",
                "让试炼宝库与试炼笼中的内容更加显眼"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.block_no_random_offset",
                "Disable Block Random Offset",
                "禁用方块随机偏移"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.block_no_random_offset",
                "Disables random positional offsets applied to certain block models",
                "禁用部分方块模型应用的随机位置偏移"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.better_barrier",
                "Better Barrier",
                "优化屏障方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.better_barrier",
                "Shows barrier blocks while holding a barrier item",
                "手持屏障时显示屏障方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.better_structure_void",
                "Better Structure Void",
                "优化结构空位方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.better_structure_void",
                "Shows structure void blocks as full cubes while holding a structure void item",
                "手持结构空位时以完整方块显示结构空位"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.better_light",
                "Better Light Block",
                "优化光源方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.better_light",
                "Shows light blocks while holding a light item",
                "手持光源方块时显示光源方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.force_render_technical_blocks",
                "Force Render Technical Blocks",
                "强制显示技术方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.force_render_technical_blocks",
                "Always shows technical blocks without holding their item",
                "无需手持对应物品，始终显示技术方块"
        );


        languageProviderManager.addTranslation(
                "lucidity.config.features.name.b36_preview",
                "B36 Destination Preview",
                "b36目的地预览"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.b36_preview",
                "Preview b36 destination.",
                "预览b36地目的地"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.fluid_source_highlight",
                "Fluid Source Highlight",
                "流体源高亮"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.fluid_source_highlight",
                "Allows fluid source to use custom textures.",
                "允许流体源使用自定义材质"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.command_helper",
                "Command Helper",
                "命令助手"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.command_helper",
                "While typing /fill, /clone or /particle in chat, previews the target area or particles in the world.",
                "在聊天栏输入 /fill、/clone 或 /particle 时，在世界中预览目标区域或粒子"
        );

// Explosion Visualizer - 爆炸可视化
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.name.explode_timer",
                "Explosion Timer",
                "爆炸计时器"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.comment.explode_timer",
                "Display explosion timer information",
                "显示爆炸计时信息"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.name.main_render",
                "Enable Explosion Visualizer",
                "启用爆炸可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.comment.main_render",
                "Main toggle for explosion visualization rendering",
                "爆炸可视化渲染的主开关"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.name.explosion_center",
                "Explosion Center",
                "爆炸中心"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.comment.explosion_center",
                "Display the center point of explosions",
                "显示爆炸的中心点"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.name.block_destruction",
                "Block Destruction",
                "方块破坏"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.comment.block_destruction",
                "Visualize blocks affected by explosion destruction",
                "可视化受爆炸破坏影响的方块"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.name.block_ray_cast",
                "Block Ray Cast",
                "方块射线投射"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.comment.block_ray_cast",
                "Display ray casting lines from explosion to blocks",
                "显示从爆炸到方块的射线投射线"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.name.entity_sample_points",
                "Entity Sample Points",
                "实体采样点"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.comment.entity_sample_points",
                "Show sample points used for entity explosion damage calculation",
                "显示用于实体爆炸伤害计算的采样点"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.name.sample_point_ray_cast",
                "Sample Point Ray Cast",
                "采样点射线投射"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.explosion_visualizer.comment.sample_point_ray_cast",
                "Display ray casting from entity sample points to explosion",
                "显示从实体采样点到爆炸的射线投射"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.image_rendering.name.image_rendering",
                "Image Rendering",
                "图像渲染"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.image_rendering.comment.image_rendering",
                "Enables rendering images in the world using blocks",
                "启用使用方块在世界中渲染图像"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.image_rendering.name.images",
                "Images",
                "图像列表"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.image_rendering.comment.images",
                "List of images to be rendered \n(<image_source(Path/URL)>;<image_id>;<position(x,y,z)>;<rotation(x,y,z)>;<scale(x,y)>)",
                "需要渲染的图像列表 \n例:(<image_source(Path/URL)>;<image_id>;<position(x,y,z)>;<rotation(x,y,z)>;<scale(x,y)>)"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.image_rendering.name.pixels_per_block",
                "Pixels per Block",
                "每方块像素数"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.image_rendering.comment.pixels_per_block",
                "Number of image pixels represented by a single block",
                "单个方块所表示的图像像素数量"
        );

        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.add_file", "Add from File", "从文件添加");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.add_url", "Add URL", "添加 URL");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.added", "Added %s image(s)", "已添加 %s 张图片");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.browse", "Browse", "选择");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.busy", "A file dialog is already open", "文件选择窗口已经打开");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.dialog_filter", "Images", "图片文件");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.dialog_title", "Select images", "选择图片");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.empty", "Add an image on the left", "在左侧添加图片");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.failed", "Cannot load this image", "无法加载这张图片");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.frames", "%s frames", "%s 帧");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.invalid_entry", "This entry cannot be parsed", "这条配置无法解析");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.invalid_name", "Names cannot be empty or contain ;", "名字不能为空，也不能包含 ;");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.invalid_value", "Invalid value for %s", "%s 的值无效");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.loading", "Loading...", "加载中...");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.position", "Position", "位置");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.rejected", "Skipped %s unsupported file(s)", "跳过了 %s 个不支持的文件");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.remove", "Remove", "删除");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.rotation", "Rotation", "旋转");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.scale", "Scale", "缩放");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.source", "Source", "来源");
        languageProviderManager.addTranslation("lucidity.config.image_rendering.gui.url_title", "Add image by URL or path", "通过 URL 或路径添加图片");

        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.invisible_entity_alpha",
                "Invisible Entity Transparency",
                "隐形实体透明度"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.invisible_entity_alpha",
                "Transparency level used when rendering invisible entities (0.0 = fully invisible, 1.0 = fully visible)",
                "渲染隐形实体时使用的透明度（0.0 为完全不可见，1.0 为完全可见）"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.nether_portal_preview",
                "Nether Portal Preview",
                "地狱门对面预览"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.nether_portal_preview",
                "Records the blocks around both portals when you travel through a nether portal. Sneak and right-click the portal with an empty hand to overlay the scene on the other side; do it again or travel through to hide it",
                "经过地狱门传送时记录两侧门周围的方块。空手潜行右键地狱门，把门对面的场景叠加显示出来；再次右键或传送到对面后消失"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.portal_preview_radius",
                "Portal Preview Radius",
                "地狱门预览记录半径"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.portal_preview_radius",
                "Radius of the sphere around a portal that is recorded when you travel through it",
                "传送时记录门周围球形范围的半径"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.portal_preview_alpha",
                "Portal Preview Transparency",
                "地狱门预览透明度"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.portal_preview_alpha",
                "Opacity the portal preview fades in to (0.0 = invisible, 1.0 = opaque)",
                "地狱门预览淡入后的最终不透明度（0.0 为不可见，1.0 为不透明）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.portal_preview_fade_seconds",
                "Portal Preview Fade-in Time",
                "地狱门预览淡入时间"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.portal_preview_fade_seconds",
                "Seconds the portal preview takes to fade in",
                "地狱门预览淡入所用的秒数"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.portal_preview_delete_broken",
                "Delete Preview of Broken Portals",
                "门被破坏时删除预览"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.portal_preview_delete_broken",
                "When a recorded portal is found broken, delete its preview record and local file",
                "发现记录过的门被破坏时，删除它的预览记录和本地文件"
        );
        languageProviderManager.addTranslation(
                "lucidity.portal_preview.no_record",
                "No preview recorded for this portal yet",
                "这个门还没有记录过对面的场景"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.mob_chase_range",
                "Mob Chase Range",
                "生物追踪范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.mob_chase_range",
                "Draws the follow range of hostile mobs and iron golems, the distance within which they can pick a target. In singleplayer the exact value is read from the integrated server; on a server only the entity type's default is known",
                "画出敌对生物和铁傀儡的追踪范围，即能锁定目标的距离。单人游戏从内置服务端读取准确数值，在服务器上只能得到该实体类型的默认值"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.mob_eye_line",
                "Mob Eye-Line Connection",
                "生物视线连线"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.mob_eye_line",
                "Connects hostile mobs and iron golems to potential targets inside their follow range: green when the line of sight is clear, red up to the block that blocks it",
                "把敌对生物和铁傀儡与追踪范围内的潜在目标连线：视线畅通为绿色，被遮挡时红线画到挡住视线的方块处"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.warden_sonic_boom_range",
                "Warden Sonic Boom Range",
                "监守者音爆范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.warden_sonic_boom_range",
                "While a warden charges a sonic boom, shows the cylinder its target has to be in to get hit (15 blocks horizontally, 20 blocks up or down)",
                "监守者蓄力音爆时，显示目标必须处于其中才会被击中的圆柱范围（水平 15 格，上下各 20 格）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.tree_growth_space_visualize",
                "Tree Growth Space Display",
                "树木生长空间显示"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.tree_growth_space_visualize",
                "Show the space each nearby sapling, mangrove propagule or azalea needs to grow into a tree, mark the blocks in the way, and label the chance that the next growth attempt succeeds",
                "显示附近树苗、红树胎生苗和杜鹃丛长成树所需的空间，标出挡路的方块，并标注下一次生长尝试成功的概率"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.tree_growth_space_range",
                "Tree Growth Space Range",
                "树木生长空间显示范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.tree_growth_space_range",
                "Radius in blocks around the player to search for saplings",
                "在玩家周围多少格内搜索树苗"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.tree_growth_space_color",
                "Tree Growth Space Color",
                "树木生长空间颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.tree_growth_space_color",
                "Color of the space a tree needs to grow",
                "树木生长所需空间的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.tree_growth_blocker_color",
                "Tree Growth Blocker Color",
                "树木生长阻挡方块颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.tree_growth_blocker_color",
                "Color of blocks that stop a tree from growing",
                "阻止树木生长的方块的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.render_key_presses",
                "Render Key Presses",
                "显示按键"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.render_key_presses",
                "Show the keys and mouse buttons currently held at the bottom right corner of the screen",
                "在屏幕右下角显示当前按住的按键和鼠标键"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.enhanced_world_border",
                "Enhanced World Border",
                "增强世界边界"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.enhanced_world_border",
                "Also draws the world border pattern at the build height limit and the bottom of the world, fading in as you get close",
                "在建筑高度上限和世界底部也画出世界边界的条纹，靠近时逐渐显现"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.enhanced_world_border_distance",
                "Enhanced World Border Distance",
                "增强世界边界显示距离"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.enhanced_world_border_distance",
                "How many blocks from the top or bottom of the world the border starts to fade in",
                "离世界顶部或底部多少格时边界开始淡入"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.enhanced_world_border_alpha",
                "Enhanced World Border Opacity",
                "增强世界边界不透明度"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.enhanced_world_border_alpha",
                "Opacity of the top and bottom border when you touch it (0.0 = invisible, 1.0 = same as the vanilla border)",
                "贴近顶部或底部边界时的不透明度（0.0 为不可见，1.0 与原版边界相同）"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.raid_visualize",
                "Raid Visualizer",
                "劫掠可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.raid_visualize",
                "Shows every raid in your dimension: its center, the 96-block range in which players and villagers count as in the raid, the 112-block range past which raiders drop out, wave, Raid Omen level, status, raiders and health left, the countdown and spawn point of the next wave, each raider's wave and captain, the village sections around the center, and the path the center took each time it moved. The data is read from the integrated server, so this only works in singleplayer and shows nothing on a multiplayer server",
                "显示当前维度中每个劫掠的信息：中心、玩家和村民被视为处于劫掠中的 96 格范围、袭击者超出后脱离劫掠的 112 格范围、波次、袭击之兆等级、状态、剩余袭击者和生命值、下一波的倒计时和生成点、每个袭击者所属波次和队长，中心附近的村庄区段，以及中心每次迁移的轨迹。数据从内置服务端读取，所以只在单人游戏中生效，在多人服务器上不显示任何内容"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.raid_visualize_ranges",
                "Raid Ranges",
                "劫掠范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.raid_visualize_ranges",
                "Draw the 96-block raid range and the 112-block raider drop-out range as three circles each around the raid center (both are spheres in game)",
                "以劫掠中心为圆心，各用三个圆画出 96 格劫掠范围和 112 格袭击者脱离范围（游戏中二者都是球形）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.raid_visualize_raiders",
                "Raid Raider Labels",
                "劫掠袭击者标注"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.raid_visualize_raiders",
                "Label each raider with its wave, mark the captains, and draw a line from each raider to the raid center",
                "在每个袭击者头顶标出所属波次并标记队长，再从每个袭击者向劫掠中心画一条线"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.raid_visualize_village_sections",
                "Raid Village Sections",
                "劫掠村庄区段"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.raid_visualize_village_sections",
                "Outline the sections within 2 sections of the raid center that count as part of a village. When the center is no longer in a village section, the raid moves its center to the nearest outlined one, or is lost if there is none",
                "框出劫掠中心周围 2 个区段内被判定为村庄的区段。中心不在村庄区段内时，劫掠会把中心移到最近的框出区段，没有则判定失败"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.raid_range_color",
                "Raid Range Color",
                "劫掠范围颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.raid_range_color",
                "Color of the raid center and the 96-block raid range",
                "劫掠中心和 96 格劫掠范围的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.raid_removal_range_color",
                "Raider Drop-out Range Color",
                "袭击者脱离范围颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.raid_removal_range_color",
                "Color of the 112-block range past which raiders drop out of the raid",
                "袭击者超出后脱离劫掠的 112 格范围的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.raid_raider_color",
                "Raider Color",
                "袭击者标注颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.raid_raider_color",
                "Color of the lines from raiders to the raid center and of their wave labels",
                "袭击者到劫掠中心的连线及其波次标签的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.raid_wave_spawn_color",
                "Next Wave Spawn Color",
                "下一波生成点颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.raid_wave_spawn_color",
                "Color of the spot the next wave will spawn at, once the raid has picked it",
                "劫掠选定后，下一波生成位置的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.raid_village_section_color",
                "Raid Village Section Color",
                "劫掠村庄区段颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.raid_village_section_color",
                "Color of the village section outlines around the raid center",
                "劫掠中心周围村庄区段边框的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.header",
                "Raid #%s · %s",
                "劫掠 #%s · %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.status.ongoing",
                "Ongoing",
                "进行中"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.status.victory",
                "Victory",
                "胜利"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.status.loss",
                "Defeat",
                "失败"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.status.stopped",
                "Stopped",
                "已停止"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.center",
                "Center %s, %s, %s",
                "中心 %s, %s, %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.inactive",
                "Center chunk not loaded, raid paused",
                "中心区块未加载，劫掠暂停"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.wave",
                "Wave %s / %s",
                "波次 %s / %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.wave_bonus",
                "Wave %s / %s (+1 bonus)",
                "波次 %s / %s（+1 额外波）"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.omen",
                "Raid Omen level %s / %s",
                "袭击之兆等级 %s / %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.raiders",
                "Raiders %s · health %s / %s",
                "袭击者 %s · 生命值 %s / %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.next_wave",
                "Next wave in %ss",
                "下一波 %s 秒后"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.celebration",
                "Raid removed in %ss",
                "%s 秒后移除劫掠"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.timeout",
                "Times out in %s",
                "超时倒计时 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.not_village",
                "Center is not in a village section",
                "中心不在村庄区段内"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.wave_spawn",
                "Next wave spawn",
                "下一波生成点"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.raider",
                "Wave %s",
                "第 %s 波"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.raider_leader",
                "Wave %s captain",
                "第 %s 波 队长"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.raid_center_trail_color",
                "Raid Center Trail Color",
                "劫掠中心迁移轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.raid_center_trail_color",
                "Color of the path the raid center took each time it moved to a nearby village section, and of the earlier centers on it",
                "劫掠中心每次迁移到附近村庄区段所经过的路径以及旧中心标记的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.raid_visualize.center_moved",
                "Center moved %s times",
                "中心已迁移 %s 次"
        );

        languageProviderManager.addTranslation(
                "lucidity.config.features.name.spear_attack_visualize",
                "Spear Attack Visualizer",
                "长矛攻击可视化"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.spear_attack_visualize",
                "While you hold a spear, draws the line its jab and charge check for hits: along your view from the minimum to the maximum reach, extended by how far you moved forward in the last tick and cut short by blocks. While charging, the line turns red when your current speed can still dismount, knock back or damage. Predictions are made on the client with the same rules the server uses; damage leaves out enchantments, armor and other damage reduction",
                "手持长矛时画出戳刺和冲锋检测命中的线段：沿视线从最小攻击距离到最大攻击距离，末端再延长上一刻向前移动的距离，被方块挡住时截短。冲锋时如果按当前速度还能让目标下马、击退或受到伤害，线段变红。预测在客户端按服务端的同一套规则计算；伤害不含附魔、护甲及其他减伤"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.block_state_item_model",
                "Block State Item Models",
                "方块状态物品模型"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.block_state_item_model",
                "Items carrying a block_state component displays it's corresponding model.",
                "带 block_state 组件的物品按状态显示模型"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.spear_attack_targets",
                "Spear Target Prediction",
                "长矛目标预测"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.spear_attack_targets",
                "Outline every entity your spear would hit (its hitbox grown by the spear's hitbox margin) and label it with the predicted damage, knockback and dismount, or with the contact cooldown left once a charge has touched it",
                "框出长矛会命中的每个实体（碰撞箱按长矛的判定余量外扩），并标出预计伤害、是否击退和下马；冲锋已经碰到过的实体显示剩余的接触冷却"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.spear_attack_readout",
                "Spear Speed Readout",
                "长矛速度读数"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.spear_attack_readout",
                "Show a readout below the crosshair: the jab damage and reach, or while charging, your speed along your view in blocks per second, the speed each effect needs and how long each effect window stays open",
                "在准心下方显示读数：戳刺的伤害和范围；冲锋时显示视线方向上的速度（格/秒）、各效果所需速度以及各效果窗口的剩余时间"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.spear_attack_mobs",
                "Mob Spear Reach",
                "生物长矛范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.spear_attack_mobs",
                "Draw the reach line of mobs holding a spear within 32 blocks. Mobs reach half as far as players and need a fifth of the speed for each charge effect",
                "画出 32 格内手持长矛的生物的攻击线段。生物的攻击距离是玩家的一半，冲锋各效果所需速度是玩家的五分之一"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.spear_attack_range_color",
                "Spear Reach Color",
                "长矛范围颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.spear_attack_range_color",
                "Color of your spear's reach line when it is ready to jab",
                "可以戳刺时长矛攻击线段的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.spear_attack_charge_color",
                "Spear Charge Color",
                "长矛冲锋有效颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.spear_attack_charge_color",
                "Color of the reach line while a charge can still dismount, knock back or damage at the current speed",
                "冲锋按当前速度仍能下马、击退或造成伤害时线段的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.spear_attack_inactive_color",
                "Spear Inactive Color",
                "长矛无效颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.spear_attack_inactive_color",
                "Color of the reach line and target outlines while the jab is recharging or the charge is winding up, too slow or past its windows",
                "戳刺尚未蓄满，或冲锋蓄势中、速度不足、窗口已过时，线段和目标边框的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.spear_attack_target_color",
                "Spear Target Color",
                "长矛目标颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.spear_attack_target_color",
                "Color of the outlines and labels of entities your spear would affect",
                "长矛会影响到的实体的边框和标签颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.spear_attack_mob_color",
                "Mob Spear Reach Color",
                "生物长矛范围颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.spear_attack_mob_color",
                "Color of the reach line of mobs holding a spear",
                "手持长矛的生物攻击线段的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.jab",
                "Jab · %s damage · reach %s",
                "戳刺 · 伤害 %s · 范围 %s 格"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.jab_charging",
                "Jab recharging %s%%",
                "戳刺蓄力 %s%%"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.winding_up",
                "Charge winding up · %ss",
                "冲锋蓄势 · 还需 %s 秒"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.charge",
                "Charge %ss · speed %s b/s · reach %s",
                "冲锋 %s 秒 · 速度 %s 格/秒 · 范围 %s 格"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.condition",
                "%s: speed ≥ %s · %ss left",
                "%s：速度 ≥ %s · 剩 %s 秒"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.condition_relative",
                "%s: relative speed ≥ %s · %ss left",
                "%s：相对速度 ≥ %s · 剩 %s 秒"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.condition_over",
                "%s: window over",
                "%s：窗口已过"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.blocked",
                "Blocked by a block before the minimum reach",
                "最小攻击距离内被方块挡住"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.effect.dismount",
                "Dismount",
                "下马"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.effect.knockback",
                "Knockback",
                "击退"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.effect.damage",
                "Damage",
                "伤害"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.target_damage",
                "%s damage",
                "伤害 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.target_damage_enchanted",
                "%s damage + enchantments",
                "伤害 %s + 附魔"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.target_none",
                "No effect",
                "无效果"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.target_cooldown",
                "Contact cooldown %s ticks",
                "接触冷却 %s 刻"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.target_winding_up",
                "Charge winding up",
                "冲锋蓄势中"
        );

        //======SUBMIT========
        languageProviderManager.submit(pack);
    }
}
