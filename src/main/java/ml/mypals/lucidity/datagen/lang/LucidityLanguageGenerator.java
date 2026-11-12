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
        languageProviderManager.addTranslation(
                "lucidity.flashback.hidden_transparency",
                "Hidden Transparency",
                "隐藏方块透明度"
        );
        languageProviderManager.addTranslation(
                "lucidity.flashback.keyframe.hidden_transparency",
                "SelectiveRendering",
                "选择性渲染"
        );
        languageProviderManager.addTranslation(
                "lucidity.flashback.target",
                "Target",
                "目标"
        );
        languageProviderManager.addTranslation(
                "lucidity.flashback.target.global",
                "Global",
                "全局"
        );
        languageProviderManager.addTranslation(
                "lucidity.flashback.target.area",
                "Area %s",
                "选区 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.flashback.target.area_missing",
                "Area %s (gone)",
                "选区 %s（已不存在）"
        );
        //======TABS========
        languageProviderManager.addTranslation("lucidity.config_gui.other","Hotkeys & Other","热键与其它");
        languageProviderManager.addTranslation("lucidity.config_gui.explosion_visualizer","Explosion Visualizer","爆炸可视化");
        languageProviderManager.addTranslation("lucidity.config_gui.features","Features","功能");
        languageProviderManager.addTranslation("lucidity.config_gui.selective_rendering","Selective Rendering","选择性渲染");
        languageProviderManager.addTranslation("lucidity.config_gui.block_glow","Block Glow","方块发光");
        languageProviderManager.addTranslation(
                "lucidity.config_gui.shader_bypass",
                "Shader Bypass",
                "光影绕过"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.enabled",
                "Bypass: ON",
                "绕过：开"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.disabled",
                "Bypass: OFF",
                "绕过：关"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.on",
                "ON",
                "开"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.off",
                "OFF",
                "关"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.installed",
                "Installed",
                "已安装"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.not_installed",
                "Not installed",
                "未安装"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.toggle_hint",
                "When on, these world overlays are not affected by the shader pack; when off, the mod renders as it originally did",
                "开启后，这些世界覆盖层不受光影包效果影响；关闭后恢复模组原本的渲染"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.gui.saved_hint",
                "Changes apply immediately and are saved automatically.",
                "修改后立即生效，自动保存。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.multi_server_chat",
                "Multi-Server Chat",
                "多服务器聊天"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.main_tab",
                "Main",
                "主服务器"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.toast",
                "[%s] %s",
                "[%s] %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.disconnected",
                "%s disconnected: %s",
                "%s 已断开：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.not_connected",
                "%s is not connected",
                "%s 未连接"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.unknown_host",
                "Unknown host",
                "未知主机"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.closed",
                "Disconnected by user",
                "已手动断开"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.transferring",
                "Transferring to another server",
                "正在转移到其它服务器"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.code_of_conduct",
                "This server has a code of conduct. Join it normally once and accept it first.",
                "这个服务器有行为准则，请先正常进入一次并接受。"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.version_mismatch",
                "The server runs %s, a different version. Install ViaFabricPlus to join it",
                "服务器版本为 %s，与客户端不同。安装 ViaFabricPlus 后才能连接"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.unsupported_version",
                "The server runs %s, which ViaFabricPlus can't translate",
                "服务器版本为 %s，ViaFabricPlus 不支持该版本"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.via_warning",
                "Connecting to a %s server through ViaFabricPlus; this may be unstable",
                "通过 ViaFabricPlus 连接 %s 服务器，可能不稳定"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.status.offline",
                "Offline",
                "离线"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.status.connecting",
                "Connecting",
                "连接中"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.status.logging_in",
                "Logging in",
                "登录中"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.status.configuring",
                "Configuring",
                "配置中"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.status.online",
                "Online",
                "在线"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.online_for",
                "for %s",
                "已在线 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.version",
                "Server %s",
                "服务器 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.version_via",
                "Server %s (ViaFabricPlus)",
                "服务器 %s（ViaFabricPlus）"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.connect",
                "Connect",
                "连接"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.disconnect",
                "Disconnect",
                "断开"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.remove",
                "Remove",
                "删除"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.stats.rates",
                "In %s/s | Out %s/s | Dropped %s/s | CPU %s + %s ms/s",
                "接收 %s/s | 发送 %s/s | 丢弃 %s 包/s | CPU %s + %s ms/s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.stats.totals",
                "Total in %s | out %s | dropped %s packets (%s)",
                "累计接收 %s | 发送 %s | 丢弃 %s 个包（%s）"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.send",
                "Send",
                "发送"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.message_hint",
                "Message or /command",
                "消息或 /命令"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.no_messages",
                "No messages yet",
                "暂无消息"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.select_hint",
                "Select a server on the left to chat. Click empty space to come back here.",
                "在左侧选中服务器即可聊天，点击列表空白处回到这里。"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.alert.damage",
                "Took damage: %s → %s health",
                "受到伤害：生命 %s → %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.alert.death",
                "Died: %s",
                "已死亡：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.alert.player",
                "Player nearby: %s (%s m)",
                "附近出现玩家：%s（%s 米）"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.vitals",
                "Health %s | Food %s | %s | %s",
                "生命 %s | 饥饿 %s | %s | %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.dead",
                "Dead: %s",
                "已死亡：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.respawn",
                "Respawn",
                "重生"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.switch",
                "Switch here",
                "切换过去"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.switch_hint",
                "Leave the current world and join this server normally. A multiplayer server you leave becomes a side connection.",
                "退出当前世界并正常进入这个服务器。离开的多人服务器会自动变成次连接。"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.show_inventory",
                "Inventory",
                "背包"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.show_chat",
                "Chat",
                "聊天"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.inventory_offline",
                "Not in game on this server",
                "不在这个服务器的游戏中"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.use",
                "Use",
                "使用"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.use_hint",
                "Use the item in the selected hotbar slot: eat, drink, throw a pearl. Click a number under the hotbar to select a slot.",
                "使用快捷栏选中格子的物品：吃、喝、扔珍珠。点击快捷栏下方的数字选择格子。"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.swap_hands",
                "Offhand",
                "副手"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.swap_hands_hint",
                "Swap the selected hotbar item with the offhand. Hover a slot and press F to swap that slot instead.",
                "把快捷栏选中的物品和副手交换。鼠标悬停在格子上按 F 可以交换那一格。"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.drop_one",
                "Drop",
                "丢一个"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.drop_one_hint",
                "Drop one of the selected hotbar item. Hover a slot and press Q to drop from it, Ctrl+Q for the stack.",
                "丢出快捷栏选中物品中的一个。鼠标悬停在格子上按 Q 丢那一格，Ctrl+Q 丢整组。"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.drop_stack",
                "Drop stack",
                "丢一组"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.drop_stack_hint",
                "Drop the whole selected hotbar stack.",
                "丢出快捷栏选中的整组物品。"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.view_3d",
                "3D view",
                "3D 视窗"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.view_3d_hint",
                "Open a first-person view of this server. Drag with the mouse to look around; the server sees the same direction.",
                "打开这个服务器的第一人称视窗。按住鼠标拖动转视角，服务器那边的朝向会同步。"
        );
        languageProviderManager.addTranslation(
                "lucidity.side_view.title",
                "%s — 3D view",
                "%s — 3D 视窗"
        );
        languageProviderManager.addTranslation(
                "lucidity.side_view.hint",
                "Click the view to take control · Esc releases the mouse · WASD move · left click attack/mine · right click use",
                "点击画面接管鼠标 · Esc 释放 · WASD 移动 · 左键攻击/挖掘 · 右键使用"
        );
        languageProviderManager.addTranslation(
                "lucidity.side_view.offline",
                "Not in game on this server",
                "不在这个服务器的游戏中"
        );
        languageProviderManager.addTranslation(
                "lucidity.side_view.health",
                "Health %s | Food %s",
                "生命 %s | 饥饿 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.side_view.dead",
                "Dead",
                "已死亡"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.last_disconnect",
                "Last disconnect: %s",
                "上次断开：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.add_title",
                "Add server",
                "添加服务器"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.add",
                "Add",
                "添加"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.address_hint",
                "Address, e.g. localhost:25566",
                "地址，例如 localhost:25566"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.add_failed",
                "Couldn't add %s: empty or already in the list",
                "无法添加 %s：地址为空或已在列表中"
        );
        languageProviderManager.addTranslation(
                "lucidity.multi_server_chat.gui.from_server_list",
                "From your server list:",
                "从服务器列表添加："
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.world_eater_helper",
                "World Eater Helper",
                "世吞助手"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.enabled",
                "Enabled",
                "已开启"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.disabled",
                "Disabled",
                "已关闭"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.toggle_hint",
                "Turns the World Eater Mine Helper on or off",
                "开启或关闭世吞助手"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.add",
                "Add",
                "添加"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.add_hint",
                "Adds the typed rule, or the first search result if the text is not a valid rule",
                "添加输入的规则；输入的不是有效规则时，添加第一个搜索结果"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.search_hint",
                "Search blocks or #tags",
                "搜索方块或 #标签"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.results",
                "%s results, click one to add it",
                "%s 个结果，点击添加"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.tags_not_loaded",
                "Block tags are available after joining a world",
                "进入世界后才能使用方块标签"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.no_results",
                "No matching blocks or tags",
                "没有匹配的方块或标签"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.added_mark",
                "✔ Added",
                "✔ 已添加"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.block_count",
                "%s blocks",
                "%s 个方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.remove",
                "Remove",
                "删除"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.duplicate",
                "%s is already a target",
                "%s 已在目标列表中"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.added",
                "Added %s",
                "已添加 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.invalid_rule",
                "Not a valid block, tag or rule: %s",
                "不是有效的方块、标签或规则：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.invalid",
                "Unknown block, tag or state",
                "未知的方块、标签或状态"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.any",
                "Any block",
                "任意方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.empty_tag",
                "This tag has no blocks",
                "这个标签不包含方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.states",
                "States: %s",
                "状态：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.world_eater_helper.gui.more",
                "…and %s more",
                "……还有 %s 个"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.lucidity",
                "Lucidity",
                "Lucidity"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.lucidity",
                "Lucidity's rendering that does not go through Ryan's Rendering Kit, currently image rendering. Visualizers drawn with RRK follow the Ryan's Rendering Kit switch.",
                "Lucidity 不经过 Ryan's Rendering Kit 的渲染，目前是图片渲染。RRK 画的可视化由 Ryan's Rendering Kit 一项控制。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.ryansrenderingkit",
                "Ryan's Rendering Kit",
                "Ryan's Rendering Kit"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.ryansrenderingkit",
                "Every shape drawn by Ryan's Rendering Kit, including Lucidity's own visualizers (immediate, batched and buffered).",
                "Ryan's Rendering Kit 绘制的所有形状，包括 Lucidity 自己的可视化（立即、批量和缓冲三种渲染方式）。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.minihud",
                "MiniHUD",
                "MiniHUD"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.minihud",
                "Shapes, boundaries and other world overlays drawn through MaLiLib. HUD text is not affected.",
                "通过 MaLiLib 绘制的形状、边界等世界覆盖层，不影响 HUD 文字。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.tweakeroo",
                "Tweakeroo",
                "Tweakeroo"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.tweakeroo",
                "Placement helpers and other world overlays drawn through MaLiLib. The mod's other features are not affected.",
                "通过 MaLiLib 绘制的放置辅助等世界覆盖层，不影响模组的其他功能。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.litematica",
                "Litematica",
                "Litematica"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.litematica",
                "Selection boxes and other world overlays drawn through MaLiLib. Schematic block rendering is not included.",
                "通过 MaLiLib 绘制的选区框等世界覆盖层，不包含投影方块渲染。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.tweakermore",
                "TweakerMore",
                "TweakerMore"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.tweakermore",
                "World overlays drawn by TweakerMore. Its other tweaks are not affected.",
                "TweakerMore 绘制的世界覆盖层，不影响其他调整功能。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.masa_gadget_mod",
                "MasaGadget",
                "MasaGadget"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.masa_gadget_mod",
                "Villager bed and workstation tracers, and entity info such as restock time and zombie villager conversion countdown. Supported up to Minecraft 26.2.",
                "村民床与工作站追踪，以及补货时间、转化倒计时等实体悬浮信息。支持至 Minecraft 26.2。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.worldeditcui",
                "WorldEdit CUI",
                "WorldEdit CUI"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.worldeditcui",
                "WorldEdit selection outlines and grids.",
                "WorldEdit 选区线框和网格。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.carpet",
                "Carpet",
                "Carpet"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.carpet",
                "Scarpet shapes from Carpet and micro timing markers from Carpet TIS Addition. Both share Carpet's renderer, so this switch covers both.",
                "Carpet 本体的 scarpet 图形和 Carpet TIS Addition 的微时序标记。两者共用 Carpet 渲染器，由此开关统一控制。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.malilib",
                "MaLiLib",
                "MaLiLib"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.malilib",
                "Other world overlays drawn through MaLiLib. Mods listed separately keep their own switch.",
                "其他通过 MaLiLib 绘制的世界覆盖层；已单独列出的模组由各自的开关控制。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.name.minecraft",
                "Minecraft",
                "Minecraft"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.shader_bypass.comment.minecraft",
                "Vanilla debug shapes and gizmos such as chunk borders. Normal world rendering is not affected.",
                "区块边界等原版调试图形与 Gizmo，不影响正常的世界渲染。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.open_screen",
                "Open original screen",
                "打开原界面"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.modules",
                "Modules",
                "独立模块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.search",
                "Search all settings",
                "搜索全部设置"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.settings",
                "Settings %s",
                "设置 %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.settings_open",
                "Settings ▲",
                "设置 ▲"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.no_results",
                "No matching features",
                "没有匹配的功能"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.category.entities",
                "Entities",
                "实体与生物"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.category.bosses",
                "Bosses",
                "Boss 与破坏范围"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.category.redstone",
                "Redstone & Tech",
                "红石与技术"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.category.blocks",
                "Blocks & World",
                "方块与世界"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.category.navigation",
                "Navigation",
                "导航与传送"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.category.interface",
                "Interface & Tools",
                "界面与工具"
        );
        languageProviderManager.addTranslation(
                "lucidity.config_gui.category.unsorted",
                "Unsorted",
                "未分类"
        );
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
                "lucidity.config.other.name.exportable_list",
                "Export and Importable List",
                "可导入导出列表"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.other.comment.exportable_list",
                "Make ListConfigs can export and import content from clipboard",
                "使列表可以通过剪贴板导入导出内容"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.other.name.config_sidebar_width",
                "Config Sidebar Width",
                "配置界面侧边栏宽度"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.other.comment.config_sidebar_width",
                "Width of the navigation sidebar in the config screen, 0 for automatic",
                "配置界面左侧导航栏的宽度，0 为自动"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.other.name.config_sidebar_selected_color",
                "Sidebar Selection Color",
                "侧边栏选中颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.other.comment.config_sidebar_selected_color",
                "Highlight color of the current entry in the config screen sidebar",
                "配置界面左侧导航栏中当前分类的高亮颜色"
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
                "lucidity.config.selective_rendering.import_success",
                "Imported from clipboard!",
                "已从剪贴板导入！"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.import_fail",
                "Cant parse content in clipboard!",
                "无法解析剪贴板内容！"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.export_success",
                "Exported from clipboard!",
                "已导出到剪贴板！"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.import",
                "Import",
                "导入"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.export",
                "Export",
                "导出"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.wand",
                "Item used to select areas, blocks, entities, or particles",
                "用于选择区域、方块、实体或粒子的物品"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.selective_rendering.comment.hidden_transparency",
                "Transparency of hidden blocks.May not work with some shaders!",
                "影藏方块的透明度，可能与部分光影冲突。"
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
                "lucidity.config.selective_rendering.name.hidden_transparency",
                "Transparency",
                "透明度覆盖"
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
                "lucidity.title.all_configs",
                "All mods",
                "所有模组"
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
        languageProviderManager.addTranslation(
                "lucidity.info.wand.clearSelection",
                "Cancel(Shift + Left Click)",
                "取消(Shift + 左键)"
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
                "lucidity.config.colors.name.block_event_color",
                "BlockEvent Color",
                "方块事件颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.sound_color",
                "SoundEvent Color",
                "声源颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.mob_trajectory_color",
                "Mob Trajectory Color",
                "生物轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.self_trajectory_color",
                "Self Trajectory Color",
                "自身轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.player_trajectory_color",
                "Player Trajectory Color",
                "玩家轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.liner_trajectory_color",
                "Straight Projectile Trajectory Color",
                "直线投射物轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.far_trajectory_color",
                "Long Range Projectile Trajectory Color",
                "远程投射物轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.near_trajectory_color",
                "Thrown Projectile Trajectory Color",
                "投掷物轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.block_event_color",
                "Color for BlockEvent display",
                "方块事件的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.sound_color",
                "Color for SoundEvent display",
                "声源的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.mob_trajectory_color",
                "Trajectory color for mobs holding a projectile weapon",
                "手持投射武器的生物的轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.self_trajectory_color",
                "Trajectory color for your own held projectile weapon",
                "自己手持投射武器的轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.player_trajectory_color",
                "Trajectory color for other players",
                "其他玩家的轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.liner_trajectory_color",
                "Trajectory color for flying fireballs, wind charges, wither skulls and shulker bullets",
                "飞行中的火球、风弹、凋灵之首和潜影弹的轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.far_trajectory_color",
                "Trajectory color for flying arrows and tridents",
                "飞行中的箭和三叉戟的轨迹颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.near_trajectory_color",
                "Trajectory color for flying snowballs, eggs, ender pearls and potions",
                "飞行中的雪球、鸡蛋、末影珍珠和药水的轨迹颜色"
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
                "lucidity.config.features.name.arrow_camera",
                "Arrow Camera",
                "箭矢摄像机"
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
                "lucidity.config.features.name.trajectory",
                "Projectile Trajectory",
                "投掷物轨迹"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.sound_visualize",
                "Visualizes sound events in the world",
                "将游戏中的声音事件以可视化方式显示"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.trajectory",
                "Predict projectile paths and landing points for held projectile weapons and projectiles in flight",
                "预测手持投射武器和飞行中投射物的轨迹与落点"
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
                "lucidity.config.features.comment.arrow_camera",
                "Hold the sprint key while shooting a projectile to follow it with your camera, press the sneak key to return.",
                "射出抛射物时按住疾跑键可让视角跟随该抛射物，按潜行键退出"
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
                "List of images to be rendered (\n <image_source(Path/URL)>; \n<image_id>; \n<position(x,y,z)>;\n<rotation(x,y,z,w)>;\n<scale(x,y)> )",
                "需要渲染的图像列表 (\n <图像路径(Path/URL)>;\n<图像别名>;\n <位置(x,y,z)>;\n<旋转(x,y,z,w)>;\n<缩放(x,y)> \n)"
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
                "lucidity.config.features.name.placement_preview",
                "Placement Preview",
                "放置预览"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.placement_preview",
                "While holding a block, shows a translucent copy of what it will look like once placed where you are aiming: facing, slab half, stair shape, rail slopes, fence and wall connections, both halves of doors and beds, and what the placement sets off right away, such as tripwires hooking up, redstone dust carrying power, lamps and doors reacting, a sponge soaking up water or a golem being built",
                "手持方块时，在准星指向的位置半透明地显示放下后的样子：朝向、半砖上下、楼梯形状、铁轨坡度、栅栏和墙的连接、门和床的两半，以及放下后立即引起的变化，例如拌线钩连上、红石线带上信号、灯和门响应信号、海绵吸水或者生成傀儡"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.fluid_flow_preview",
                "Fluid Flow Preview",
                "流体流向预览"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.fluid_flow_preview",
                "While holding a bucket of water, lava or another fluid, shows translucent fluid where the poured fluid will end up and how high it will stand in each block. Computed on the client from the fluid spreading rules; different fluids meeting are not simulated",
                "手持水桶、岩浆桶或其它装有流体的桶时，半透明地显示倒出的流体最终会流到哪里、每格有多高。在客户端按流体扩散规则计算，不模拟不同流体相遇"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.placement_preview_neighbors",
                "Placement Preview Other Blocks",
                "放置预览显示其它方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.placement_preview_neighbors",
                "Also show other blocks that change or disappear when you place, such as a fence gaining a connection, a lamp lighting up or water soaked up by a sponge",
                "同时显示放下后会变化或消失的其它方块，例如多出一个连接的栅栏、被点亮的灯或被海绵吸走的水"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.placement_preview_see_through",
                "Placement Preview Through Walls",
                "放置预览透视"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.placement_preview_see_through",
                "Draw newly placed blocks of the preview on top of other blocks instead of letting them hide it. Changes to blocks that are already there are always drawn on top",
                "新放下的方块画在其它方块之上，不被遮挡。已有方块的变化总是画在最上层"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.fluid_flow_preview_see_through",
                "Fluid Flow Preview Through Walls",
                "流体流向预览透视"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.fluid_flow_preview_see_through",
                "Draw the fluid flow preview on top of other blocks instead of letting them hide it",
                "流体流向预览画在其它方块之上，不被遮挡"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.fluid_flow_preview_max_blocks",
                "Fluid Flow Preview Block Limit",
                "流体流向预览格数上限"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.fluid_flow_preview_max_blocks",
                "Largest number of blocks the fluid flow preview fills before it stops, so a big cave does not freeze the game",
                "流体流向预览最多填充的格数，超过就停止，避免大空腔卡顿"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.fluid_flow_preview_radius",
                "Fluid Flow Preview Radius",
                "流体流向预览半径"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.fluid_flow_preview_radius",
                "Furthest horizontal distance from where the fluid is poured that the preview follows it",
                "预览跟随流体的最远水平距离（从倒出的位置算起）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.placement_preview_color",
                "Placement Preview Color",
                "放置预览颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.placement_preview_color",
                "Tint and opacity of the placement preview (white keeps the block's own colors)",
                "放置预览的染色和不透明度（白色保留方块原本的颜色）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.placement_preview_removal_color",
                "Placement Preview Removal Color",
                "放置预览消失方块颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.placement_preview_removal_color",
                "Tint and opacity of blocks the placement will remove, such as water a sponge soaks up or the blocks that become a golem",
                "放下后会消失的方块的染色和不透明度，例如被海绵吸走的水、组成傀儡的方块"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.fluid_flow_preview_color",
                "Fluid Flow Preview Color",
                "流体流向预览颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.fluid_flow_preview_color",
                "Tint and opacity of the fluid flow preview (white keeps the fluid's own colors)",
                "流体流向预览的染色和不透明度（白色保留流体原本的颜色）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.advanced_advanced_tooltip",
                "Advanced Advanced Tooltips",
                "高级的高级工具提示"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.advanced_advanced_tooltip",
                "Shows the properties of the corresponding block in the tooltip of block items. Which entries are shown is set by Block Tooltip Attributes in Generic.",
                "在方块物品的提示中显示对应方块的属性。显示哪些条目由通用设置里的“方块提示属性”决定。"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.malilib_message_toasts",
                "Message Toasts",
                "消息提示条"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.malilib_message_toasts",
                "Shows messages from malilib mods (hotkey toggles, Litematica and the like, and the messages inside their config screens) as small toasts that slide in from a screen corner and stack, instead of the box in the middle of the screen and the action bar.\nTurn off to get malilib's own look back",
                "把 malilib 系模组的消息（热键开关、投影等模组的提示，以及它们配置界面里的消息）改成从屏幕角落滑入、可堆叠的小提示条，代替屏幕中间的黑框和动作栏文字。\n关闭后恢复 malilib 原来的样子"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.message_toast_position",
                "Message Toast Corner",
                "消息提示条位置"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.message_toast_position",
                "Which screen corner message toasts slide in from. They move out of the way of status effect icons, vanilla toasts, the selective rendering wand HUD and the key press display",
                "提示条从屏幕哪个角弹出。会自动避开状态效果图标、原版弹窗、选择性渲染魔杖 HUD 和按键显示"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.message_toast_animation_ms",
                "Message Toast Animation (ms)",
                "消息提示条动画时长（毫秒）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.message_toast_animation_ms",
                "How long a message toast takes to slide in and to fade out; 0 turns the animation off",
                "提示条滑入和淡出各用多长时间；0 表示不要动画"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.message_toast_actionbar",
                "Toasts For Action Bar Messages",
                "快捷栏上方的提示也用提示条"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.message_toast_actionbar",
                "Also show the messages malilib mods print above the hotbar (such as \"Toggled ... ON\" from hotkeys) as toasts. Turn off to keep them above the hotbar",
                "malilib 系模组显示在快捷栏上方的提示（例如热键切换时的“已开启/已关闭”）也改成提示条。关闭后这些提示仍显示在快捷栏上方"
        );
        languageProviderManager.addTranslation(
                "lucidity.message_toasts.position.top_right",
                "Top right",
                "右上角"
        );
        languageProviderManager.addTranslation(
                "lucidity.message_toasts.position.top_left",
                "Top left",
                "左上角"
        );
        languageProviderManager.addTranslation(
                "lucidity.message_toasts.position.bottom_left",
                "Bottom left",
                "左下角"
        );
        languageProviderManager.addTranslation(
                "lucidity.message_toasts.position.bottom_right",
                "Bottom right",
                "右下角"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.block_tooltip_attributes",
                "Block Tooltip Attributes",
                "方块提示属性"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.block_tooltip_attributes",
                "Block properties shown by Advanced Advanced Tooltips, in order. Available: mapColorProvider, collidable, soundGroup, luminance, resistance, hardness, toolRequired, randomTicks, slipperiness, velocityMultiplier, jumpVelocityMultiplier, lootTableKey, opaque, isAir, burnable, forceSolid, forceNotSolid, pistonBehavior, blockBreakParticles, instrument, replaceable, solidBlockPredicate, dynamicBounds, offsetter",
                "高级的高级工具提示按顺序显示的方块属性。可用：mapColorProvider, collidable, soundGroup, luminance, resistance, hardness, toolRequired, randomTicks, slipperiness, velocityMultiplier, jumpVelocityMultiplier, lootTableKey, opaque, isAir, burnable, forceSolid, forceNotSolid, pistonBehavior, blockBreakParticles, instrument, replaceable, solidBlockPredicate, dynamicBounds, offsetter"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.mapColorProvider",
                "Map Color",
                "地图颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.collidable",
                "Collidable",
                "可碰撞"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.soundGroup",
                "Sound Group",
                "声音组"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.luminance",
                "Luminance",
                "光亮度"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.resistance",
                "Resistance",
                "抗性"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.hardness",
                "Hardness",
                "硬度"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.toolRequired",
                "Tool Required",
                "需要工具"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.randomTicks",
                "Random Ticks",
                "随机刻"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.slipperiness",
                "Slipperiness",
                "滑溜度"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.velocityMultiplier",
                "Velocity Multiplier",
                "速度乘数"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.jumpVelocityMultiplier",
                "Jump Velocity Multiplier",
                "跳跃速度乘数"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.lootTableKey",
                "Loot Table",
                "掉落表"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.opaque",
                "Opaque",
                "不透明"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.isAir",
                "Is Air",
                "是否为空气"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.burnable",
                "Burnable",
                "可燃"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.forceSolid",
                "Force Solid",
                "强制实体"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.forceNotSolid",
                "Force Not Solid",
                "强制非实体"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.pistonBehavior",
                "Piston Behavior",
                "活塞行为"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.blockBreakParticles",
                "Has Block Break Particles",
                "破碎时产生粒子"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.instrument",
                "Instrument",
                "音符方块音色"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.replaceable",
                "Replaceable",
                "可替换"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.solidBlockPredicate",
                "Solid",
                "实体"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.dynamicBounds",
                "Dynamic Bounds",
                "动态边界"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.offsetter",
                "Random Offset",
                "随机偏移"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.normal",
                "normal",
                "普通"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.destroy",
                "destroy",
                "破坏"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.block",
                "block",
                "阻止"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.ignore",
                "ignore",
                "忽略"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.push_only",
                "push_only",
                "仅推"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.push_pull",
                "push_pull",
                "普通"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.popped",
                "popped",
                "破坏"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.immoveable",
                "immoveable",
                "阻止"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.ignore_entity",
                "ignore_entity",
                "忽略"
        );
        languageProviderManager.addTranslation(
                "lucidity.tooltip.block_attribute.push_reaction.push",
                "push",
                "仅推"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.undo_redo",
                "Undo / Redo",
                "撤销/重做"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.undo_redo",
                "Records your own /setblock, /fill, /clone, /summon, /kill, block placements and spawned entities (spawn eggs and the like) so you can undo and redo them.\nChanges made by commands are restored with commands (needs OP / cheats); survival placements, and anything without command permission, are undone by sending break or place packets for that spot and checking the result.\nThe history is written to local files, not kept in memory",
                "记录自己的 /setblock、/fill、/clone、/summon、/kill、放置方块和生成实体（刷怪蛋等），之后可以撤销和重做。\n指令造成的改动用指令还原（需要 OP / 作弊）；生存模式的放置和没有指令权限时，向那个位置发包破坏或放置，并核对结果。\n记录写在本地文件里，不占内存"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.undo_redo_undo",
                "Undo",
                "撤销"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.undo_redo_undo",
                "Undo the latest recorded action",
                "撤销最近一条记录"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.undo_redo_redo",
                "Redo",
                "重做"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.undo_redo_redo",
                "Redo the latest undone action",
                "重做最近撤销的一条记录"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.undo_redo_max_entries",
                "Undo History Size",
                "撤销记录上限"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.undo_redo_max_entries",
                "How many undoable actions to keep; the oldest is dropped past this",
                "最多保留多少条可撤销的记录，超出时丢弃最旧的"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.undo_redo_clear_on_leave",
                "Clear Undo History On Leave",
                "退出世界时清空撤销记录"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.undo_redo_clear_on_leave",
                "When off, the history is kept per world/server in .minecraft/lucidity/undo_history and is still undoable the next time you join",
                "关闭后，记录按世界/服务器保存在 .minecraft/lucidity/undo_history 里，下次进入同一个世界还能撤销"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.undone",
                "Undone: %s",
                "已撤销：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.redone",
                "Redone: %s",
                "已重做：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.undo_failed",
                "Could not undo: %s; kept in the history",
                "没能撤销：%s，记录已保留"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.redo_failed",
                "Could not redo: %s; kept in the history",
                "没能重做：%s，记录已保留"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.nothing_to_undo",
                "Nothing to undo",
                "没有可撤销的记录"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.nothing_to_redo",
                "Nothing to redo",
                "没有可重做的记录"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.busy",
                "The previous undo/redo is still running",
                "上一次撤销/重做还没完成"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.wrong_dimension",
                "\"%s\" was recorded in %s; go back there first",
                "「%s」记录在 %s，回到那个维度再操作"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.missing_file",
                "The history file for \"%s\" is missing or broken and was dropped",
                "「%s」的记录文件丢失或损坏，已移除"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.no_permission",
                "\"%s\" needs command permission (OP / cheats); kept in the history",
                "需要指令权限（OP / 作弊）才能处理「%s」，记录已保留"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.summary.command",
                "%s (%s blocks)",
                "%s（%s 个方块）"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.summary.placement",
                "Place %s at %s",
                "放置 %s @ %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.summary.spawn",
                "Spawn %s at %s",
                "生成 %s @ %s"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.summary.kill",
                "%s (%s entities)",
                "%s（%s 个实体）"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.too_large",
                "The area has %s blocks, more than the %s that can be recorded; this command is not recorded",
                "区域有 %s 个方块，超过记录上限 %s，这条指令不记录"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.other_dimension",
                "The /clone destination is in another dimension the client cannot see; this command is not recorded",
                "/clone 的目标在其他维度，客户端看不到，这条指令不记录"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.unloaded",
                "%s blocks are in chunks the client has not loaded; that part cannot be undone",
                "有 %s 个方块所在的区块客户端没有加载，这部分无法撤销"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.partial_nbt",
                "%s block entities could not be read from the server; they are restored from client data, which may be incomplete",
                "有 %s 个方块实体没能从服务器拿到 NBT，只能用客户端数据还原，内容可能不完整"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.mismatch",
                "%s of %s blocks do not match what was expected",
                "%s / %s 个方块和预期不一致"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.unverified",
                "%s blocks are in unloaded chunks and could not be checked",
                "%s 个方块所在区块未加载，无法核对"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.packet_unrestorable",
                "%s blocks can only be restored with commands, which you lack permission for; skipped",
                "%s 个方块只能用指令还原，没有指令权限，跳过"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.not_broken",
                "%s was not broken; the server refused, probably out of reach",
                "%s 没有被破坏，服务器拒绝了，可能超出交互距离"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.not_placed",
                "%s was not placed; the server refused, probably out of reach",
                "%s 没有放下，服务器拒绝了，可能超出交互距离"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.unbreakable",
                "%s cannot be broken",
                "%s 无法破坏"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.no_item",
                "You are not holding %s, so the placement cannot be redone",
                "手里没有 %s，无法重做这次放置"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.command_too_long",
                "The data for %s is too long to fit in a command; skipped",
                "%s 的数据太长，指令发不出去，跳过"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.command_errors",
                "%s commands failed, e.g.: %s",
                "%s 条指令报错，例如：%s"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.entity_not_loaded",
                "The entity is outside the client's loaded range; the result could not be checked",
                "实体不在客户端加载范围内，无法核对结果"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.entity_still_alive",
                "%s is still there",
                "%s 仍然存在"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.entity_missing",
                "%s did not appear",
                "%s 没有出现"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.entity_no_nbt",
                "%s killed entities had no NBT captured and cannot be undone",
                "%s 个被杀死的实体没能拿到 NBT，无法撤销"
        );
        languageProviderManager.addTranslation(
                "lucidity.undo_redo.entity_unseen",
                "The server killed %s entities, %s of which were outside the client's range and cannot be undone",
                "服务器杀死了 %s 个实体，其中 %s 个不在客户端范围内，无法撤销"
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
                "Raid #%s | %s",
                "劫掠 #%s | %s"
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
                "Raiders %s | health %s / %s",
                "袭击者 %s | 生命值 %s / %s"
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
                "Jab | %s damage | reach %s",
                "戳刺 | 伤害 %s | 范围 %s 格"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.jab_charging",
                "Jab recharging %s%%",
                "戳刺蓄力 %s%%"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.winding_up",
                "Charge winding up | %ss",
                "冲锋蓄势 | 还需 %s 秒"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.charge",
                "Charge %ss | speed %s b/s | reach %s",
                "冲锋 %s 秒 | 速度 %s 格/秒 | 范围 %s 格"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.condition",
                "%s: speed ≥ %s | %ss left",
                "%s：速度 ≥ %s | 剩 %s 秒"
        );
        languageProviderManager.addTranslation(
                "lucidity.spear_attack.condition_relative",
                "%s: relative speed ≥ %s | %ss left",
                "%s：相对速度 ≥ %s | 剩 %s 秒"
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
        languageProviderManager.addTranslation(
                "lucidity.config.features.name.litematica_map_boxes",
                "Litematica Boxes On Xaero's Maps",
                "Xaero 地图显示投影框"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.features.comment.litematica_map_boxes",
                "Draws Litematica placement boxes and the current area selection on Xaero's Minimap and World Map. Needs Litematica plus Xaero's Minimap and/or World Map",
                "在 Xaero 小地图和世界地图上画出 Litematica 投影的边界框和当前选区。需要安装 Litematica 以及 Xaero 小地图或世界地图"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_enclosing_boxes",
                "Map: Placement Enclosing Boxes",
                "地图：投影整体包围盒"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_enclosing_boxes",
                "Draw the box enclosing every sub-region of each enabled placement (skipped when it is the same as the only sub-region box)",
                "画出每个启用的投影包住所有子区域的整体框（只有一个子区域且已显示子区域框时不重复画）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_sub_region_boxes",
                "Map: Sub-Region Boxes",
                "地图：投影子区域框"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_sub_region_boxes",
                "Draw a box for each enabled sub-region of each enabled placement",
                "为每个启用投影的每个启用子区域各画一个框"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_selection_boxes",
                "Map: Area Selection Boxes",
                "地图：当前选区框"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_selection_boxes",
                "Draw the boxes of Litematica's current area selection",
                "画出 Litematica 当前选区的各个框"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_world_map",
                "Map: Also On World Map",
                "地图：世界地图也显示"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_world_map",
                "Also draw the boxes on Xaero's World Map screen, not only on the minimap",
                "除小地图外，也在 Xaero 世界地图界面上画出这些框"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_use_placement_color",
                "Map: Use Placement Colors",
                "地图：使用投影自身颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_use_placement_color",
                "Use each placement's own Litematica box color. When off, every placement uses the Litematica Map Placement Color",
                "使用每个投影在 Litematica 里的框颜色。关闭时所有投影都用「地图投影框颜色」"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_fill",
                "Map: Fill Boxes",
                "地图：填充框内部"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_fill",
                "Fill the inside of the boxes with a translucent version of their color",
                "用半透明的同色填充框的内部"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_fill_alpha",
                "Map: Fill Opacity",
                "地图：填充不透明度"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_fill_alpha",
                "Opacity of the fill relative to the outline color (0.0 = no fill, 1.0 = as opaque as the outline)",
                "填充相对边框颜色的不透明度（0.0 为不填充，1.0 与边框一样不透明）"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.name.litematica_map_line_width",
                "Map: Outline Width",
                "地图：边框宽度"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.generic.comment.litematica_map_line_width",
                "Outline width in map pixels on the minimap and in GUI pixels on the World Map",
                "边框宽度：小地图上按地图像素计，世界地图上按界面像素计"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.litematica_map_placement_color",
                "Litematica Map Placement Color",
                "地图投影框颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.litematica_map_placement_color",
                "Box color for placements on Xaero's maps when Use Placement Colors is off",
                "关闭「使用投影自身颜色」时，Xaero 地图上投影框的颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.name.litematica_map_selection_color",
                "Litematica Map Selection Color",
                "地图选区框颜色"
        );
        languageProviderManager.addTranslation(
                "lucidity.config.colors.comment.litematica_map_selection_color",
                "Box color for Litematica's area selection on Xaero's maps",
                "Xaero 地图上 Litematica 当前选区框的颜色"
        );

        //======SUBMIT========
        languageProviderManager.submit(pack);
    }
}
