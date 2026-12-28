package ml.mypals.lucidity.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.config.options.ConfigFloat;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.InfoUtils;
import ml.mypals.lucidity.features.messageToasts.MessageToastPosition;
import ml.mypals.lucidity.features.messageToasts.MessageToasts;
import ml.mypals.lucidity.selectiverendering.render.information.WandHudRenderer;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.gui.AllModsGuiConfigs;
import ml.mypals.lucidity.gui.LucidityGuiConfigs;
import ml.mypals.lucidity.gui.LucidityGuiTab;
import ml.mypals.lucidity.gui.v2.ConfigSidebar;
import ml.mypals.lucidity.gui.v2.FeatureCategory;
import ml.mypals.lucidity.gui.v2.FeatureListEntry;
import ml.mypals.lucidity.gui.v2.FeatureListState;
import ml.mypals.lucidity.gui.v2.MalilibMods;
import ml.mypals.lucidity.features.commandHelper.CommandHelperManager;
import ml.mypals.lucidity.features.specialStructureDisplays.FeatureSimulator;
import ml.mypals.lucidity.features.specialStructureDisplays.TreeGrowthSpaceCalculator;
import ml.mypals.lucidity.features.specialStructureDisplays.TreeGrowthSpaceManager;
import ml.mypals.lucidity.features.visualizers.raid.RaidSnapshot;
import ml.mypals.lucidity.features.visualizers.raid.RaidVisualizerManager;
import ml.mypals.lucidity.features.renderKeyPresses.KeyPressesManager;
import ml.mypals.lucidity.features.arrowCamera.ArrowCameraManager;
import ml.mypals.lucidity.features.blockGlow.BlockGlow;
import ml.mypals.lucidity.features.blockGlow.GlowMeshes;
import ml.mypals.lucidity.features.blockGlow.GlowMode;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.selectiverendering.SelectiveRenderingManager;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.lucidity.selectiverendering.config.entrypoint.ModConfigs;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.line.StripLineShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.mixin.client.gametest.ClientLevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RenderingGameTest implements FabricClientGameTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("lucidity-gametest");
	private static final int Y = 200;
	private static final String SCENE_FILTER = System.getProperty("lucidity.gametest.scenes");
	private static final Set<String> REQUESTED_SCENES = SCENE_FILTER == null ? null : new HashSet<>(List.of(SCENE_FILTER.split(",")));

	@Override
	public void runTest(ClientGameTestContext ctx) {
		ctx.runOnClient(mc -> {
			mc.options.renderDistance().set(8);
			mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
		});

		try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
			TestServerContext server = sp.getServer();
			server.runCommand("gamemode spectator @p");
			server.runCommand("weather clear");
			waitRendered(ctx, "initial", 1200);

			scene(ctx, "projection", () -> projection(ctx, sp));
			scene(ctx, "transparency", () -> transparency(ctx, sp));
			scene(ctx, "light", () -> light(ctx, sp));
			scene(ctx, "world_eater", () -> worldEater(ctx, sp));
			scene(ctx, "world_eater_dark", () -> worldEaterDark(ctx, sp));
			scene(ctx, "world_eater_tall", () -> worldEaterTall(ctx, sp));
			scene(ctx, "world_eater_targets", () -> worldEaterTargets(ctx, sp));
			scene(ctx, "fluid_transparency", () -> fluidTransparency(ctx, sp));
			scene(ctx, "invisible_entity", () -> invisibleEntity(ctx, sp));
			scene(ctx, "creaking_heart", () -> creakingHeart(ctx, sp));
			scene(ctx, "server_thread_shapes", () -> serverThreadShapes(ctx, sp));
			scene(ctx, "iris_shaders", () -> irisShaders(ctx, sp));
			scene(ctx, "open_gui_hotkey", () -> openGuiHotkey(ctx));
			scene(ctx, "shader_bypass", () -> shaderBypass(ctx, sp));
			scene(ctx, "portal_preview", () -> portalPreview(ctx, sp));
			scene(ctx, "command_helper", () -> commandHelper(ctx, sp));
			scene(ctx, "mob_follow_range", () -> mobFollowRange(ctx, sp));
			scene(ctx, "tree_growth_space", () -> treeGrowthSpace(ctx, sp));
			scene(ctx, "key_presses", () -> keyPresses(ctx, sp));
			scene(ctx, "advanced_tooltip", () -> advancedTooltip(ctx));
			scene(ctx, "better_barrier", () -> withoutVignette(ctx, () -> technicalBlock(ctx, sp, 8000, "barrier", FeatureToggle.BETTER_BARRIER)));
			scene(ctx, "better_structure_void", () -> withoutVignette(ctx, () -> betterStructureVoid(ctx, sp)));
			scene(ctx, "better_light", () -> withoutVignette(ctx, () -> technicalBlock(ctx, sp, 8400, "light", FeatureToggle.BETTER_LIGHT)));
			scene(ctx, "better_force", () -> withoutVignette(ctx, () -> betterForce(ctx, sp)));
			scene(ctx, "barrier_marker_particles", () -> barrierMarkerParticles(ctx, sp));
			scene(ctx, "arrow_camera", () -> arrowCamera(ctx, sp));
			scene(ctx, "trajectory", () -> trajectory(ctx, sp));
			scene(ctx, "enhanced_world_border", () -> enhancedWorldBorder(ctx, sp));
			scene(ctx, "placement_preview", () -> placementPreview(ctx, sp));
			scene(ctx, "fluid_flow_preview", () -> fluidFlowPreview(ctx, sp));
			scene(ctx, "config_screen", () -> configScreen(ctx));
			scene(ctx, "config_all", () -> configAll(ctx));
			scene(ctx, "undo_redo", () -> undoRedo(ctx, sp));
			scene(ctx, "raid_visualize", () -> raidVisualize(ctx, sp));
			scene(ctx, "spear_attack", () -> spearAttack(ctx, sp));
			scene(ctx, "message_toasts", () -> messageToasts(ctx, sp));
			scene(ctx, "block_glow", () -> blockGlow(ctx, sp));
			scene(ctx, "block_state_items", () -> blockStateItems(ctx, sp));
			scene(ctx, "litematica_map", () -> litematicaMap(ctx, sp));
		}

		if (REQUESTED_SCENES != null && !REQUESTED_SCENES.isEmpty()) {
			throw new IllegalArgumentException("Unknown gametest scenes: " + REQUESTED_SCENES);
		}
	}

	private static void scene(ClientGameTestContext ctx, String name, Runnable body) {
		if (REQUESTED_SCENES != null && !REQUESTED_SCENES.remove(name)) {
			return;
		}

		LOGGER.info("[scene] {} start", name);
		try {
			body.run();
		} catch (Throwable t) {
			LOGGER.error("[scene] {} failed", name, t);
		} finally {
			ctx.runOnClient(mc -> {
				SelectiveRenderingManager.setMode(SelectiveRenderingManager.Mode.OFF);
				SelectiveRenderingManager.STORE.editor.removeRegions(List.copyOf(SelectiveRenderingManager.regions()));
				SelectiveRenderingManager.STORE.editor.clearCorners();
			});
		}
		LOGGER.info("[scene] {} end", name);
	}

	private static void projection(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 0;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x, Y, 0, x + 2, Y, 2, "stone"));
		server.runCommand(fill(x, Y + 1, 0, x + 2, Y + 1, 2, "oak_planks"));
		server.runCommand(setblock(x + 1, Y + 1, 1, "water"));
		server.runCommand(setblock(x, Y + 2, 0, "glass"));
		server.runCommand(setblock(x + 2, Y + 2, 2, "chest"));
		look(ctx, server, x + 4, Y + 5, -7, 0, 25);
		settle(ctx);
		shot(ctx, "projection_baseline_off");

		ctx.runOnClient(mc -> {
			addRegion(new BlockPos(x, Y, 0), new BlockPos(x + 2, Y + 2, 2));
			SelectiveRenderingManager.setTransparency(100);
			SelectiveRenderingManager.setMode(SelectiveRenderingManager.Mode.REGION_INSIDE);
			SelectiveRenderingManager.STORE.editor.moveProjection(SelectiveRenderingManager.regions().getFirst(), 5, 0, 0);
		});
		settle(ctx);
		logProjected(ctx);
		shot(ctx, "projection_hidden_source_offset_x5");
	}

	private static void transparency(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 1000;
		goTo(ctx, sp, x + 24, 24);
		server.runCommand(fill(x, Y, 0, x + 47, Y, 47, "stone"));
		checkBuilt(sp, ctx, new BlockPos(x, Y, 0));
		look(ctx, server, x + 24, Y + 40, -12, 0, 55);
		settle(ctx);
		shot(ctx, "transparency_baseline_off");
		ctx.runOnClient(mc -> {
			addRegion(new BlockPos(x, Y, 0), new BlockPos(x + 47, Y, 47));
			SelectiveRenderingManager.setTransparency(20);
			SelectiveRenderingManager.setMode(SelectiveRenderingManager.Mode.REGION_INSIDE);
		});
		settle(ctx);
		logState(ctx, "at 20");
		shot(ctx, "transparency_20");

		ctx.runOnClient(mc -> ModConfigs.TRANSPARENCY.setIntegerValue(80));
		ctx.waitTicks(2);
		logState(ctx, "slider to 80, +2 ticks");
		shot(ctx, "transparency_80_after_2_ticks");
		settle(ctx);
		shot(ctx, "transparency_80_settled");
	}

	private static void light(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 2000;
		goTo(ctx, sp, x + 7, 3);
		server.runCommand(fill(x, Y, 0, x + 6, Y + 5, 6, "stone"));
		server.runCommand(fill(x + 1, Y + 1, 1, x + 5, Y + 4, 5, "air"));
		server.runCommand(fill(x + 8, Y, 0, x + 14, Y + 5, 6, "stone"));
		server.runCommand(fill(x + 9, Y + 1, 1, x + 13, Y + 4, 5, "air"));
		server.runCommand(fill(x + 11, Y + 1, 1, x + 11, Y + 4, 5, "stone"));
		server.runCommand(setblock(x + 9, Y + 1, 3, "glowstone"));
		checkBuilt(sp, ctx, new BlockPos(x, Y + 5, 0));
		look(ctx, server, x + 7, Y + 9, -8, 0, 35);
		settle(ctx);
		ctx.waitTicks(20);

		BlockPos skyProbe = new BlockPos(x + 3, Y + 2, 3);
		BlockPos blockProbe = new BlockPos(x + 13, Y + 2, 3);
		logLight(ctx, "before", skyProbe, blockProbe);

		ctx.runOnClient(mc -> {
			SelectiveRenderingManager.setFullBright(false);
			addRegion(new BlockPos(x, Y + 5, 0), new BlockPos(x + 6, Y + 5, 6));
			addRegion(new BlockPos(x + 11, Y + 1, 1), new BlockPos(x + 11, Y + 4, 5));
			SelectiveRenderingManager.setTransparency(100);
			SelectiveRenderingManager.setMode(SelectiveRenderingManager.Mode.REGION_INSIDE);
		});
		settle(ctx);
		ctx.waitTicks(60);
		logLight(ctx, "after", skyProbe, blockProbe);
		shot(ctx, "light_hidden_roof_and_divider");
	}

	private static void worldEater(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 3000;
		goTo(ctx, sp, x + 3, 0);
		server.runCommand(fill(x, Y, 0, x + 6, Y, 0, "stone"));
		server.runCommand(setblock(x, Y + 1, 0, "diamond_ore"));
		server.runCommand(setblock(x + 2, Y + 1, 0, "chest"));
		server.runCommand(fill(x + 4, Y + 1, 0, x + 6, Y + 1, 0, "glass"));
		server.runCommand(setblock(x + 5, Y + 1, 0, "water"));
		checkBuilt(sp, ctx, new BlockPos(x, Y + 1, 0));
		look(ctx, server, x + 3, Y + 5, -11, 0, 5);
		settle(ctx);
		shot(ctx, "world_eater_off");

		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.setStrings(List.of("minecraft:diamond_ore", "minecraft:chest", "minecraft:water"));
			WorldEaterHelperManager.refresh();
			setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, true);
		});
		settle(ctx);
		shot(ctx, "world_eater_on");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, false));
	}

	private static void worldEaterTargets(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 3100;
		goTo(ctx, sp, x + 3, 0);
		server.runCommand(fill(x, Y, 0, x + 6, Y, 0, "stone"));
		server.runCommand(setblock(x, Y + 1, 0, "diamond_ore"));
		server.runCommand(setblock(x + 2, Y + 1, 0, "oak_log"));
		server.runCommand(setblock(x + 3, Y + 1, 0, "birch_log[axis=x]"));
		server.runCommand(setblock(x + 4, Y + 1, 0, "chest"));
		server.runCommand(setblock(x + 6, Y + 1, 0, "oak_planks"));
		checkBuilt(sp, ctx, new BlockPos(x, Y + 1, 0));
		look(ctx, server, x + 3, Y + 5, -11, 0, 5);

		List<String> original = ctx.computeOnClient(mc -> List.copyOf(LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.getStrings()));
		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.setStrings(List.of());
			setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, true);
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(3);
		clickGui(ctx, screen -> screen.sidebar().centerOf(LucidityGuiTab.WORLD_EATER_HELPER));

		clickGui(ctx, screen -> screen.worldEaterPanel().searchCenter());
		ctx.getInput().typeChars("diamond_ore");
		ctx.waitTicks(2);
		clickGui(ctx, screen -> screen.worldEaterPanel().resultCenter("minecraft:diamond_ore"));
		logTargets(ctx, "added block");

		clickGui(ctx, screen -> screen.worldEaterPanel().searchCenter());
		eraseField(ctx, "diamond_ore".length());
		ctx.getInput().typeChars("#logs");
		ctx.waitTicks(2);
		clickGui(ctx, screen -> screen.worldEaterPanel().resultCenter("#minecraft:logs"));
		logTargets(ctx, "added tag");
		ctx.waitTicks(85);
		hoverGui(ctx, screen -> screen.worldEaterPanel().resultCenter("#minecraft:logs"));
		ctx.waitTicks(2);
		shot(ctx, "world_eater_targets_tag_tooltip");

		clickGui(ctx, screen -> screen.worldEaterPanel().searchCenter());
		eraseField(ctx, "#logs".length());
		ctx.getInput().typeChars("chest");
		ctx.getInput().pressKey(InputConstants.KEY_RETURN);
		ctx.waitTicks(2);
		logTargets(ctx, "added typed rule");

		clickGui(ctx, screen -> screen.worldEaterList().fieldCenter(2));
		ctx.getInput().pressKey(InputConstants.KEY_END);
		ctx.getInput().typeChars("[type=single]");
		ctx.getInput().pressKey(InputConstants.KEY_RETURN);
		ctx.waitTicks(2);
		logTargets(ctx, "edited");

		clickGui(ctx, screen -> screen.worldEaterList().removeCenter(0));
		logTargets(ctx, "removed first");
		hoverGui(ctx, screen -> new int[]{0, 0});
		ctx.waitTicks(85);
		shot(ctx, "world_eater_targets_screen");

		ctx.runOnClient(mc -> {
			List<String> targets = LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.getStrings();
			LOGGER.info("[world_eater_targets] final {} expected={}", targets, targets.equals(List.of("#minecraft:logs", "chest[type=single]")));
			var axis = net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
			var chestType = net.minecraft.world.level.block.state.properties.BlockStateProperties.CHEST_TYPE;
			List<Map.Entry<String, BlockState>> samples = List.of(
				Map.entry("diamond_ore", Blocks.DIAMOND_ORE.defaultBlockState()),
				Map.entry("oak_log", Blocks.OAK_LOG.defaultBlockState()),
				Map.entry("birch_log[axis=x]", Blocks.BIRCH_LOG.defaultBlockState().setValue(axis, Direction.Axis.X)),
				Map.entry("stripped_spruce_log", Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()),
				Map.entry("chest[type=single]", Blocks.CHEST.defaultBlockState()),
				Map.entry("chest[type=left]", Blocks.CHEST.defaultBlockState().setValue(chestType, net.minecraft.world.level.block.state.properties.ChestType.LEFT)),
				Map.entry("oak_planks", Blocks.OAK_PLANKS.defaultBlockState()),
				Map.entry("stone", Blocks.STONE.defaultBlockState()));
			for (Map.Entry<String, BlockState> sample : samples) {
				LOGGER.info("[world_eater_targets] matches {} = {}", sample.getKey(), WorldEaterHelperManager.isSelectedBlockType(sample.getValue()));
			}
			Platform.setScreen(mc, null);
		});
		settle(ctx);
		shot(ctx, "world_eater_targets_world");

		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.setStrings(original);
			setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, false);
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
		});
	}

	private static void logTargets(ClientGameTestContext ctx, String label) {
		LOGGER.info("[world_eater_targets] {}: {}", label,
			ctx.computeOnClient(mc -> List.copyOf(LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.getStrings())));
	}

	private static void eraseField(ClientGameTestContext ctx, int length) {
		ctx.getInput().pressKey(InputConstants.KEY_END);
		for (int i = 0; i < length; i++) {
			ctx.getInput().pressKey(InputConstants.KEY_BACKSPACE);
		}
	}

	private static void fluidTransparency(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 4000;
		goTo(ctx, sp, x + 2, 2);
		server.runCommand(fill(x, Y, 0, x + 4, Y, 4, "red_wool"));
		server.runCommand(fill(x, Y + 1, 0, x + 4, Y + 2, 4, "glass"));
		server.runCommand(fill(x + 1, Y + 1, 1, x + 3, Y + 2, 3, "water"));
		look(ctx, server, x + 2, Y + 7, -3, 0, 50);
		settle(ctx);
		shot(ctx, "fluid_transparency_off");

		ctx.runOnClient(mc -> {
			setFloat(LucidityConfigs.Generic.FLUID_TRANSPARENCY, "0.15");
			setToggle(FeatureToggle.FLUID_TRANSPARENCY_OVERRIDE, true);
		});
		settle(ctx);
		shot(ctx, "fluid_transparency_on");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.FLUID_TRANSPARENCY_OVERRIDE, false));
	}

	private static void invisibleEntity(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 5000;
		goTo(ctx, sp, x + 2, 2);
		server.runCommand(fill(x, Y, 0, x + 4, Y, 4, "stone"));
		server.runCommand("summon minecraft:husk " + (x + 2.5) + " " + (Y + 1) + " 2.5 {NoAI:1b,PersistenceRequired:1b}");
		server.runCommand("effect give @e[type=minecraft:husk] minecraft:invisibility infinite 0 true");
		look(ctx, server, x + 2, Y + 2, -2, 0, 10);
		settle(ctx);
		shot(ctx, "invisible_entity_off");

		ctx.runOnClient(mc -> {
			setFloat(LucidityConfigs.Generic.INVISIBLE_ENTITY_ALPHA, "0.5");
			setToggle(FeatureToggle.INVISIBLE_ENTITY_OVERRIDE, true);
		});
		ctx.waitTicks(5);
		shot(ctx, "invisible_entity_on");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.INVISIBLE_ENTITY_OVERRIDE, false));
	}

	private static void worldEaterDark(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 7000;
		goTo(ctx, sp, x + 3, 0);
		server.runCommand("fill " + (x - 3) + " " + (Y - 1) + " -5 " + (x + 9) + " " + (Y + 11) + " 5 minecraft:stone hollow");
		server.runCommand(setblock(x, Y, 0, "diamond_ore"));
		server.runCommand(setblock(x + 3, Y, 0, "chest"));
		server.runCommand(setblock(x + 5, Y, 0, "glass"));
		server.runCommand(setblock(x + 7, Y, 0, "glass"));
		server.runCommand(setblock(x + 6, Y, -1, "glass"));
		server.runCommand(setblock(x + 6, Y, 1, "glass"));
		server.runCommand(setblock(x + 6, Y, 0, "water"));
		String interior = (x - 2) + " " + Y + " -4 " + (x + 8) + " " + (Y + 10) + " 4";
		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.setStrings(List.of("minecraft:diamond_ore", "minecraft:chest", "minecraft:water"));
			WorldEaterHelperManager.refresh();
			setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, true);
		});
		ctx.waitTicks(40);

		for (String state : List.of("lit", "dark")) {
			server.runCommand(state.equals("lit")
				? "fill " + interior + " minecraft:light[level=15] replace minecraft:air"
				: "fill " + interior + " minecraft:air replace minecraft:light");
			String[] names = {"ore", "chest", "water"};
			for (int i = 0; i < 3; i++) {
				server.runCommand("tp @p " + (x + i * 3 + 0.5) + " " + (Y + 5.88) + " -3.5 0 0");
				settle(ctx);
				shot(ctx, "world_eater_" + state + "_" + names[i]);
			}
			server.runCommand("tp @p " + (x + 1.5) + " " + (Y + 5.88) + " -3.5 180 0");
			settle(ctx);
			shot(ctx, "world_eater_" + state + "_wall");
		}
		ctx.runOnClient(mc -> setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, false));
	}

	private static void worldEaterTall(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 9000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 1, Y - 1, -1, x + 7, Y - 1, 1, "stone"));
		server.runCommand(setblock(x, Y, 0, "diamond_ore"));
		server.runCommand(fill(x + 5, Y, -1, x + 7, Y, 1, "glass"));
		server.runCommand(setblock(x + 6, Y, 0, "water"));
		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_TARGETS.setStrings(List.of("minecraft:diamond_ore", "minecraft:water"));
			setFloat(LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_HEIGHT, "40");
			WorldEaterHelperManager.refresh();
			setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, true);
		});
		ctx.waitTicks(40);

		double eye = Y + 40 + 0.5 - 1.62;
		server.runCommand("tp @p " + (x + 3.5) + " " + eye + " -6.5 0 0");
		settle(ctx);
		shot(ctx, "world_eater_tall_on");

		server.runCommand(setblock(x, Y, 0, "air"));
		settle(ctx);
		shot(ctx, "world_eater_tall_mined");

		server.runCommand(setblock(x, Y, 0, "diamond_ore"));
		settle(ctx);
		shot(ctx, "world_eater_tall_replaced");

		ctx.runOnClient(mc -> {
			setFloat(LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_HEIGHT, "7");
			setToggle(FeatureToggle.WORLD_EATER_MINE_HELPER, false);
		});
	}

	private static void openGuiHotkey(ClientGameTestContext ctx) {
		int x = InputConstants.KEY_X;
		int v = InputConstants.KEY_V;
		int w = InputConstants.KEY_W;
		int shift = InputConstants.KEY_LSHIFT;
		String binding = ctx.computeOnClient(mc -> LucidityConfigs.Generic.OPEN_CONFIG_GUI.getKeybind().getStringValue());
		LOGGER.info("[hotkey] binding '{}'", binding);
		tryHotkey(ctx, "X down, V down, V up, X up", new int[][]{{x, 1}, {v, 1}, {v, 0}, {x, 0}});
		tryHotkey(ctx, "X down, V down, X up, V up", new int[][]{{x, 1}, {v, 1}, {x, 0}, {v, 0}});
		tryHotkey(ctx, "V down, X down, X up, V up", new int[][]{{v, 1}, {x, 1}, {x, 0}, {v, 0}});
		tryHotkey(ctx, "W held, X down, V down, V up, X up, W up", new int[][]{{w, 1}, {x, 1}, {v, 1}, {v, 0}, {x, 0}, {w, 0}});
		tryHotkey(ctx, "Shift held, X down, V down, V up, X up, Shift up", new int[][]{{shift, 1}, {x, 1}, {v, 1}, {v, 0}, {x, 0}, {shift, 0}});

		ctx.runOnClient(mc -> ml.mypals.lucidity.selectiverendering.config.entrypoint.ModConfigs.OPEN_CONFIG_GUI.getKeybind().setValueFromString("X,V"));
		ctx.runOnClient(mc -> fi.dy.masa.malilib.event.InputEventHandler.getKeybindManager().updateUsedKeys());
		tryHotkey(ctx, "Selective Rendering hotkey also X,V: X down, V down, V up, X up", new int[][]{{x, 1}, {v, 1}, {v, 0}, {x, 0}});
		ctx.runOnClient(mc -> ml.mypals.lucidity.selectiverendering.config.entrypoint.ModConfigs.OPEN_CONFIG_GUI.getKeybind().setValueFromString(""));
		ctx.runOnClient(mc -> fi.dy.masa.malilib.event.InputEventHandler.getKeybindManager().updateUsedKeys());

	}

	private static void tryHotkey(ClientGameTestContext ctx, String label, int[][] events) {
		boolean opened = ctx.computeOnClient(mc -> {
			fi.dy.masa.malilib.hotkeys.KeybindMulti.reCheckPressedKeys();
			var handler = (fi.dy.masa.malilib.event.InputEventHandler) fi.dy.masa.malilib.event.InputEventHandler.getInputManager();
			for (int[] event : events) {
				var key = new net.minecraft.client.input.KeyEvent(event[0], 0, 0);
				fi.dy.masa.malilib.hotkeys.KeybindMulti.onKeyInputPre(key, event[1]);
				handler.onKeyInput(key, event[1], mc);
			}
			boolean result = ml.mypals.lucidity.selectiverendering.compat.Platform.screen(mc) instanceof ml.mypals.lucidity.gui.LucidityGuiConfigs;
			ml.mypals.lucidity.selectiverendering.compat.Platform.setScreen(mc, null);
			return result;
		});
		LOGGER.info("[hotkey] {} -> {}", label, opened ? "opened" : "NOT opened");
		ctx.waitTicks(2);
	}

	private static void irisShaders(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		String pack = System.getProperty("lucidity.gametest.shaderPack");
		if (pack == null) {
			LOGGER.info("[iris] skipped, no -PgametestShaderPack");
			return;
		}
		TestServerContext server = sp.getServer();
		int x = 32000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 6, Y, -6, x + 6, Y, 6, "grass_block"));
		server.runCommand(setblock(x + 2, Y + 1, 2, "chest"));
		server.runCommand("summon minecraft:husk " + (x - 1.5) + " " + (Y + 1) + " 2.5 {NoAI:1b,PersistenceRequired:1b}");
		server.runCommand(setblock(x + 4, Y + 1, 0, "oak_sapling"));
		ctx.runOnClient(mc -> setToggle(FeatureToggle.TREE_GROWTH_SPACE_VISUALIZE, true));
		look(ctx, server, x, Y + 2, -5, 0, 15);
		settle(ctx);
		shot(ctx, "iris_shaders_off");
		ctx.runOnClient(mc -> setIrisShaders(java.nio.file.Path.of(pack), true));
		ctx.waitTicks(40);
		settle(ctx);
		shot(ctx, "iris_shaders_on");
		ctx.runOnClient(mc -> ml.mypals.lucidity.features.shaderBypass.BypassTarget.RYANS_RENDERING_KIT.config().setBooleanValue(false));
		ctx.waitTicks(5);
		shot(ctx, "iris_shaders_on_rrk_not_bypassed");
		ctx.runOnClient(mc -> ml.mypals.lucidity.features.shaderBypass.BypassTarget.RYANS_RENDERING_KIT.config().setBooleanValue(true));
		ctx.runOnClient(mc -> {
			setIrisShaders(null, false);
			setToggle(FeatureToggle.TREE_GROWTH_SPACE_VISUALIZE, false);
		});
		ctx.waitTicks(20);
	}

	private static void blockGlow(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 105000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 10, Y - 1, -6, x + 12, Y - 1, 10, "stone"));
		server.runCommand(fill(x, Y, 4, x + 2, Y + 2, 6, "oak_planks"));
		server.runCommand(setblock(x + 1, Y + 3, 5, "chest"));
		server.runCommand(setblock(x - 3, Y, 5, "gold_block"));
		server.runCommand(setblock(x + 5, Y, 5, "water"));
		look(ctx, server, x, Y + 3, -4, 0, 20);
		settle(ctx);
		int off = countGlow(shot(ctx, "block_glow_off"));

		ctx.runOnClient(mc -> {
			BlockGlow.setSpectatorSelect(false);
			BlockGlow.STORE.selectedRegionId = null;
			BlockGlow.STORE.editor.setCorner(0, new BlockPos(x - 4, Y, 3));
			BlockGlow.STORE.editor.setCorner(1, new BlockPos(x + 6, Y + 3, 7));
			BlockGlow.STORE.editor.addAreaFromSelection();
			BlockGlow.STORE.editor.clearCorners();
			BlockGlow.setRegionColor(BlockGlow.STORE.published().getFirst(), GLOW_COLOR);
			BlockGlow.setMode(GlowMode.INSIDE);
		});
		waitGlow(ctx);
		java.nio.file.Path insideShot = shot(ctx, "block_glow_inside");
		int inside = countGlow(insideShot);

		ctx.runOnClient(mc -> {
			BlockGlow.setRuleSources(List.of("minecraft:chest", "minecraft:gold_block"));
			BlockGlow.setMode(GlowMode.INSIDE_LISTED);
		});
		waitGlow(ctx);
		int listed = countGlow(shot(ctx, "block_glow_listed"));

		ctx.runOnClient(mc -> BlockGlow.setMode(GlowMode.INSIDE));
		waitGlow(ctx);
		server.runCommand(fill(x, Y, 4, x + 2, Y + 2, 6, "air"));
		ctx.waitTicks(10);
		waitGlow(ctx);
		int removed = changedPixels(insideShot, shot(ctx, "block_glow_blocks_removed"));
		server.runCommand(fill(x, Y, 4, x + 2, Y + 2, 6, "oak_planks"));
		ctx.waitTicks(10);
		waitGlow(ctx);

		String pack = System.getProperty("lucidity.gametest.shaderPack");
		int iris = -1;
		if (pack != null) {
			ctx.runOnClient(mc -> setIrisShaders(java.nio.file.Path.of(pack), true));
			ctx.waitTicks(40);
			settle(ctx);
			iris = countGlow(shot(ctx, "block_glow_iris"));
			ctx.runOnClient(mc -> setIrisShaders(null, false));
			ctx.waitTicks(20);
		}

		ctx.runOnClient(mc -> {
			BlockGlow.setMode(GlowMode.OFF);
			BlockGlow.setRuleSources(List.of());
			BlockGlow.STORE.editor.removeRegions(List.copyOf(BlockGlow.STORE.published()));
			BlockGlow.setSpectatorSelect(true);
		});

		LOGGER.info("[glow] green pixels: off={} inside={} listed={} iris={}; changed after removing blocks={}", off, inside, listed, iris, removed);
		check(inside > off + 500, "blocks inside the glow region get a glowing outline");
		check(listed > off + 100 && listed < inside, "listed mode only outlines the listed blocks");
		check(removed > 500, "removing blocks rebuilds the glow mesh");
		if (pack != null) {
			check(iris > off + 500, "the glow outline still shows with a shader pack");
		}
	}

	private static final int GLOW_COLOR = 0x00FF00;

	private static void waitGlow(ClientGameTestContext ctx) {
		ctx.waitTicks(3);
		ctx.waitFor(mc -> !GlowMeshes.isBuilding(), 400);
		settle(ctx);
	}

	private static int countGlow(java.nio.file.Path path) {
		int count = 0;
		try {
			java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(path.toFile());
			for (int py = 0; py < image.getHeight(); py++) {
				for (int px = 0; px < image.getWidth(); px++) {
					int rgb = image.getRGB(px, py);
					if (((rgb >> 8) & 0xFF) > 200 && ((rgb >> 16) & 0xFF) < 90 && (rgb & 0xFF) < 90) {
						count++;
					}
				}
			}
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
		return count;
	}

	private static void setIrisShaders(java.nio.file.Path pack, boolean enabled) {
		try {
			Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
			Object config = iris.getMethod("getIrisConfig").invoke(null);
			if (pack != null) {
				java.nio.file.Path dir = (java.nio.file.Path) iris.getMethod("getShaderpacksDirectory").invoke(null);
				java.nio.file.Files.createDirectories(dir);
				java.nio.file.Files.copy(pack, dir.resolve(pack.getFileName().toString()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
				config.getClass().getMethod("setShaderPackName", String.class).invoke(config, pack.getFileName().toString());
			}
			config.getClass().getMethod("setShadersEnabled", boolean.class).invoke(config, enabled);
			config.getClass().getMethod("save").invoke(config);
			iris.getMethod("reload").invoke(null);
			LOGGER.info("[iris] shaders {} pack={}", enabled, pack);
		} catch (ReflectiveOperationException | java.io.IOException e) {
			throw new RuntimeException(e);
		}
	}

	private static final Identifier BYPASS_SHAPES = Identifier.fromNamespaceAndPath("lucidity", "gametest_shader_bypass");
	private record BypassCase(String name, java.awt.Color color, Shape shape) {
	}

	private static List<BypassCase> bypassCases(int x) {
		List<BypassCase> cases = new java.util.ArrayList<>();
		java.awt.Color[] colors = {java.awt.Color.RED, java.awt.Color.GREEN, java.awt.Color.BLUE, java.awt.Color.YELLOW,
			java.awt.Color.MAGENTA, java.awt.Color.CYAN, new java.awt.Color(255, 128, 0), new java.awt.Color(128, 0, 255)};
		for (RenderHint hint : RenderHint.values()) {
			int i = hint.ordinal();
			Vec3 open = new Vec3(x - 6 + i * 3, Y + 1, 6);
			cases.add(new BypassCase("box " + hint, colors[i], ShapeGenerator.generateBoxFace()
				.aabb(open, open.add(2, 2, 2)).color(colors[i]).seeThrough(false).build(hint)));
			Vec3 hidden = new Vec3(x + 2.5 + i * 2, Y + 1.5, 7);
			cases.add(new BypassCase("see-through box " + hint, colors[2 + i], ShapeGenerator.generateBoxFace()
				.aabb(hidden, hidden.add(1, 1, 1)).color(colors[2 + i]).seeThrough(true).build(hint)));
			Vec3 line = new Vec3(x - 6 + i * 7, Y + 4.5, 6);
			cases.add(new BypassCase("line " + hint, colors[4 + i], ShapeGenerator.generateLine()
				.start(line).end(line.add(5, 0, 0)).lineWidth(8).color(colors[4 + i]).seeThrough(false).build(hint)));
		}
		for (int i = 0; i < 2; i++) {
			Shape text = ShapeGenerator.generateText().pos(i == 0 ? new Vec3(x, Y + 5.5, 6) : new Vec3(x + 7, Y + 2, 7))
				.addText("\u2588\u2588", colors[6 + i]).shadow(false).outline(false)
				.billBoardMode(ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape.BillBoardMode.ALL).seeThrough(i == 1).build();
			text.forceSetWorldScale(new Vec3(4, 4, 4));
			cases.add(new BypassCase(i == 0 ? "text" : "see-through text", colors[6 + i], text));
		}
		return cases;
	}

	private static void shaderBypass(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		String pack = System.getProperty("lucidity.gametest.shaderPack");
		if (pack == null) {
			LOGGER.info("[bypass] skipped, no -PgametestShaderPack");
			return;
		}
		TestServerContext server = sp.getServer();
		int x = 41000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 8, Y, -2, x + 8, Y, 10, "grass_block"));
		server.runCommand(fill(x + 2, Y + 1, 5, x + 8, Y + 3, 5, "stone"));
		look(ctx, server, x, Y + 2, -3, 0, 0);
		List<BypassCase> cases = ctx.computeOnClient(mc -> {
			List<BypassCase> added = bypassCases(x);
			for (int i = 0; i < added.size(); i++) ShapeRegistry.add(BYPASS_SHAPES.withSuffix("/" + i), added.get(i).shape());
			return added;
		});
		BypassTarget.RYANS_RENDERING_KIT.config().setBooleanValue(true);
		settle(ctx);
		int[] vanilla = countBypassColors(ctx, cases, "shader_bypass_vanilla");

		ctx.runOnClient(mc -> setIrisShaders(java.nio.file.Path.of(pack), true));
		ctx.waitTicks(40);
		settle(ctx);
		int[] on = countBypassColors(ctx, cases, "shader_bypass_on");

		BypassTarget.RYANS_RENDERING_KIT.config().setBooleanValue(false);
		ctx.waitTicks(10);
		int[] off = countBypassColors(ctx, cases, "shader_bypass_off");
		BypassTarget.RYANS_RENDERING_KIT.config().setBooleanValue(true);

		ctx.runOnClient(mc -> {
			setIrisShaders(null, false);
			ShapeRegistry.removeAll(BYPASS_SHAPES);
		});
		ctx.waitTicks(20);

		for (int i = 0; i < cases.size(); i++) {
			LOGGER.info("[bypass] {} pixels: vanilla={} shaders+bypass={} shaders-only={}", cases.get(i).name(), vanilla[i], on[i], off[i]);
		}
		for (int i = 0; i < cases.size(); i++) {
			check(vanilla[i] > 50, cases.get(i).name() + " is visible without shaders");
			check(on[i] >= vanilla[i] * 0.8, cases.get(i).name() + " keeps its vanilla colour under shaders with the bypass on");
		}
	}

	private static java.nio.file.Path frameShot(ClientGameTestContext ctx, String name) {
		java.nio.file.Path path = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("screenshots").resolve(name + ".png");
		boolean[] done = {false};
		ctx.runOnClient(mc -> net.minecraft.client.Screenshot.takeScreenshot(
			//? if >=26.2 {
			/*mc.gameRenderer.mainRenderTarget(),
			*///?} else {
			mc.getMainRenderTarget(),
			//?}
			image -> {
				try (image) {
					java.nio.file.Files.createDirectories(path.getParent());
					image.writeToFile(path);
				} catch (java.io.IOException e) {
					throw new RuntimeException(e);
				}
				done[0] = true;
			}));
		ctx.waitFor(mc -> done[0]);
		return path;
	}

	private static int[] countBypassColors(ClientGameTestContext ctx, List<BypassCase> cases, String name) {
		int[] counts = new int[cases.size()];
		try {
			java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(frameShot(ctx, name).toFile());
			for (int py = 0; py < image.getHeight(); py++) {
				for (int px = 0; px < image.getWidth(); px++) {
					int rgb = image.getRGB(px, py);
					for (int i = 0; i < counts.length; i++) {
						java.awt.Color color = cases.get(i).color();
						if (Math.abs(((rgb >> 16) & 0xFF) - color.getRed()) <= 12
								&& Math.abs(((rgb >> 8) & 0xFF) - color.getGreen()) <= 12
								&& Math.abs((rgb & 0xFF) - color.getBlue()) <= 12) {
							counts[i]++;
						}
					}
				}
			}
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
		return counts;
	}

	private static void serverThreadShapes(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 7000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 6, Y, -4, x + 6, Y, 8, "stone"));
		look(ctx, server, x, Y + 2, -4, 0, 15);
		FeatureToggle[] toggles = {FeatureToggle.BOAT_VIEW_RESTRICTION, FeatureToggle.ITEM_MERG_RANGE_VISUALIZE,
			FeatureToggle.WITHER_DESTRUCTION_VISUALIZE, FeatureToggle.SCULK_SENSOR_VISUALIZE};
		ctx.runOnClient(mc -> {
			for (FeatureToggle toggle : toggles) setToggle(toggle, true);
		});
		server.runCommand("summon oak_boat " + (x - 3) + " " + (Y + 1) + " 3");
		server.runCommand("summon item " + x + " " + (Y + 1) + " 2 {Item:{id:\"minecraft:stone\"},PickupDelay:32767}");
		server.runCommand("summon wither " + (x + 3) + " " + (Y + 1) + " 5 {NoAI:1b,Invul:0}");
		server.runCommand("summon allay " + x + " " + (Y + 2) + " 6 {NoAI:1b}");
		ctx.waitTicks(20);
		shot(ctx, "server_thread_shapes");
		for (String prefix : List.of("boat_view_restriction_arc_", "boat_view_restriction_left_", "item_merge_range_box_", "wither_destruction_box_")) {
			int count = ctx.computeOnClient(mc -> countShapes(prefix));
			LOGGER.info("[threads] {} shapes={}", prefix, count);
			check(count > 0, prefix + " is added from the server thread");
		}
		ctx.runOnClient(mc -> {
			for (FeatureToggle toggle : toggles) setToggle(toggle, false);
		});
		server.runCommand("kill @e[type=!player,distance=..64]");
		ctx.waitTicks(5);
	}

	private static void creakingHeart(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 6000;
		goTo(ctx, sp, x, 0);
		BlockPos heart = new BlockPos(x, Y, 0);
		server.runCommand(setblock(x, Y, 0, "creaking_heart"));
		ctx.runOnClient(mc -> setToggle(FeatureToggle.CREAKING_HEART_INDICATOR, true));

		look(ctx, server, x, Y + 2, -10, 0, 10);
		int far = ctx.computeOnClient(mc -> sendHeartTrail(mc, heart));
		LOGGER.info("[creaking] far: indicator shapes right after packet = {}", far);
		ctx.waitTicks(5);
		shot(ctx, "creaking_heart_far");

		look(ctx, server, x, Y, -1, 0, 30);
		int present = 0;
		for (int i = 0; i < 20; i++) {
			if (ctx.computeOnClient(mc -> sendHeartTrail(mc, heart)) > 0) {
				present++;
			}
			ctx.waitTick();
		}
		LOGGER.info("[creaking] near: indicator re-created on {}/20 packets", present);
		ctx.runOnClient(mc -> setToggle(FeatureToggle.CREAKING_HEART_INDICATOR, false));
	}

	private static void treeGrowthSpace(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 11000;
		goTo(ctx, sp, x + 15, 0);
		server.runCommand(fill(x - 3, Y, -4, x + 63, Y, 4, "grass_block"));
		server.runCommand(fill(x - 3, Y + 1, -4, x + 63, Y + 30, 4, "air"));
		server.runCommand(setblock(x, Y + 1, 0, "oak_sapling"));
		server.runCommand(setblock(x + 6, Y + 1, 0, "oak_sapling"));
		server.runCommand(setblock(x + 7, Y + 4, 0, "stone"));
		server.runCommand(setblock(x + 12, Y + 1, 0, "oak_sapling"));
		server.runCommand(setblock(x + 12, Y + 4, 0, "stone"));
		server.runCommand(setblock(x + 18, Y + 1, 0, "oak_sapling"));
		server.runCommand(setblock(x + 19, Y + 8, 0, "stone"));
		server.runCommand(fill(x + 24, Y + 1, 0, x + 25, Y + 1, 1, "dark_oak_sapling"));
		server.runCommand(setblock(x + 31, Y + 1, 0, "dark_oak_sapling"));
		checkBuilt(sp, ctx, new BlockPos(x + 31, Y + 1, 0));
		look(ctx, server, x + 15, Y + 12, -16, 0, 25);

		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.TREE_GROWTH_SPACE_RANGE.setIntegerValue(32);
			setToggle(FeatureToggle.TREE_GROWTH_SPACE_VISUALIZE, true);
		});
		ctx.waitTicks(45);
		Map<BlockPos, Object[]> expected = Map.of(
			new BlockPos(x, Y + 1, 0), new Object[]{"clear", 1.0},
			new BlockPos(x + 6, Y + 1, 0), new Object[]{"side stone at layer 3, only fancy oak fits", 0.1},
			new BlockPos(x + 12, Y + 1, 0), new Object[]{"stone right above at layer 3", 0.0},
			new BlockPos(x + 18, Y + 1, 0), new Object[]{"side stone at layer 7, oak h6 fails", 0.7},
			new BlockPos(x + 24, Y + 1, 0), new Object[]{"clear 2x2 dark oak", 1.0},
			new BlockPos(x + 31, Y + 1, 0), new Object[]{"single dark oak", -1.0}
		);
		Map<BlockPos, TreeGrowthSpaceCalculator.Prediction> shown = ctx.computeOnClient(mc -> TreeGrowthSpaceManager.shown());
		int pass = 0;
		for (Map.Entry<BlockPos, Object[]> entry : expected.entrySet()) {
			TreeGrowthSpaceCalculator.Prediction p = shown.get(entry.getKey());
			double want = (double) entry.getValue()[1];
			boolean ok = p != null && (want < 0 ? "needs 2x2".equals(p.problem()) : Math.abs(p.chance() - want) < 1e-6 && p.problem() == null);
			if (ok) {
				pass++;
			}
			LOGGER.info("[tree] {} {} ({}): expected={} got={}", ok ? "PASS" : "FAIL", entry.getKey().toShortString(), entry.getValue()[0], want,
				p == null ? "none" : p.treeName() + (p.mega() ? " 2x2" : "") + " h" + p.minHeight() + "-" + p.maxHeight() + " chance=" + p.chance()
					+ " problem=" + p.problem() + " spaceBoxes=" + p.space().size() + " canopyBoxes=" + p.canopy().size() + " blockers=" + p.blockers());
		}
		int shapes = ctx.computeOnClient(mc -> countShapes("tree_growth_space/"));
		LOGGER.info("[tree] predictions={} expectedPassed={}/{} shapes={}", shown.size(), pass, expected.size(), shapes);
		shot(ctx, "tree_growth_space_on");

		for (BlockPos sapling : List.of(new BlockPos(x, Y + 1, 0), new BlockPos(x + 24, Y + 1, 0))) {
			double ms = ctx.computeOnClient(mc -> {
				FeatureSimulator.clearCache();
				FeatureSimulator.startScan();
				long start = System.nanoTime();
				TreeGrowthSpaceCalculator.predict(mc.level, sapling, mc.level.getBlockState(sapling));
				return (System.nanoTime() - start) / 1e6;
			});
			LOGGER.info("[tree] canopy simulation at {} took {} ms", sapling.toShortString(), ms);
		}

		server.runCommand(setblock(x + 40, Y, 0, "crimson_nylium"));
		server.runCommand(setblock(x + 40, Y + 1, 0, "crimson_fungus"));
		server.runCommand(setblock(x + 44, Y + 1, 0, "warped_fungus"));
		server.runCommand(fill(x + 48, Y, 0, x + 58, Y, 0, "mycelium"));
		server.runCommand(setblock(x + 48, Y + 1, 0, "red_mushroom"));
		server.runCommand(setblock(x + 54, Y + 1, 0, "brown_mushroom"));
		server.runCommand(setblock(x + 54, Y + 4, 0, "stone"));
		server.runCommand(setblock(x + 58, Y, 0, "stone"));
		server.runCommand(setblock(x + 58, Y + 1, 0, "brown_mushroom"));
		look(ctx, server, x + 49, Y + 12, -18, 0, 25);
		ctx.waitTicks(45);
		Map<BlockPos, Object[]> fungi = Map.of(
			new BlockPos(x + 40, Y + 1, 0), new Object[]{"crimson fungus on nylium", 1.0, null},
			new BlockPos(x + 44, Y + 1, 0), new Object[]{"warped fungus on grass", 0.0, "needs warped_nylium"},
			new BlockPos(x + 48, Y + 1, 0), new Object[]{"red mushroom in the open", 1.0, null},
			new BlockPos(x + 54, Y + 1, 0), new Object[]{"brown mushroom under stone", 0.0, "no room"},
			new BlockPos(x + 58, Y + 1, 0), new Object[]{"brown mushroom on stone in daylight", 0.0, "light 15 > 12"}
		);
		Map<BlockPos, TreeGrowthSpaceCalculator.Prediction> shownFungi = ctx.computeOnClient(mc -> TreeGrowthSpaceManager.shown());
		int fungiPass = 0;
		for (Map.Entry<BlockPos, Object[]> entry : fungi.entrySet()) {
			TreeGrowthSpaceCalculator.Prediction p = shownFungi.get(entry.getKey());
			double want = (double) entry.getValue()[1];
			Object problem = entry.getValue()[2];
			boolean ok = p != null && java.util.Objects.equals(problem, p.problem())
				&& (problem != null || Math.abs(p.chance() - want) < 1e-6 && !p.canopy().isEmpty());
			if (ok) {
				fungiPass++;
			}
			LOGGER.info("[tree] {} {} ({}): expected={}/{} got={}", ok ? "PASS" : "FAIL", entry.getKey().toShortString(), entry.getValue()[0], want, problem,
				p == null ? "none" : p.treeName() + " h" + p.minHeight() + "-" + p.maxHeight() + " chance=" + p.chance()
					+ " problem=" + p.problem() + " canopyBoxes=" + p.canopy().size());
		}
		LOGGER.info("[tree] fungi and mushrooms passed={}/{}", fungiPass, fungi.size());
		shot(ctx, "tree_growth_fungi_on");

		ctx.runOnClient(mc -> setToggle(FeatureToggle.TREE_GROWTH_SPACE_VISUALIZE, false));
		ctx.waitTicks(2);
		int remaining = ctx.computeOnClient(mc -> countShapes("tree_growth_space/"));
		LOGGER.info("[tree] after toggle off: shapes={} (expected 0)", remaining);
		ctx.runOnClient(mc -> LucidityConfigs.Generic.TREE_GROWTH_SPACE_RANGE.setIntegerValue(16));
	}

	private static int countShapes(String prefix) {
		int count = 0;
		for (var manager : ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers.managers) {
			for (var map : List.of(manager.batchShapeGroup.normalShapeMap, manager.batchShapeGroup.seeThroughShapeMap)) {
				for (var id : map.keySet()) {
					if (id.getPath().startsWith(prefix)) {
						count++;
					}
				}
			}
		}
		for (var manager : ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers.emptyManagers) {
			for (var id : manager.shapeGroup.shapeMap.keySet()) {
				if (id.getPath().startsWith(prefix)) {
					count++;
				}
			}
		}
		return count;
	}

	private static void keyPresses(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 11000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 2, Y, -2, x + 2, Y, 2, "stone"));
		look(ctx, server, x, Y + 2, -4, 0, 20);
		ctx.runOnClient(mc -> setToggle(FeatureToggle.RENDER_KEY_PRESSES, true));

		TestInput input = ctx.getInput();
		input.holdKey(InputConstants.KEY_J);
		input.holdKey(InputConstants.KEY_K);
		input.holdMouse(InputConstants.MOUSE_BUTTON_MIDDLE);
		ctx.waitTicks(2);
		logKeyPresses(ctx, "held J, K, middle");
		shot(ctx, "key_presses_held");

		input.releaseKey(InputConstants.KEY_J);
		ctx.waitTicks(2);
		logKeyPresses(ctx, "released J");

		input.releaseKey(InputConstants.KEY_K);
		input.releaseMouse(InputConstants.MOUSE_BUTTON_MIDDLE);
		ctx.waitTicks(2);
		logKeyPresses(ctx, "released all");
		shot(ctx, "key_presses_released");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.RENDER_KEY_PRESSES, false));
	}

	private static void blockStateItems(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 106000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 3, Y, -3, x + 3, Y, 5, "stone"));
		server.runCommand("kill @e[type=minecraft:item,x=" + (x - 3) + ",y=" + Y + ",z=-3,dx=7,dy=5,dz=9]");
		server.runCommand("gamemode survival @p");
		server.runCommand("effect give @p minecraft:resistance infinite 255 true");
		server.runCommand("clear @p");
		look(ctx, server, x, Y + 1, 0, 0, 25);
		String[][] items = {
			{"stone_stairs", "waterlogged:\"true\""},
			{"oak_trapdoor", "open:\"true\""},
			{"stone_slab", "type:\"top\""},
			{"stone_stairs", "facing:\"east\",shape:\"outer_left\""},
			{"oak_stairs", "facing:\"south\",half:\"top\""},
			{"oak_door", "open:\"true\""},
			{"oak_trapdoor", "open:\"true\",half:\"top\",waterlogged:\"true\""},
			{"oak_fence", "north:\"true\",south:\"true\""},
			{"stone_slab", "waterlogged:\"true\""}
		};
		for (int i = 0; i < items.length; i++) {
			server.runCommand("item replace entity @p container." + (9 + i) + " with " + items[i][0]);
			server.runCommand("item replace entity @p container." + (18 + i) + " with " + items[i][0] + "[block_state={" + items[i][1] + "}]");
			server.runCommand("item replace entity @p container." + i + " with " + items[i][0] + "[block_state={" + items[i][1] + "}]");
		}
		server.runCommand("summon item " + (x + 0.5) + " " + (Y + 1) + " 2.5 {PickupDelay:32767,Item:{id:\"minecraft:stone_stairs\",count:1,components:{\"minecraft:block_state\":{waterlogged:\"true\"}}}}");
		server.runCommand("summon item " + (x + 1.5) + " " + (Y + 1) + " 2.5 {PickupDelay:32767,Item:{id:\"minecraft:oak_trapdoor\",count:1,components:{\"minecraft:block_state\":{open:\"true\"}}}}");
		server.runCommand("summon item " + (x - 0.5) + " " + (Y + 1) + " 2.5 {PickupDelay:32767,Item:{id:\"minecraft:stone_stairs\",count:1}}");
		settle(ctx);
		try {
			ctx.runOnClient(mc -> {
				setToggle(FeatureToggle.BLOCK_STATE_ITEM_MODEL, true);
				var inventory = mc.player.getInventory();
				for (int i = 0; i < items.length; i++) {
					var plain = inventory.getItem(9 + i);
					var stated = inventory.getItem(18 + i);
					var base = mc.getModelManager().getItemModel(stated.get(net.minecraft.core.component.DataComponents.ITEM_MODEL));
					boolean swapped = ml.mypals.lucidity.features.blockStateItemModel.BlockStateItemModels.resolve(mc.getModelManager(), base, stated) != base;
					boolean plainSwapped = ml.mypals.lucidity.features.blockStateItemModel.BlockStateItemModels.resolve(mc.getModelManager(), base, plain) != base;
					boolean expected = !items[i][0].equals("oak_door");
					check(swapped == expected && !plainSwapped, items[i][0] + "[" + items[i][1] + "] uses the block state model: " + swapped);
				}
				setToggle(FeatureToggle.BLOCK_STATE_ITEM_MODEL, false);
			});
			for (boolean on : new boolean[]{false, true}) {
				String suffix = on ? "on" : "off";
				ctx.runOnClient(mc -> setToggle(FeatureToggle.BLOCK_STATE_ITEM_MODEL, on));
				ctx.waitTicks(3);
				shot(ctx, "block_state_items_world_" + suffix);
				ctx.runOnClient(mc -> Platform.setScreen(mc, new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
				ctx.waitTicks(5);
				shot(ctx, "block_state_items_inventory_" + suffix);
				ctx.runOnClient(mc -> Platform.setScreen(mc, null));
			}
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.BLOCK_STATE_ITEM_MODEL, false));
			server.runCommand("kill @e[type=minecraft:item,x=" + (x - 3) + ",y=" + Y + ",z=-3,dx=7,dy=5,dz=9]");
			server.runCommand("clear @p");
			server.runCommand("effect clear @p");
			server.runCommand("gamemode spectator @p");
		}
	}

	private static void messageToasts(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 95000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 2, Y, -2, x + 2, Y, 2, "stone"));
		look(ctx, server, x, Y + 2, -4, 0, 20);

		ctx.runOnClient(mc -> {
			setToggle(FeatureToggle.MALILIB_MESSAGE_TOASTS, false);
			InfoUtils.showInGameMessage(Message.MessageType.WARNING, 2000L, "malilib's own in-game message box");
			InfoUtils.printBooleanConfigToggleMessage("Some Feature", true);
		});
		ctx.waitTicks(4);
		shot(ctx, "message_toasts_malilib_original");
		ctx.waitTicks(50);

		ctx.runOnClient(mc -> {
			MessageToasts.clear();
			setToggle(FeatureToggle.MALILIB_MESSAGE_TOASTS, true);
			LucidityConfigs.Generic.MESSAGE_TOAST_POSITION.setOptionListValue(MessageToastPosition.TOP_RIGHT);
			LucidityConfigs.Generic.MESSAGE_TOAST_ANIMATION_MS.setIntegerValue(250);
			fireHotkey(FeatureToggle.ZALGO_TEXT_DEOBF.getKeybind(), fi.dy.masa.malilib.hotkeys.KeyAction.PRESS);
		});
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> InfoUtils.showInGameMessage(Message.MessageType.SUCCESS, 4000L, "Saved schematic 'farm'"));
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> InfoUtils.showInGameMessage(Message.MessageType.WARNING, 4000L, "Placement is out of sync with the world"));
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> {
			InfoUtils.showInGameMessage(Message.MessageType.ERROR, 4000L, "Could not load the schematic: the file is missing or broken, and a message this long wraps onto more lines");
			InfoUtils.showInGameMessage(Message.MessageType.WARNING, 4000L, "Placement is out of sync with the world");
		});
		ctx.waitTicks(1);
		logToasts(ctx, "sliding in");
		shot(ctx, "message_toasts_sliding_in");
		ctx.waitTicks(10);
		logToasts(ctx, "settled");
		shot(ctx, "message_toasts_settled");
		waitForExit(ctx, "INFO");
		logToasts(ctx, "first leaving");
		shot(ctx, "message_toasts_first_leaving");
		waitForExit(ctx, "SUCCESS");
		logToasts(ctx, "older leaving");
		shot(ctx, "message_toasts_older_leaving");
		ctx.waitFor(mc -> MessageToasts.describe().isEmpty(), 400);
		logToasts(ctx, "all gone");

		server.runCommand("recipe take @p *");
		server.runCommand("recipe give @p *");
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> InfoUtils.showInGameMessage(Message.MessageType.INFO, 3000L, "Below the vanilla toast"));
		ctx.waitTicks(15);
		logToasts(ctx, "top right under a vanilla toast");
		shot(ctx, "message_toasts_vanilla_toast");
		ctx.waitTicks(120);

		server.runCommand("effect give @p minecraft:speed 30 0");
		server.runCommand("effect give @p minecraft:poison 30 0");
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> {
			InfoUtils.showInGameMessage(Message.MessageType.INFO, 3000L, "Below the effect icons");
			InfoUtils.showInGameMessage(Message.MessageType.SUCCESS, 3000L, "Second one");
		});
		ctx.waitTicks(10);
		logToasts(ctx, "top right with effects");
		shot(ctx, "message_toasts_effects");
		server.runCommand("effect clear @p");
		ctx.waitTicks(70);

		holdItem(server, "breeze_rod");
		ctx.runOnClient(mc -> LucidityConfigs.Generic.MESSAGE_TOAST_POSITION.setOptionListValue(MessageToastPosition.BOTTOM_LEFT));
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> {
			InfoUtils.showInGameMessage(Message.MessageType.INFO, 3000L, "Above the wand HUD");
			InfoUtils.showInGameMessage(Message.MessageType.ERROR, 3000L, "Newest sits lowest");
		});
		ctx.waitTicks(10);
		int wandHeight = ctx.computeOnClient(mc -> WandHudRenderer.lastHeight());
		LOGGER.info("[message_toasts] wand HUD height {}", wandHeight);
		logToasts(ctx, "bottom left above wand HUD");
		shot(ctx, "message_toasts_bottom_left");
		server.runCommand("item replace entity @p weapon.mainhand with air");
		ctx.waitTicks(70);

		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.MESSAGE_TOAST_POSITION.setOptionListValue(MessageToastPosition.TOP_RIGHT);
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(5);
		ctx.runOnClient(mc -> InfoUtils.showGuiMessage(Message.MessageType.SUCCESS, 3000, "Shown over the config screen"));
		ctx.waitTicks(10);
		logToasts(ctx, "config screen");
		shot(ctx, "message_toasts_config_screen");
		ctx.runOnClient(mc -> Platform.setScreen(mc, null));
		ctx.waitTicks(70);

		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.MESSAGE_TOAST_ANIMATION_MS.setIntegerValue(0);
			InfoUtils.showInGameMessage(Message.MessageType.INFO, 2000L, "No animation");
		});
		ctx.waitTicks(1);
		logToasts(ctx, "no animation");
		ctx.waitTicks(45);
		logToasts(ctx, "no animation expired");

		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.MESSAGE_TOAST_ANIMATION_MS.setIntegerValue(250);
			LucidityConfigs.Generic.MESSAGE_TOAST_ACTIONBAR.setBooleanValue(false);
			InfoUtils.printBooleanConfigToggleMessage("Some Feature", false);
			InfoUtils.showInGameMessage(Message.MessageType.INFO, 3000L, "In-game messages still become toasts");
		});
		ctx.waitTicks(10);
		logToasts(ctx, "action bar messages left above the hotbar");
		shot(ctx, "message_toasts_actionbar_off");
		ctx.runOnClient(mc -> LucidityConfigs.Generic.MESSAGE_TOAST_ACTIONBAR.setBooleanValue(true));

		ctx.runOnClient(mc -> {
			LucidityConfigs.Generic.MESSAGE_TOAST_ANIMATION_MS.setIntegerValue(250);
			setToggle(FeatureToggle.ZALGO_TEXT_DEOBF, false);
			MessageToasts.clear();
		});
	}

	private static void waitForExit(ClientGameTestContext ctx, String type) {
		java.util.regex.Pattern exit = java.util.regex.Pattern.compile("exit=([0-9.]+)$");
		ctx.waitFor(mc -> MessageToasts.describe().stream().anyMatch(line -> {
			java.util.regex.Matcher matcher = exit.matcher(line);
			return line.startsWith(type) && matcher.find() && Float.parseFloat(matcher.group(1)) >= 0.3f;
		}), 400);
	}

	private static void logToasts(ClientGameTestContext ctx, String label) {
		List<String> toasts = ctx.computeOnClient(mc -> MessageToasts.describe());
		LOGGER.info("[message_toasts] {}: {} toast(s)", label, toasts.size());
		toasts.forEach(line -> LOGGER.info("[message_toasts]   {}", line));
	}

	private static void placementPreview(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 50000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 16, Y - 1, -12, x + 16, Y, 12, "stone"));
		server.runCommand(fill(x - 16, Y + 1, -12, x + 16, Y + 6, 12, "air"));
		server.runCommand(setblock(x + 2, Y + 1, 0, "stone"));
		server.runCommand(setblock(x, Y + 1, -2, "oak_stairs[facing=east]"));
		server.runCommand(setblock(x + 4, Y + 1, 3, "oak_fence"));
		server.runCommand(setblock(x + 6, Y + 1, -3, "stone"));
		server.runCommand(setblock(x + 6, Y + 2, -3, "rail"));
		server.runCommand(setblock(x - 6, Y + 1, -7, "stone"));
		server.runCommand(setblock(x - 6, Y + 1, -3, "stone"));
		server.runCommand(setblock(x - 6, Y + 1, -6, "tripwire_hook[facing=south]"));
		server.runCommand(setblock(x - 6, Y + 1, -5, "tripwire"));
		server.runCommand(setblock(x - 1, Y + 1, 6, "redstone_lamp"));
		server.runCommand(setblock(x + 1, Y + 1, 6, "copper_bulb"));
		server.runCommand(fill(x, Y + 1, 7, x, Y + 1, 8, "powered_rail[shape=north_south]"));
		server.runCommand(setblock(x, Y + 2, 6, "oak_trapdoor"));
		server.runCommand(fill(x, Y + 1, 4, x, Y + 1, 5, "redstone_wire"));
		server.runCommand(fill(x - 14, Y + 1, -2, x - 10, Y + 1, 2, "stone"));
		server.runCommand(fill(x - 13, Y + 1, -1, x - 11, Y + 1, 1, "water"));
		server.runCommand(fill(x + 12, Y + 1, 0, x + 12, Y + 2, 0, "iron_block"));
		server.runCommand(fill(x + 11, Y + 2, 0, x + 13, Y + 2, 0, "iron_block"));
		server.runCommand(setblock(x + 12, Y + 1, -6, "redstone_block"));
		server.runCommand("gamemode creative @p");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.PLACEMENT_PREVIEW, true));
		try {
			settle(ctx);
			Direction up = Direction.UP;
			placementCase(ctx, server, "slab_bottom", "oak_slab", new BlockPos(x - 2, Y, 0), up, new Vec3(x - 1.5, Y + 1.0, 0.5),
				Map.of(new BlockPos(x - 2, Y + 1, 0), "type=bottom"));
			placementCase(ctx, server, "slab_top", "oak_slab", new BlockPos(x + 2, Y + 1, 0), Direction.WEST, new Vec3(x + 2.0, Y + 1.75, 0.5),
				Map.of(new BlockPos(x + 1, Y + 1, 0), "type=top"));
			placementCase(ctx, server, "stairs_straight", "oak_stairs", new BlockPos(x - 2, Y, -3), up, new Vec3(x - 1.5, Y + 1.0, -2.5),
				Map.of(new BlockPos(x - 2, Y + 1, -3), "facing=north,half=bottom,shape=straight"));
			placementCase(ctx, server, "stairs_corner", "oak_stairs", new BlockPos(x, Y, -1), up, new Vec3(x + 0.5, Y + 1.0, -0.5),
				Map.of(new BlockPos(x, Y + 1, -1), "facing=north,half=bottom,shape=outer_right"));
			placementCase(ctx, server, "fence", "oak_fence", new BlockPos(x + 3, Y, 3), up, new Vec3(x + 3.5, Y + 1.0, 3.5),
				Map.of(new BlockPos(x + 3, Y + 1, 3), "east=true", new BlockPos(x + 4, Y + 1, 3), "west=true"));
			placementCase(ctx, server, "door", "oak_door", new BlockPos(x - 4, Y, 3), up, new Vec3(x - 3.5, Y + 1.0, 3.5),
				Map.of(new BlockPos(x - 4, Y + 1, 3), "facing=north,half=lower", new BlockPos(x - 4, Y + 2, 3), "facing=north,half=upper"));
			placementCase(ctx, server, "rail_slope", "rail", new BlockPos(x + 5, Y, -3), up, new Vec3(x + 5.5, Y + 1.0, -2.5),
				Map.of(new BlockPos(x + 5, Y + 1, -3), "shape=ascending_east", new BlockPos(x + 6, Y + 2, -3), "shape=east_west"));
			placementCase(ctx, server, "tripwire_hook", "tripwire_hook", new BlockPos(x - 6, Y + 1, -3), Direction.NORTH, new Vec3(x - 5.5, Y + 1.5, -3.0),
				new Vec3(2.5, 0.8, -2.5), Map.of(new BlockPos(x - 6, Y + 1, -4), "facing=north,powered=false,attached=true",
					new BlockPos(x - 6, Y + 1, -6), "attached=true", new BlockPos(x - 6, Y + 1, -5), "attached=true"));
			placementCase(ctx, server, "redstone", "redstone_block", new BlockPos(x, Y, 6), up, new Vec3(x + 0.5, Y + 1.0, 6.5), Map.of(
				new BlockPos(x - 1, Y + 1, 6), "lit=true", new BlockPos(x + 1, Y + 1, 6), "lit=true,powered=true",
				new BlockPos(x, Y + 1, 7), "powered=true", new BlockPos(x, Y + 1, 8), "powered=true", new BlockPos(x, Y + 2, 6), "open=true",
				new BlockPos(x, Y + 1, 5), "power=15", new BlockPos(x, Y + 1, 4), "power=14"));
			placementCase(ctx, server, "sponge", "sponge", new BlockPos(x - 12, Y, 0), up, new Vec3(x - 11.5, Y + 1.0, 0.5),
				Map.of(new BlockPos(x - 12, Y + 1, 0), "wet_sponge", new BlockPos(x - 13, Y + 1, -1), REMOVED, new BlockPos(x - 11, Y + 1, 1), REMOVED));
			placementCase(ctx, server, "iron_golem", "carved_pumpkin", new BlockPos(x + 12, Y + 2, 0), up, new Vec3(x + 12.5, Y + 3.0, 0.5),
				Map.of(new BlockPos(x + 12, Y + 3, 0), REMOVED, new BlockPos(x + 12, Y + 1, 0), REMOVED, new BlockPos(x + 11, Y + 2, 0), REMOVED));
			server.runCommand("kill @e[type=iron_golem]");
			placementCase(ctx, server, "tnt", "tnt", new BlockPos(x + 11, Y, -6), up, new Vec3(x + 11.5, Y + 1.0, -5.5),
				Map.of(new BlockPos(x + 11, Y + 1, -6), REMOVED));
			server.runCommand("kill @e[type=tnt]");
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.PLACEMENT_PREVIEW, false));
			holdItem(server, "air");
			server.runCommand("gamemode spectator @p");
		}
	}

	private static final String REMOVED = "removed";

	private static void placementCase(ClientGameTestContext ctx, TestServerContext server, String label, String item, BlockPos clicked, Direction face, Vec3 location,
		Map<BlockPos, String> expected) {
		placementCase(ctx, server, label, item, clicked, face, location,
			face == Direction.UP ? new Vec3(0, 2.6, 2.6) : new Vec3(face.getStepX() * 3.0, 0.4, face.getStepZ() * 3.0), expected);
	}

	private static void placementCase(ClientGameTestContext ctx, TestServerContext server, String label, String item, BlockPos clicked, Direction face, Vec3 location,
		Vec3 away, Map<BlockPos, String> expected) {
		holdItem(server, item);
		aim(ctx, server, location.add(away), location);
		BlockHitResult hit = new BlockHitResult(location, face, clicked, false);
		var prediction = ctx.computeOnClient(mc ->
			ml.mypals.lucidity.features.blockPreview.PlacementPredictor.predict(mc.level, mc.player, InteractionHand.MAIN_HAND, hit, true));
		Map<BlockPos, BlockState> predicted = prediction.placed();
		Map<BlockPos, BlockState> removed = prediction.removed();
		String aimed = ctx.computeOnClient(mc -> mc.hitResult instanceof BlockHitResult block ? block.getBlockPos().toShortString() + " " + block.getDirection() : String.valueOf(mc.hitResult));
		Map<BlockPos, BlockState> shown = ctx.computeOnClient(mc -> Map.copyOf(ml.mypals.lucidity.features.blockPreview.BlockPreviewManager.shownPlacement()));
		Map<BlockPos, BlockState> shownRemovals = ctx.computeOnClient(mc -> Map.copyOf(ml.mypals.lucidity.features.blockPreview.BlockPreviewManager.shownRemovals()));
		LOGGER.info("[placement] {}: crosshair {} predicted {} removed {}", label, aimed, describe(predicted), describe(removed));
		for (Map.Entry<BlockPos, String> entry : expected.entrySet()) {
			if (entry.getValue().equals(REMOVED)) {
				check(removed.containsKey(entry.getKey()), label + " predicts " + entry.getKey().toShortString() + " disappears");
				continue;
			}

			BlockState state = predicted.get(entry.getKey());
			boolean matches = state != null;
			for (String property : entry.getValue().split(",")) {
				matches &= state != null && state.toString().contains(property);
			}
			check(matches, label + " predicts " + entry.getValue() + " at " + entry.getKey().toShortString());
		}
		check(shown.equals(predicted) && shownRemovals.equals(removed), label + " shows the predicted blocks for the crosshair");
		java.nio.file.Path on = shot(ctx, "placement_preview_" + label);
		ctx.runOnClient(mc -> setToggle(FeatureToggle.PLACEMENT_PREVIEW, false));
		ctx.waitTicks(3);
		java.nio.file.Path off = shot(ctx, "placement_preview_" + label + "_off");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.PLACEMENT_PREVIEW, true));
		check(changedPixels(off, on) > 0, label + " preview is drawn");

		ctx.runOnClient(mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit));
		ctx.waitTicks(5);
		Map<BlockPos, String> actual = server.computeOnServer(s -> {
			Map<BlockPos, String> states = new java.util.LinkedHashMap<>();
			predicted.keySet().forEach(pos -> states.put(pos, s.overworld().getBlockState(pos).toString()));
			removed.keySet().forEach(pos -> states.put(pos, s.overworld().getBlockState(pos).toString()));
			return states;
		});
		int mismatches = 0;
		for (Map.Entry<BlockPos, BlockState> entry : predicted.entrySet()) {
			if (!entry.getValue().toString().equals(actual.get(entry.getKey()))) {
				mismatches++;
				LOGGER.info("[placement] {}: {} predicted {} but vanilla placed {}", label, entry.getKey().toShortString(), entry.getValue(), actual.get(entry.getKey()));
			}
		}
		for (BlockPos pos : removed.keySet()) {
			if (!actual.get(pos).equals(Blocks.AIR.defaultBlockState().toString())) {
				mismatches++;
				LOGGER.info("[placement] {}: {} predicted to disappear but vanilla left {}", label, pos.toShortString(), actual.get(pos));
			}
		}
		check(mismatches == 0, label + " prediction matches what vanilla places");
	}

	private static void fluidFlowPreview(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 51000;
		goTo(ctx, sp, x + 24, 0);
		server.runCommand(fill(x - 12, Y - 5, -12, x + 60, Y, 12, "stone"));
		server.runCommand(fill(x - 12, Y + 1, -12, x + 60, Y + 6, 12, "air"));
		int pit = x + 20;
		server.runCommand(fill(pit + 2, Y - 3, 0, pit + 2, Y, 0, "air"));
		int lanes = x + 32;
		server.runCommand(fill(lanes - 1, Y + 1, -1, lanes + 6, Y + 1, 1, "stone"));
		server.runCommand(fill(lanes, Y + 1, 0, lanes + 2, Y + 1, 0, "air"));
		server.runCommand(fill(lanes - 1, Y + 1, 4, lanes + 6, Y + 1, 6, "stone"));
		server.runCommand(fill(lanes, Y + 1, 5, lanes + 6, Y + 1, 5, "air"));
		server.runCommand(setblock(lanes + 2, Y + 1, 5, "smooth_stone_slab"));
		int lava = x + 48;
		server.runCommand("gamemode creative @p");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.FLUID_FLOW_PREVIEW, true));
		try {
			settle(ctx);
			FlowingFluid water = (FlowingFluid) Fluids.WATER;

			Map<BlockPos, BlockState> flat = fluidCase(ctx, server, "flat", "water_bucket", water, new BlockPos(x, Y + 1, 0), 80);
			check(flat.size() == 113, "flat water fills a diamond of 113 blocks");
			check(amount(flat, x + 3, Y + 1, 0) == 5 && amount(flat, x + 7, Y + 1, 0) == 1 && amount(flat, x + 8, Y + 1, 0) == 0, "flat water loses one level per block");

			Map<BlockPos, BlockState> hole = fluidCase(ctx, server, "pit", "water_bucket", water, new BlockPos(pit, Y + 1, 0), 80);
			check(amount(hole, pit - 1, Y + 1, 0) == 0 && amount(hole, pit, Y + 1, -1) == 0, "water only flows towards the pit");
			BlockState bottom = hole.get(new BlockPos(pit + 2, Y - 3, 0));
			check(bottom != null && bottom.getFluidState().getValue(FlowingFluid.FALLING), "water falls to the bottom of the pit");

			check(fluidCase(ctx, server, "blocked_wall", "water_bucket", water, new BlockPos(lanes, Y + 1, 0), 80).size() == 3,
				"a stone wall stops the water after three blocks");
			check(fluidCase(ctx, server, "blocked_slab", "water_bucket", water, new BlockPos(lanes, Y + 1, 5), 80).size() == 2,
				"flowing water does not enter a slab");

			Map<BlockPos, BlockState> lavaCells = fluidCase(ctx, server, "lava", "lava_bucket", (FlowingFluid) Fluids.LAVA, new BlockPos(lava, Y + 1, 0), 260);
			check(lavaCells.size() == 25 && amount(lavaCells, lava + 3, Y + 1, 0) == 2 && amount(lavaCells, lava + 4, Y + 1, 0) == 0,
				"overworld lava reaches three blocks, losing two levels per block");
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.FLUID_FLOW_PREVIEW, false));
			holdItem(server, "air");
			server.runCommand("gamemode spectator @p");
		}
	}

	private static Map<BlockPos, BlockState> fluidCase(ClientGameTestContext ctx, TestServerContext server, String label, String bucket,
		FlowingFluid fluid, BlockPos source, int ticks) {
		holdItem(server, bucket);
		Vec3 target = new Vec3(source.getX() + 0.5, source.getY(), source.getZ() + 0.5);
		aim(ctx, server, target.add(0, 3.6, 1.0), target);
		var result = ctx.computeOnClient(mc -> {
			long start = System.nanoTime();
			var simulated = ml.mypals.lucidity.features.blockPreview.FluidFlowSimulator.simulate(mc.level, fluid, source, fluid.defaultFluidState().createLegacyBlock(), 2048, 32);
			LOGGER.info("[fluid] {}: simulated in {} us", label, (System.nanoTime() - start) / 1000);
			return simulated;
		});
		Map<BlockPos, BlockState> cells = result.changed();
		LOGGER.info("[fluid] {}: {} cells, {} steps, truncated={}, furthest hop {}: {}", label, cells.size(), result.steps(), result.truncated(),
			result.hops().values().stream().mapToInt(Integer::intValue).max().orElse(0), describeRelative(source, cells));

		BlockPos aimed = ctx.computeOnClient(mc -> {
			var resolved = mc.hitResult instanceof BlockHitResult block ? ml.mypals.lucidity.features.blockPreview.BlockPreviewManager.fluidSource(mc.level, mc.player, block) : null;
			return resolved == null ? null : resolved.pos();
		});
		check(source.equals(aimed), label + " bucket would pour at " + source.toShortString());
		Map<BlockPos, BlockState> shown = ctx.computeOnClient(mc -> Map.copyOf(ml.mypals.lucidity.features.blockPreview.BlockPreviewManager.shownFluid()));
		check(shown.equals(cells), label + " shows the simulated fluid");
		java.nio.file.Path on = shot(ctx, "fluid_flow_preview_" + label);
		ctx.runOnClient(mc -> setToggle(FeatureToggle.FLUID_FLOW_PREVIEW, false));
		ctx.waitTicks(3);
		java.nio.file.Path off = shot(ctx, "fluid_flow_preview_" + label + "_off");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.FLUID_FLOW_PREVIEW, true));
		check(changedPixels(off, on) > 0, label + " preview is drawn");

		holdItem(server, "air");
		String block = bucket.replace("_bucket", "");
		server.runCommand(setblock(source.getX(), source.getY(), source.getZ(), block));
		ctx.waitTicks(ticks);
		List<String> mismatches = server.computeOnServer(s -> {
			List<String> found = new java.util.ArrayList<>();
			for (BlockPos pos : BlockPos.betweenClosed(source.offset(-9, -6, -9), source.offset(9, 1, 9))) {
				FluidState actual = s.overworld().getFluidState(pos);
				FluidState predicted = cells.containsKey(pos) ? cells.get(pos).getFluidState() : Fluids.EMPTY.defaultFluidState();
				if (!actual.equals(predicted)) {
					found.add(pos.subtract(source).toShortString() + " predicted " + fluidText(predicted) + " vanilla " + fluidText(actual));
				}
			}
			return found;
		});
		LOGGER.info("[fluid] {}: {} differences from vanilla after {} ticks {}", label, mismatches.size(), ticks, mismatches);
		server.runCommand(fill(source.getX() - 9, source.getY() - 6, source.getZ() - 9, source.getX() + 9, source.getY() + 1, source.getZ() + 9, "air replace " + block));
		ctx.waitTicks(5);
		check(mismatches.isEmpty(), label + " prediction matches vanilla flow");
		return cells;
	}

	private static int amount(Map<BlockPos, BlockState> cells, int x, int y, int z) {
		BlockState state = cells.get(new BlockPos(x, y, z));
		return state == null ? 0 : state.getFluidState().getAmount();
	}

	private static String fluidText(FluidState fluid) {
		if (fluid.isEmpty()) {
			return "-";
		}
		return (fluid.isSource() ? "S" : String.valueOf(fluid.getAmount())) + (fluid.getValue(FlowingFluid.FALLING) ? "f" : "");
	}

	private static String describeRelative(BlockPos source, Map<BlockPos, BlockState> cells) {
		StringBuilder text = new StringBuilder();
		cells.entrySet().stream()
			.sorted(java.util.Comparator.<Map.Entry<BlockPos, BlockState>>comparingInt(entry -> -entry.getKey().getY())
				.thenComparingInt(entry -> entry.getKey().getX()).thenComparingInt(entry -> entry.getKey().getZ()))
			.forEach(entry -> text.append(entry.getKey().subtract(source).toShortString().replace(" ", "")).append('=')
				.append(fluidText(entry.getValue().getFluidState())).append(' '));
		return text.toString().trim();
	}

	private static String describe(Map<BlockPos, BlockState> states) {
		StringBuilder text = new StringBuilder();
		states.forEach((pos, state) -> text.append(pos.toShortString()).append(" -> ").append(state).append("; "));
		return text.toString();
	}

	private static void aim(ClientGameTestContext ctx, TestServerContext server, Vec3 eye, Vec3 target) {
		Vec3 delta = target.subtract(eye);
		float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
		server.runCommand("time set 6000");
		server.runCommand("tp @p " + eye.x + " " + (eye.y - 1.62) + " " + eye.z + " " + yaw + " " + pitch);
		ctx.waitTicks(6);
	}

	private static void enhancedWorldBorder(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 21000;
		goTo(ctx, sp, x, 0);
		int top = ctx.computeOnClient(mc -> mc.level.getMaxY() + 1);
		try {
			compareWorldBorder(ctx, server, "near", "overworld", x, top - 4);
			compareWorldBorder(ctx, server, "mid", "overworld", x, top - 24);
			compareWorldBorder(ctx, server, "far", "overworld", x, top - 60);
			server.runCommand("worldborder center " + x + " 0");
			server.runCommand("worldborder set 40");
			ctx.waitTicks(5);
			compareWorldBorder(ctx, server, "edge", "overworld", x + 12, top - 3, -90, -30);
			server.runCommand("worldborder set 59999968");
			server.runCommand("worldborder center 0 0");
			server.runCommand("execute in minecraft:the_nether run tp @p " + (x / 8 + 0.5) + " 250 0.5");
			ctx.waitFor(mc -> mc.level.dimension() == net.minecraft.world.level.Level.NETHER, 600);
			ctx.waitTicks(40);
			int netherTop = ctx.computeOnClient(mc -> mc.level.getMaxY() + 1);
			LOGGER.info("[world_border] nether top = {}", netherTop);
			compareWorldBorder(ctx, server, "nether", "the_nether", x / 8, netherTop - 4);
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.ENHANCED_WORLD_BORDER, false));
			server.runCommand("worldborder set 59999968");
			server.runCommand("worldborder center 0 0");
			server.runCommand("execute in minecraft:overworld run tp @p " + (x + 0.5) + " " + (Y + 10) + " 0.5");
			ctx.waitFor(mc -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD, 600);
		}
	}

	private static void litematicaMap(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		net.fabricmc.loader.api.FabricLoader loader = net.fabricmc.loader.api.FabricLoader.getInstance();
		if (!loader.isModLoaded("litematica") || !loader.isModLoaded("xaerominimap")) {
			LOGGER.warn("[litematica_map] needs Litematica and Xaero's Minimap (-PgametestLitematicaXaero), skipped");
			return;
		}
		TestServerContext server = sp.getServer();
		int x = 80000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 40, Y - 1, -40, x + 40, Y - 1, 40, "grass_block"));
		server.runCommand(fill(x - 15, Y, -12, x - 4, Y + 3, -5, "stone_bricks"));
		ctx.runOnClient(mc -> LitematicaMapScene.setUp(new BlockPos(x - 15, Y, -12), new BlockPos(x + 6, Y, 6)));
		try {
			look(ctx, server, x, Y + 10, 0, 0, 90);
			ctx.waitTicks(100);
			ctx.runOnClient(mc -> setToggle(FeatureToggle.LITEMATICA_MAP_BOXES, false));
			ctx.waitTicks(5);
			shot(ctx, "litematica_map_minimap_off");
			ctx.runOnClient(mc -> setToggle(FeatureToggle.LITEMATICA_MAP_BOXES, true));
			ctx.waitTicks(5);
			ctx.runOnClient(mc -> LitematicaMapScene.log(mc, "minimap_yaw0", false));
			shot(ctx, "litematica_map_minimap");
			look(ctx, server, x, Y + 10, 0, 45, 90);
			ctx.waitTicks(10);
			ctx.runOnClient(mc -> LitematicaMapScene.log(mc, "minimap_yaw45", false));
			shot(ctx, "litematica_map_minimap_yaw45");
			if (loader.isModLoaded("xaeroworldmap")) {
				ctx.runOnClient(LitematicaMapScene::openWorldMap);
				ctx.waitTicks(60);
				ctx.runOnClient(mc -> LitematicaMapScene.log(mc, "world_map", true));
				shot(ctx, "litematica_map_world_map");
				ctx.runOnClient(mc -> Platform.setScreen(mc, null));
				ctx.waitTicks(5);
			}
		} finally {
			ctx.runOnClient(mc -> {
				setToggle(FeatureToggle.LITEMATICA_MAP_BOXES, false);
				LitematicaMapScene.tearDown();
			});
		}
	}

	private static void compareWorldBorder(ClientGameTestContext ctx, TestServerContext server, String label, String dimension, int x, int y) {
		compareWorldBorder(ctx, server, label, dimension, x, y, 0, -45);
	}

	private static void compareWorldBorder(ClientGameTestContext ctx, TestServerContext server, String label, String dimension, int x, int y, float yaw, float pitch) {
		server.runCommand("time set 6000");
		server.runCommand("execute in minecraft:" + dimension + " run tp @p " + (x + 0.5) + " " + y + " 0.5 " + yaw + " " + pitch);
		ctx.waitTicks(5);
		ctx.runOnClient(mc -> setToggle(FeatureToggle.ENHANCED_WORLD_BORDER, false));
		ctx.waitTicks(2);
		java.nio.file.Path off = shot(ctx, "enhanced_world_border_" + label + "_off");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.ENHANCED_WORLD_BORDER, true));
		ctx.waitTicks(2);
		java.nio.file.Path on = shot(ctx, "enhanced_world_border_" + label);
		try {
			java.awt.image.BufferedImage a = javax.imageio.ImageIO.read(off.toFile());
			java.awt.image.BufferedImage b = javax.imageio.ImageIO.read(on.toFile());
			int changed = 0;
			for (int px = 0; px < a.getWidth(); px++) {
				for (int py = 0; py < a.getHeight(); py++) {
					int before = a.getRGB(px, py);
					int after = b.getRGB(px, py);
					int diff = 0;
					for (int shift = 0; shift <= 16; shift += 8) {
						diff += Math.abs(((before >> shift) & 0xFF) - ((after >> shift) & 0xFF));
					}
					if (diff > 24) {
						changed++;
					}
				}
			}
			LOGGER.info("[world_border] {}: y={} changed pixels {} / {}", label, y, changed, a.getWidth() * a.getHeight());
		} catch (Exception e) {
			LOGGER.warn("[world_border] could not compare {}", label, e);
		}
	}

	private static void logKeyPresses(ClientGameTestContext ctx, String label) {
		String display = ctx.computeOnClient(mc -> KeyPressesManager.display());
		LOGGER.info("[key_presses] {}: '{}'", label, display);
	}

	private static void configScreen(ClientGameTestContext ctx) {
		ctx.runOnClient(mc -> {
			FeatureListState.setFilter("");
			if (FeatureListState.isExpanded(FeatureToggle.SCULK_SENSOR_VISUALIZE)) {
				FeatureListState.toggleExpanded(FeatureToggle.SCULK_SENSOR_VISUALIZE);
			}
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(5);
		shot(ctx, "config_screen_features");

		for (LucidityGuiTab module : LucidityGuiTab.values()) {
			if (module == LucidityGuiTab.FEATURES) {
				continue;
			}
			clickGui(ctx, screen -> screen.sidebar().centerOf(module));
			clickGui(ctx, screen -> screen.sidebar().centerOf(FeatureCategory.BLOCKS));
			LOGGER.info("[config] {} -> features: tab={} filter='{}' current={} features={}", module,
				ctx.computeOnClient(mc -> LucidityGuiConfigs.tab), ctx.computeOnClient(mc -> FeatureListState.filter()),
				ctx.computeOnClient(mc -> configScreenOf(mc).featureList() == null ? null : configScreenOf(mc).featureList().currentCategory()),
				ctx.computeOnClient(mc -> configScreenOf(mc).featureList() == null ? -1 : configScreenOf(mc).featureList().visibleFeatureCount()));
		}
		shot(ctx, "config_screen_back_from_module");

		String selectiveKeys = ctx.computeOnClient(mc -> ModConfigs.OPEN_CONFIG_GUI.getKeybind().getStringValue());
		ctx.runOnClient(mc -> {
			ModConfigs.OPEN_CONFIG_GUI.getKeybind().setValueFromString(LucidityConfigs.Generic.OPEN_CONFIG_GUI.getKeybind().getStringValue());
			fi.dy.masa.malilib.event.InputEventHandler.getKeybindManager().updateUsedKeys();
		});
		clickGui(ctx, screen -> screen.sidebar().centerOf(LucidityGuiTab.EXPLOSION_VISUALIZER));
		double[] listCenter = ctx.computeOnClient(mc -> {
			double scale = (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth();
			return new double[]{(mc.getWindow().getGuiScaledWidth() * 0.6) * scale, (mc.getWindow().getGuiScaledHeight() * 0.5) * scale};
		});
		ctx.getInput().setCursorPos(listCenter[0], listCenter[1]);
		ctx.getInput().scroll(-1);
		ctx.waitTicks(2);
		int scrollBefore = ctx.computeOnClient(mc -> configScreenOf(mc).listScroll());
		ctx.runOnClient(mc -> Platform.setScreen(mc, null));
		ctx.waitTicks(3);
		ctx.runOnClient(mc -> {
			fireHotkey(ModConfigs.OPEN_CONFIG_GUI.getKeybind(), fi.dy.masa.malilib.hotkeys.KeyAction.PRESS);
			fireHotkey(LucidityConfigs.Generic.OPEN_CONFIG_GUI.getKeybind(), fi.dy.masa.malilib.hotkeys.KeyAction.RELEASE);
		});
		ctx.waitTicks(5);
		LOGGER.info("[config] reopened by hotkey: screen={} tab={} scroll {} -> {}",
			ctx.computeOnClient(mc -> String.valueOf(Platform.screen(mc) == null ? null : Platform.screen(mc).getClass().getSimpleName())),
			ctx.computeOnClient(mc -> LucidityGuiConfigs.tab), scrollBefore,
			ctx.computeOnClient(mc -> Platform.screen(mc) instanceof LucidityGuiConfigs screen ? screen.listScroll() : -1));
		shot(ctx, "config_screen_reopened");
		ctx.runOnClient(mc -> {
			ModConfigs.OPEN_CONFIG_GUI.getKeybind().setValueFromString(selectiveKeys);
			fi.dy.masa.malilib.event.InputEventHandler.getKeybindManager().updateUsedKeys();
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(2);

		for (String filter : List.of("trajectory", "zzzz")) {
			ctx.runOnClient(mc -> {
				FeatureListState.setFilter(filter);
				LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
				Platform.setScreen(mc, new LucidityGuiConfigs());
			});
			ctx.waitTicks(2);
			for (FeatureCategory category : List.of(FeatureCategory.ENTITIES, FeatureCategory.REDSTONE)) {
				clickGui(ctx, screen -> screen.sidebar().centerOf(LucidityGuiTab.EXPLOSION_VISUALIZER));
				clickGui(ctx, screen -> screen.sidebar().centerOf(category));
				LOGGER.info("[config] filter '{}' module -> {}: filter now '{}' features={}", filter, category,
					ctx.computeOnClient(mc -> FeatureListState.filter()),
					ctx.computeOnClient(mc -> configScreenOf(mc).featureList() == null ? -1 : configScreenOf(mc).featureList().visibleFeatureCount()));
			}
		}
		ctx.runOnClient(mc -> {
			FeatureListState.setFilter("");
			LucidityGuiConfigs.tab = LucidityGuiTab.OTHER;
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(2);
		clickGui(ctx, screen -> new int[]{screen.sidebar().getX() + screen.sidebar().getWidth() / 2, screen.sidebar().getY() + 4 + ConfigSidebar.SEARCH_HEIGHT / 2});
		ctx.getInput().typeChars("yaw");
		ctx.waitTicks(2);
		LOGGER.info("[config] typed on module page: tab={} filter='{}' features={}", ctx.computeOnClient(mc -> LucidityGuiConfigs.tab),
			ctx.computeOnClient(mc -> FeatureListState.filter()),
			ctx.computeOnClient(mc -> configScreenOf(mc).featureList() == null ? -1 : configScreenOf(mc).featureList().visibleFeatureCount()));
		ctx.runOnClient(mc -> {
			FeatureListState.setFilter("");
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(2);

		clickGui(ctx, screen -> screen.sidebar().centerOf(FeatureCategory.REDSTONE));
		LOGGER.info("[config] after category click: current={}", (Object) ctx.computeOnClient(mc -> configScreenOf(mc).featureList().currentCategory()));
		shot(ctx, "config_screen_category");

		clickGui(ctx, screen -> screen.featureList().settingsButtonCenter(FeatureToggle.SCULK_SENSOR_VISUALIZE));
		LOGGER.info("[config] sculk sensor expanded={}", (Object) ctx.computeOnClient(mc -> FeatureListState.isExpanded(FeatureToggle.SCULK_SENSOR_VISUALIZE)));
		shot(ctx, "config_screen_expanded");

		clickGui(ctx, screen -> new int[]{screen.sidebar().getX() + screen.sidebar().getWidth() / 2, screen.sidebar().getY() + 4 + ConfigSidebar.SEARCH_HEIGHT / 2});
		ctx.getInput().typeChars("trajectory");
		ctx.waitTicks(3);
		LOGGER.info("[config] search '{}' shows {} features", ctx.computeOnClient(mc -> FeatureListState.filter()),
			ctx.computeOnClient(mc -> configScreenOf(mc).featureList().visibleFeatureCount()));
		shot(ctx, "config_screen_search");

		clickGui(ctx, screen -> screen.sidebar().centerOf(LucidityGuiTab.IMAGE_RENDERING));
		shot(ctx, "config_screen_image");
		clickGui(ctx, screen -> screen.sidebar().centerOf(LucidityGuiTab.SHADER_BYPASS));
		shot(ctx, "config_screen_shader_bypass");
		clickGui(ctx, screen -> screen.sidebar().centerOf(LucidityGuiTab.IMAGE_RENDERING));
		ctx.getInput().resizeWindow(1920, 924);
		ctx.runOnClient(mc -> {
			mc.options.guiScale().set(4);
			mc.resizeGui();
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(5);
		shot(ctx, "config_screen_image_480");
		ctx.getInput().resizeWindow(854, 480);
		ctx.runOnClient(mc -> LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES);

		ctx.runOnClient(mc -> {
			FeatureListState.setFilter("");
			FeatureListState.toggleExpanded(FeatureToggle.TRAJECTORY);
			mc.options.guiScale().set(1);
			mc.resizeGui();
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(5);
		shot(ctx, "config_screen_wide");
		ctx.runOnClient(mc -> {
			FeatureListState.toggleExpanded(FeatureToggle.TRAJECTORY);
			mc.options.guiScale().set(0);
			mc.resizeGui();
			LucidityConfigs.Other.YACL_STYLE.setBooleanValue(true);
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(5);
		shot(ctx, "config_screen_yacl");
		clickGui(ctx, screen -> screen.sidebar().centerOf(LucidityGuiTab.SELECTIVE_RENDERING));
		LOGGER.info("[config] module click: tab={}", (Object) ctx.computeOnClient(mc -> LucidityGuiConfigs.tab));
		shot(ctx, "config_screen_yacl_module");

		ctx.runOnClient(mc -> {
			LucidityConfigs.Other.YACL_STYLE.setBooleanValue(false);
			FeatureListState.toggleExpanded(FeatureToggle.SCULK_SENSOR_VISUALIZE);
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
			Platform.setScreen(mc, null);
		});
		ctx.waitTicks(2);
	}

	private static void configAll(ClientGameTestContext ctx) {
		ctx.runOnClient(mc -> {
			TestModConfigs.register();
			TestModConfigs.TOGGLE.setBooleanValue(false);
			TestModConfigs.saves = 0;
			FeatureListState.setFilter("");
			LucidityGuiConfigs.tab = LucidityGuiTab.FEATURES;
			Platform.setScreen(mc, new LucidityGuiConfigs());
		});
		ctx.waitTicks(5);
		shot(ctx, "config_all_lucidity");

		clickGui(ctx, screen -> dropDownCenter(screen, -1));
		shot(ctx, "config_all_dropdown");
		clickGui(ctx, screen -> dropDownCenter(screen, dropDownIndex(screen, MalilibMods.ALL_ID)));
		ctx.waitTicks(3);
		LOGGER.info("[config_all] after dropdown: screen={}", (Object) ctx.computeOnClient(mc -> Platform.screen(mc).getClass().getSimpleName()));
		ctx.runOnClient(mc -> {
			for (MalilibMods.Mod mod : allScreenOf(mc).mods().mods()) {
				LOGGER.info("[config_all] mod {} ({}): features={} categories={}", mod.name(), mod.id(), mod.features().size(),
					mod.categories().stream().map(category -> category.label() + "=" + category.configs().size()).toList());
			}
		});
		shot(ctx, "config_all");

		clickGui(ctx, screen -> screen.sidebar().centerOf(testCategory(screen, "Visuals")));
		LOGGER.info("[config_all] after category click: current={}", (Object) ctx.computeOnClient(mc ->
			configScreenOf(mc).featureList().currentCategory() instanceof MalilibMods.Category category ? category.mod().id() + "/" + category.label() : null));
		shot(ctx, "config_all_category");

		clickGui(ctx, screen -> screen.featureList().configButtonCenter(TestModConfigs.TOGGLE));
		LOGGER.info("[config_all] clicked toggle: value={} saves={}", ctx.computeOnClient(mc -> TestModConfigs.TOGGLE.getBooleanValue()),
			ctx.computeOnClient(mc -> TestModConfigs.saves));
		shot(ctx, "config_all_modified");

		ctx.runOnClient(mc -> Platform.setScreen(mc, null));
		ctx.waitTicks(2);
		LOGGER.info("[config_all] closed: value={} saves={} savedValue={}", ctx.computeOnClient(mc -> TestModConfigs.TOGGLE.getBooleanValue()),
			ctx.computeOnClient(mc -> TestModConfigs.saves), ctx.computeOnClient(mc -> TestModConfigs.savedToggle));

		realModSave(ctx, "tweakeroo");

		ctx.runOnClient(mc -> Platform.setScreen(mc, new AllModsGuiConfigs()));
		ctx.waitTicks(3);
		clickGui(ctx, screen -> new int[]{screen.sidebar().getX() + screen.sidebar().getWidth() / 2, screen.sidebar().getY() + 4 + ConfigSidebar.SEARCH_HEIGHT / 2});
		ctx.getInput().typeChars("color");
		ctx.waitTicks(3);
		LOGGER.info("[config_all] search '{}': mods={} sections={} features={} settings={}", ctx.computeOnClient(mc -> FeatureListState.filter()),
			ctx.computeOnClient(mc -> configScreenOf(mc).featureList().visibleRows(FeatureListEntry.Kind.MOD)),
			ctx.computeOnClient(mc -> configScreenOf(mc).featureList().visibleRows(FeatureListEntry.Kind.SECTION)),
			ctx.computeOnClient(mc -> configScreenOf(mc).featureList().visibleRows(FeatureListEntry.Kind.FEATURE)),
			ctx.computeOnClient(mc -> configScreenOf(mc).featureList().visibleRows(FeatureListEntry.Kind.SETTING)));
		shot(ctx, "config_all_search");

		ctx.runOnClient(mc -> {
			FeatureListState.setFilter("");
			Platform.setScreen(mc, new AllModsGuiConfigs());
		});
		ctx.waitTicks(3);
		ctx.getInput().resizeWindow(1920, 1080);
		ctx.runOnClient(mc -> {
			mc.options.guiScale().set(2);
			mc.resizeGui();
			Platform.setScreen(mc, new AllModsGuiConfigs());
		});
		ctx.waitTicks(5);
		shot(ctx, "config_all_wide");
		ctx.getInput().resizeWindow(854, 480);
		ctx.runOnClient(mc -> {
			mc.options.guiScale().set(0);
			mc.resizeGui();
			Platform.setScreen(mc, new AllModsGuiConfigs());
		});
		ctx.waitTicks(3);

		clickGui(ctx, screen -> screen.sidebar().centerOf(testCategory(screen, "General")));
		clickGui(ctx, screen -> screen.featureList().openScreenButtonCenter(testCategory(screen, "General").mod()));
		LOGGER.info("[config_all] open screen: screen={}", (Object) ctx.computeOnClient(mc -> Platform.screen(mc).getClass().getSimpleName()));
		ctx.runOnClient(mc -> {
			TestModConfigs.TOGGLE.setBooleanValue(false);
			Platform.setScreen(mc, null);
		});
		ctx.waitTicks(2);
	}

	private static void realModSave(ClientGameTestContext ctx, String modId) {
		ctx.runOnClient(mc -> Platform.setScreen(mc, new AllModsGuiConfigs()));
		ctx.waitTicks(3);
		MalilibMods.Category[] target = new MalilibMods.Category[1];
		fi.dy.masa.malilib.config.IConfigBoolean config = ctx.computeOnClient(mc -> {
			for (MalilibMods.Mod mod : allScreenOf(mc).mods().mods()) {
				if (!mod.id().equals(modId)) {
					continue;
				}
				for (MalilibMods.Category category : mod.categories()) {
					for (fi.dy.masa.malilib.config.IConfigBase candidate : category.configs()) {
						if (candidate instanceof fi.dy.masa.malilib.config.IConfigBoolean bool && !(candidate instanceof fi.dy.masa.malilib.hotkeys.IHotkey)) {
							target[0] = category;
							return bool;
						}
					}
				}
			}
			return null;
		});
		if (config == null) {
			LOGGER.info("[config_all] {} not loaded, skipping the real mod save", modId);
			ctx.runOnClient(mc -> Platform.setScreen(mc, null));
			return;
		}
		java.nio.file.Path file = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve(modId + ".json");
		boolean before = ctx.computeOnClient(mc -> config.getBooleanValue());
		clickGui(ctx, screen -> screen.sidebar().centerOf(target[0]));
		clickGui(ctx, screen -> screen.featureList().configButtonCenter((fi.dy.masa.malilib.config.IConfigBase) config));
		ctx.runOnClient(mc -> Platform.setScreen(mc, null));
		ctx.waitTicks(2);
		String name = ((fi.dy.masa.malilib.config.IConfigBase) config).getName();
		LOGGER.info("[config_all] {} {}/{}: {} -> {}, file says {}", modId, target[0].label(), name, before,
			ctx.computeOnClient(mc -> config.getBooleanValue()), fileValue(file, name));
		ctx.runOnClient(mc -> {
			config.setBooleanValue(before);
			fi.dy.masa.malilib.config.ConfigManager.getInstance().onConfigsChanged(modId);
		});
		LOGGER.info("[config_all] {} restored, file says {}", modId, fileValue(file, name));
	}

	private static String fileValue(java.nio.file.Path file, String name) {
		try {
			java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\"" + java.util.regex.Pattern.quote(name) + "\"\\s*:\\s*([^,}\\s]+)")
				.matcher(java.nio.file.Files.readString(file));
			return matcher.find() ? matcher.group(1) : "missing";
		} catch (java.io.IOException e) {
			return e.toString();
		}
	}

	private static AllModsGuiConfigs allScreenOf(net.minecraft.client.Minecraft mc) {
		return (AllModsGuiConfigs) Platform.screen(mc);
	}

	private static MalilibMods.Category testCategory(LucidityGuiConfigs screen, String label) {
		return ((AllModsGuiConfigs) screen).mods().mods().stream().filter(mod -> mod.id().equals(TestModConfigs.MOD_ID))
			.flatMap(mod -> mod.categories().stream()).filter(category -> category.label().equals(label)).findFirst().orElseThrow();
	}

	private static fi.dy.masa.malilib.gui.widgets.WidgetDropDownList<?> dropDown(LucidityGuiConfigs screen) {
		try {
			java.lang.reflect.Field field = fi.dy.masa.malilib.gui.GuiConfigsBase.class.getDeclaredField("modSwitchWidget");
			field.setAccessible(true);
			return (fi.dy.masa.malilib.gui.widgets.WidgetDropDownList<?>) field.get(screen);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static int dropDownIndex(LucidityGuiConfigs screen, String modId) {
		List<fi.dy.masa.malilib.util.data.ModInfo> mods = fi.dy.masa.malilib.registry.Registry.CONFIG_SCREEN.getAllModsWithConfigScreens();
		LOGGER.info("[config_all] dropdown entries: {}", (Object) mods.stream().map(fi.dy.masa.malilib.util.data.ModInfo::modName).toList());
		for (int i = 0; i < mods.size(); i++) {
			if (mods.get(i).modId().equals(modId)) {
				return i;
			}
		}
		throw new IllegalStateException(modId + " is not in the dropdown");
	}

	private static int[] dropDownCenter(LucidityGuiConfigs screen, int index) {
		fi.dy.masa.malilib.gui.widgets.WidgetDropDownList<?> widget = dropDown(screen);
		int row = widget.getHeight();
		return new int[]{widget.getX() + (widget.getWidth() - 10) / 2, widget.getY() + row / 2 + (index + 1) * row};
	}

	private static final class TestModConfigs implements fi.dy.masa.malilib.config.IConfigHandler {
		static final String MOD_ID = "lucidity_test_mod";
		static final fi.dy.masa.malilib.config.options.ConfigBoolean TOGGLE = new fi.dy.masa.malilib.config.options.ConfigBoolean("testModToggle", false, "Test toggle");
		static final fi.dy.masa.malilib.config.options.ConfigInteger NUMBER = new fi.dy.masa.malilib.config.options.ConfigInteger("testModNumber", 5, 0, 10, "Test number");
		static final fi.dy.masa.malilib.config.options.ConfigColor COLOR = new fi.dy.masa.malilib.config.options.ConfigColor("testModColor", "#FF00FF00", "Test color");
		static final fi.dy.masa.malilib.config.options.ConfigHotkey HOTKEY = new fi.dy.masa.malilib.config.options.ConfigHotkey("testModHotkey", "", "Test hotkey");
		static final fi.dy.masa.malilib.config.options.ConfigStringList LIST = new fi.dy.masa.malilib.config.options.ConfigStringList("testModList",
			com.google.common.collect.ImmutableList.of("a", "b"), "Test list");
		static int saves;
		static boolean savedToggle;
		private static boolean registered;

		static void register() {
			if (!registered) {
				registered = true;
				fi.dy.masa.malilib.config.ConfigManager.getInstance().registerConfigHandler(MOD_ID, new TestModConfigs());
				fi.dy.masa.malilib.registry.Registry.CONFIG_SCREEN.registerConfigScreenFactory(
					new fi.dy.masa.malilib.util.data.ModInfo(MOD_ID, "Test Mod", TestModGui::new));
			}
		}

		@Override
		public void load() {
		}

		@Override
		public void save() {
			saves++;
			savedToggle = TOGGLE.getBooleanValue();
			LOGGER.info("[config_all] test mod saved: toggle={} number={}", TOGGLE.getBooleanValue(), NUMBER.getIntegerValue());
		}
	}

	public static final class TestModGui extends fi.dy.masa.malilib.gui.GuiConfigsBase {
		enum Tab { ALL, GENERAL, VISUALS }

		static Tab tab = Tab.GENERAL;

		public TestModGui() {
			super(10, 50, TestModConfigs.MOD_ID, null, "Test Mod");
		}

		@Override
		public List<ConfigOptionWrapper> getConfigs() {
			List<fi.dy.masa.malilib.config.IConfigBase> general = List.of(TestModConfigs.NUMBER, TestModConfigs.HOTKEY, TestModConfigs.LIST);
			List<fi.dy.masa.malilib.config.IConfigBase> visuals = List.of(TestModConfigs.TOGGLE, TestModConfigs.COLOR);
			return switch (tab) {
				case ALL -> ConfigOptionWrapper.createFor(java.util.stream.Stream.concat(general.stream(), visuals.stream()).toList());
				case GENERAL -> ConfigOptionWrapper.createFor(general);
				case VISUALS -> ConfigOptionWrapper.createFor(visuals);
			};
		}
	}

	private static void fireHotkey(fi.dy.masa.malilib.hotkeys.IKeybind keybind, fi.dy.masa.malilib.hotkeys.KeyAction action) {
		try {
			java.lang.reflect.Field field = fi.dy.masa.malilib.hotkeys.KeybindMulti.class.getDeclaredField("callback");
			field.setAccessible(true);
			((fi.dy.masa.malilib.hotkeys.IHotkeyCallback) field.get(keybind)).onKeyAction(action, keybind);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static LucidityGuiConfigs configScreenOf(net.minecraft.client.Minecraft mc) {
		return (LucidityGuiConfigs) Platform.screen(mc);
	}

	private static void clickGui(ClientGameTestContext ctx, java.util.function.Function<LucidityGuiConfigs, int[]> target) {
		hoverGui(ctx, target);
		ctx.getInput().pressMouse(0);
		ctx.waitTicks(3);
	}

	private static void hoverGui(ClientGameTestContext ctx, java.util.function.Function<LucidityGuiConfigs, int[]> target) {
		double[] pos = ctx.computeOnClient(mc -> {
			int[] gui = target.apply(configScreenOf(mc));
			if (gui == null) {
				throw new IllegalStateException("click target not on screen");
			}
			double scaleX = (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth();
			double scaleY = (double) mc.getWindow().getScreenHeight() / mc.getWindow().getGuiScaledHeight();
			return new double[]{(gui[0] + 0.5) * scaleX, (gui[1] + 0.5) * scaleY};
		});
		ctx.getInput().setCursorPos(pos[0], pos[1]);
	}

	private static void advancedTooltip(ClientGameTestContext ctx) {
		ctx.runOnClient(mc -> {
			List<net.minecraft.world.item.Item> items = List.of(net.minecraft.world.item.Items.STONE, net.minecraft.world.item.Items.OBSIDIAN,
				net.minecraft.world.item.Items.GLOWSTONE, net.minecraft.world.item.Items.ICE, net.minecraft.world.item.Items.SOUL_SAND,
				net.minecraft.world.item.Items.SHORT_GRASS, net.minecraft.world.item.Items.DIAMOND);
			for (var item : items) {
				int off = tooltipOf(mc, item).size();
				setToggle(FeatureToggle.ADVANCED_ADVANCED_TOOLTIP, true);
				List<String> on = tooltipOf(mc, item);
				setToggle(FeatureToggle.ADVANCED_ADVANCED_TOOLTIP, false);
				LOGGER.info("[tooltip] {}: off={} on={} added={}", item, off, on.size(), on.size() - off);
				for (String line : on.subList(off, on.size())) {
					LOGGER.info("[tooltip] {}   | {}", item, line);
				}
			}

			LucidityConfigs.Generic.BLOCK_TOOLTIP_ATTRIBUTES.setStrings(List.of("hardness", "unknownAttribute"));
			setToggle(FeatureToggle.ADVANCED_ADVANCED_TOOLTIP, true);
			LOGGER.info("[tooltip] filtered stone: {}", tooltipOf(mc, net.minecraft.world.item.Items.STONE));
			setToggle(FeatureToggle.ADVANCED_ADVANCED_TOOLTIP, false);
			LucidityConfigs.Generic.BLOCK_TOOLTIP_ATTRIBUTES.resetToDefault();
		});
	}

	private static List<String> tooltipOf(net.minecraft.client.Minecraft mc, net.minecraft.world.item.Item item) {
		return new net.minecraft.world.item.ItemStack(item)
			.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL)
			.stream().map(net.minecraft.network.chat.Component::getString).toList();
	}

	private static int sendHeartTrail(net.minecraft.client.Minecraft mc, BlockPos heart) {
		net.minecraft.world.phys.Vec3 target = net.minecraft.world.phys.Vec3.atCenterOf(heart);
		mc.getConnection().handleParticleEvent(new net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket(
			new net.minecraft.core.particles.TrailParticleOption(target, 6250335, 20), false, false,
			target.x, target.y + 3, target.z, 0, 0, 0, 0, 1));
		int count = 0;
		for (var manager : ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers.managers) {
			for (var map : List.of(manager.batchShapeGroup.normalShapeMap, manager.batchShapeGroup.seeThroughShapeMap)) {
				for (var id : map.keySet()) {
					if (id.getPath().startsWith("creaking_heart_pos_")) {
						count++;
					}
				}
			}
		}
		return count;
	}

	private static void commandHelper(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 11000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 4, Y - 1, -4, x + 12, Y - 1, 8, "stone"));
		look(ctx, server, x + 4, Y + 6, -8, 0, 30);
		settle(ctx);
		ctx.runOnClient(mc -> setToggle(FeatureToggle.COMMAND_HELPER, true));

		chat(ctx, "/fill " + x + " " + Y + " 0 " + (x + 3) + " " + (Y + 2) + " 4 minecraft:stone");
		logCommandHelper(ctx, "fill_absolute expect 1 area " + x + "," + Y + ",0 -> " + (x + 3) + "," + (Y + 2) + ",4, 4 shapes");
		shot(ctx, "command_helper_fill");

		chat(ctx, "/fill ~ ~ ~ ~2 ~-1 ~2");
		BlockPos feet = ctx.computeOnClient(mc -> mc.player.blockPosition());
		logCommandHelper(ctx, "fill_relative expect " + feet.toShortString() + " -> " + feet.offset(2, -1, 2).toShortString());

		chat(ctx, "/fill ^ ^ ^ ^ ^ ^5");
		logCommandHelper(ctx, "fill_local expect " + feet.toShortString() + " -> 5 blocks ahead along the look vector (yaw 0, pitch 30: about +4.3z, -2.5y)");

		chat(ctx, "/fill " + x + " " + Y);
		logCommandHelper(ctx, "fill_partial expect 0 areas, 0 shapes");

		chat(ctx, "/clone " + x + " " + Y + " 0 " + (x + 3) + " " + (Y + 2) + " 4 " + (x + 6) + " " + Y + " 0");
		logCommandHelper(ctx, "clone expect 2 areas, second " + (x + 6) + "," + Y + ",0 -> " + (x + 9) + "," + (Y + 2) + ",4, 8 shapes");
		shot(ctx, "command_helper_clone");

		chat(ctx, "/clone from minecraft:the_nether " + x + " " + Y + " 0 " + (x + 3) + " " + (Y + 2) + " 4 to minecraft:overworld " + (x + 6) + " " + Y + " 0");
		logCommandHelper(ctx, "clone_cross_dimension expect 1 area (destination only), 4 shapes");

		String before = ctx.computeOnClient(mc -> mc.particleEngine.countParticles());
		chat(ctx, "/particle minecraft:flame " + (x + 4) + " " + (Y + 2) + " 2 0.5 0.5 0.5 0 20");
		String after = ctx.computeOnClient(mc -> mc.particleEngine.countParticles());
		logCommandHelper(ctx, "particle expect 0 areas, 0 shapes, particles " + before + " -> " + after + " (should grow by ~60)");
		shot(ctx, "command_helper_particle");

		chat(ctx, "/fill " + x + " " + Y + " 0 " + (x + 3) + " " + (Y + 2) + " 4 minecraft:stone");
		ctx.runOnClient(mc -> Platform.setScreen(mc, null));
		ctx.waitTicks(3);
		logCommandHelper(ctx, "chat_closed expect 0 areas, 0 shapes");

		chat(ctx, "/fill " + x + " " + Y + " 0 " + (x + 3) + " " + (Y + 2) + " 4 minecraft:stone");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.COMMAND_HELPER, false));
		ctx.waitTicks(3);
		logCommandHelper(ctx, "toggle_off expect 0 areas, 0 shapes");
		ctx.runOnClient(mc -> Platform.setScreen(mc, null));
	}

	private static void chat(ClientGameTestContext ctx, String text) {
		ctx.runOnClient(mc -> Platform.setScreen(mc, new net.minecraft.client.gui.screens.ChatScreen(text, false)));
		ctx.waitTicks(3);
	}

	private static void logCommandHelper(ClientGameTestContext ctx, String label) {
		ctx.runOnClient(mc -> {
			int shapes = 0;
			for (var manager : ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers.managers) {
				for (var map : List.of(manager.batchShapeGroup.normalShapeMap, manager.batchShapeGroup.seeThroughShapeMap)) {
					for (var id : map.keySet()) {
						if (id.getPath().startsWith(CommandHelperManager.SHAPE_PREFIX)) {
							shapes++;
						}
					}
				}
			}
			StringBuilder areas = new StringBuilder();
			for (CommandHelperManager.Area area : CommandHelperManager.shown()) {
				areas.append(' ').append(area.first().toShortString()).append(" -> ").append(area.second().toShortString());
			}
			LOGGER.info("[command_helper] {}: areas={}{} shapes={}", label, CommandHelperManager.shown().size(), areas, shapes);
		});
	}

	private static void technicalBlock(ClientGameTestContext ctx, TestSingleplayerContext sp, int x, String item, FeatureToggle toggle) {
		BlockPos origin = buildTechnicalCube(ctx, sp, x, item);
		TestServerContext server = sp.getServer();
		String prefix = "better_" + item + "_";
		java.nio.file.Path off = shot(ctx, prefix + "off");
		Object meshOff = sectionMesh(ctx, origin);
		try {
			ctx.runOnClient(mc -> setToggle(toggle, true));
			settle(ctx);
			java.nio.file.Path hidden = shot(ctx, prefix + "on_hidden");
			Object mesh = sectionMesh(ctx, origin);
			checkMesh("turning the toggle on", meshOff, mesh, false);
			check(changedPixels(off, hidden) == 0, "hidden faces draw nothing");

			holdItem(server, "bedrock");
			ctx.waitTicks(10);
			check(changedPixels(hidden, shot(ctx, prefix + "held_other")) == 0, "another item keeps it hidden");

			holdItem(server, item);
			ctx.waitTicks(10);
			java.nio.file.Path held = shot(ctx, prefix + "held");
			check(changedPixels(hidden, held) > 0, "main hand item shows it");
			checkMesh("main hand", mesh, sectionMesh(ctx, origin), true);
			ctx.waitTicks(3);
			check(changedPixels(held, shot(ctx, prefix + "held_later")) > 0, "the sprite keeps animating");

			holdItem(server, "air");
			ctx.waitTicks(10);
			check(changedPixels(hidden, shot(ctx, prefix + "dropped")) == 0, "dropping the item hides it again");
			checkMesh("drop", mesh, sectionMesh(ctx, origin), true);

			server.runCommand("item replace entity @p weapon.offhand with " + item);
			ctx.waitTicks(10);
			check(changedPixels(hidden, shot(ctx, prefix + "off_hand")) > 0, "off hand item shows it");

			ctx.runOnClient(mc -> setToggle(toggle, false));
			settle(ctx);
			check(changedPixels(off, shot(ctx, prefix + "off_hand_toggle_off")) == 0, "off hand item does nothing with the toggle off");
		} finally {
			ctx.runOnClient(mc -> setToggle(toggle, false));
			server.runCommand("item replace entity @p weapon.offhand with air");
			holdItem(server, "air");
		}
	}

	private static void betterStructureVoid(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		technicalBlock(ctx, sp, 8200, "structure_void", FeatureToggle.BETTER_STRUCTURE_VOID);
		TestServerContext server = sp.getServer();
		BlockPos pos = new BlockPos(8200, Y, 0);
		try {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.BETTER_STRUCTURE_VOID, true));
			settle(ctx);
			check(voidOutlineSize(ctx, pos) < 1, "outline stays small without the item");
			holdItem(server, "structure_void");
			ctx.waitTicks(10);
			check(voidOutlineSize(ctx, pos) == 1, "outline is a full cube while holding the item");
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.BETTER_STRUCTURE_VOID, false));
			holdItem(server, "air");
		}
	}

	private static void betterForce(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		BlockPos origin = buildTechnicalCube(ctx, sp, 8600, "barrier");
		TestServerContext server = sp.getServer();
		server.runCommand(fill(origin.getX() - 5, Y, 0, origin.getX() - 2, Y + 3, 3, "structure_void"));
		server.runCommand(fill(origin.getX() + 5, Y, 0, origin.getX() + 8, Y + 3, 3, "light"));
		settle(ctx);
		java.nio.file.Path off = shot(ctx, "better_force_off");
		try {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.FORCE_RENDER_TECHNICAL_BLOCKS, true));
			settle(ctx);
			check(changedPixels(off, shot(ctx, "better_force_on")) > 0, "force shows blocks with an empty hand");
			ctx.runOnClient(mc -> setToggle(FeatureToggle.FORCE_RENDER_TECHNICAL_BLOCKS, false));
			settle(ctx);
			check(changedPixels(off, shot(ctx, "better_force_off_again")) == 0, "turning force off hides them again");
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.FORCE_RENDER_TECHNICAL_BLOCKS, false));
		}
	}

	private static void barrierMarkerParticles(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		server.runCommand("gamemode creative @p");
		ctx.waitTicks(5);
		try {
			holdItem(server, "barrier");
			ctx.waitTicks(5);
			check("minecraft:barrier".equals(markerTarget(ctx)), "feature off keeps vanilla barrier markers");

			ctx.runOnClient(mc -> setToggle(FeatureToggle.BETTER_BARRIER, true));
			ctx.waitTicks(5);
			check(markerTarget(ctx) == null, "showing the barrier turns its markers off");

			holdItem(server, "light");
			ctx.waitTicks(5);
			check("minecraft:light".equals(markerTarget(ctx)), "light keeps its markers");
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.BETTER_BARRIER, false));
			holdItem(server, "air");
			server.runCommand("gamemode spectator @p");
		}
	}

	private static BlockPos buildTechnicalCube(ClientGameTestContext ctx, TestSingleplayerContext sp, int x, String block) {
		TestServerContext server = sp.getServer();
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 8, Y - 1, -2, x + 11, Y - 1, 6, "stone"));
		server.runCommand(fill(x, Y, 0, x + 3, Y + 3, 3, block));
		holdItem(server, "air");
		look(ctx, server, x + 1.5, Y + 7, -13, 0, 25);
		settle(ctx);
		return new BlockPos(x, Y, 0);
	}

	private static void withoutVignette(ClientGameTestContext ctx, Runnable body) {
		boolean vignette = ctx.computeOnClient(mc -> mc.options.vignette().get());
		ctx.runOnClient(mc -> mc.options.vignette().set(false));
		try {
			body.run();
		} finally {
			ctx.runOnClient(mc -> mc.options.vignette().set(vignette));
		}
	}

	private static void holdItem(TestServerContext server, String item) {
		server.runCommand("item replace entity @p weapon.mainhand with " + item);
	}

	private static void check(boolean condition, String description) {
		LOGGER.info("[check] {}: {}", condition ? "ok" : "FAILED", description);
		if (!condition) {
			throw new AssertionError(description);
		}
	}

	private static void checkMesh(String label, Object before, Object after, boolean kept) {
		String description = label + (kept ? " keeps the section mesh" : " rebuilds the section mesh");
		if (before == null || after == null) {
			LOGGER.info("[check] skipped, no vanilla section mesh: {}", description);
			return;
		}
		check((before == after) == kept, description);
	}

	private static int changedPixels(java.nio.file.Path first, java.nio.file.Path second) {
		try {
			java.awt.image.BufferedImage a = javax.imageio.ImageIO.read(first.toFile());
			java.awt.image.BufferedImage b = javax.imageio.ImageIO.read(second.toFile());
			int changed = 0;
			for (int y = a.getHeight() / 4; y < a.getHeight() * 3 / 4; y++) {
				for (int x = a.getWidth() / 4; x < a.getWidth() * 3 / 4; x++) {
					int rgbA = a.getRGB(x, y);
					int rgbB = b.getRGB(x, y);
					int delta = Math.max(Math.abs((rgbA >> 16 & 255) - (rgbB >> 16 & 255)), Math.max(Math.abs((rgbA >> 8 & 255) - (rgbB >> 8 & 255)), Math.abs((rgbA & 255) - (rgbB & 255))));
					if (delta > 8) {
						changed++;
					}
				}
			}
			LOGGER.info("[diff] {} vs {}: {} pixels", first.getFileName(), second.getFileName(), changed);
			return changed;
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static double voidOutlineSize(ClientGameTestContext ctx, BlockPos pos) {
		return ctx.computeOnClient(mc -> mc.level.getBlockState(pos).getShape(mc.level, pos).bounds().getXsize());
	}

	private static String markerTarget(ClientGameTestContext ctx) {
		return ctx.computeOnClient(mc -> {
			try {
				Method target = net.minecraft.client.multiplayer.ClientLevel.class.getDeclaredMethod("getMarkerParticleTarget");
				target.setAccessible(true);
				Object block = target.invoke(mc.level);
				return block == null ? null : net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey((net.minecraft.world.level.block.Block) block).toString();
			} catch (ReflectiveOperationException e) {
				throw new RuntimeException(e);
			}
		});
	}

	private static Object sectionMesh(ClientGameTestContext ctx, BlockPos pos) {
		return ctx.computeOnClient(mc -> {
			try {
				java.lang.reflect.Field viewArea = net.minecraft.client.renderer.LevelRenderer.class.getDeclaredField("viewArea");
				viewArea.setAccessible(true);
				Method section = net.minecraft.client.renderer.ViewArea.class.getDeclaredMethod("getRenderSectionAt", BlockPos.class);
				section.setAccessible(true);
				var renderSection = (net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection) section.invoke(viewArea.get(mc.levelRenderer), pos);
				return renderSection == null ? null : renderSection.getSectionMesh();
			} catch (ReflectiveOperationException e) {
				LOGGER.warn("[mesh] reflection failed", e);
				return null;
			}
		});
	}

	private static void arrowCamera(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 7000;
		goTo(ctx, sp, x, 0);
		int y = 280;
		server.runCommand(fill(x - 8, y - 16, 30, x + 8, y + 8, 30, "stone"));
		look(ctx, server, x, y, 0, 0, 0);
		ctx.runOnClient(mc -> {
			setToggle(FeatureToggle.ARROW_CAMERA, true);
			mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
		});
		settle(ctx);
		net.minecraft.world.phys.Vec3 toWall = new net.minecraft.world.phys.Vec3(0, 0.2, 2.0);
		shot(ctx, "arrow_camera_before");

		fireProjectile(sp, false, toWall);
		ctx.waitTicks(3);
		logArrowCamera(ctx, "no sprint, expect inactive");
		ctx.waitTicks(40);

		ctx.getInput().holdKey(options -> options.keySprint);
		fireProjectile(sp, false, net.minecraft.world.phys.Vec3.ZERO);
		ctx.waitTicks(3);
		logArrowCamera(ctx, "zero velocity, expect inactive");

		fireProjectile(sp, false, toWall);
		ctx.waitTicks(3);
		logArrowCamera(ctx, "arrow flying, expect active third_person_back fov+1");
		shot(ctx, "arrow_camera_flying");
		boolean inLevel = ctx.computeOnClient(mc -> mc.level.getEntity(mc.getCameraEntity().getId()) == mc.getCameraEntity());
		LOGGER.info("[arrow_camera] camera entity registered in client level = {}", inLevel);
		ctx.waitTicks(5);
		logArrowCamera(ctx, "arrow further along, expect camera z advanced");
		shot(ctx, "arrow_camera_following");
		ctx.waitTicks(15);
		logArrowCamera(ctx, "arrow stuck in wall, expect camera holding near wall");
		shot(ctx, "arrow_camera_landed");
		ctx.waitFor(mc -> mc.options.getCameraType() == net.minecraft.client.CameraType.FIRST_PERSON, 200);
		logArrowCamera(ctx, "returning to player, expect active first_person");
		ctx.waitFor(mc -> !ArrowCameraManager.isActive(), 40);
		logArrowCamera(ctx, "arrow landed, expect restored");
		shot(ctx, "arrow_camera_restored");

		fireProjectile(sp, true, toWall);
		ctx.waitTicks(3);
		logArrowCamera(ctx, "snowball flying, expect active");
		ctx.waitFor(mc -> !ArrowCameraManager.isActive(), 200);
		logArrowCamera(ctx, "snowball gone, expect restored");

		ctx.runOnClient(mc -> {
			mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
			mc.options.fov().set(110);
		});
		fireProjectile(sp, false, new net.minecraft.world.phys.Vec3(0, 3, 0));
		ctx.waitTicks(3);
		logArrowCamera(ctx, "fov 110 front view, expect active fov 110");
		ctx.getInput().pressKey(options -> options.keyShift);
		ctx.waitTicks(2);
		logArrowCamera(ctx, "sneak pressed, expect restored third_person_front fov 110");

		ctx.getInput().releaseKey(options -> options.keySprint);
		ctx.runOnClient(mc -> {
			setToggle(FeatureToggle.ARROW_CAMERA, false);
			mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
			mc.options.fov().set(70);
		});
	}

	private static void fireProjectile(TestSingleplayerContext sp, boolean snowball, net.minecraft.world.phys.Vec3 velocity) {
		sp.getServer().runOnServer(s -> {
			net.minecraft.server.level.ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			net.minecraft.world.entity.projectile.Projectile projectile = snowball
				? new net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball(player.level(), player, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SNOWBALL))
				: new net.minecraft.world.entity.projectile.arrow.Arrow(player.level(), player, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
			projectile.setPos(player.getX(), player.getEyeY(), player.getZ() + 1);
			projectile.setDeltaMovement(velocity);
			player.level().addFreshEntity(projectile);
		});
	}

	private static void logArrowCamera(ClientGameTestContext ctx, String label) {
		ctx.runOnClient(mc -> {
			//? if >=26.2 {
			/*boolean hudHidden = mc.gui.hud.isHidden();
			*///?} else {
			boolean hudHidden = mc.options.hideGui;
			//?}
			LOGGER.info("[arrow_camera] {}: active={} cameraIsPlayer={} cameraPos={} type={} hudHidden={} fov={}",
				label, ArrowCameraManager.isActive(), mc.getCameraEntity() == mc.player, mc.getCameraEntity().position(),
				mc.options.getCameraType(), hudHidden, mc.options.fov().get());
		});
	}

	private static void trajectory(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 8000;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 40, Y, -40, x + 40, Y, 40, "stone"));
		server.runCommand("gamemode creative @p");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.TRAJECTORY, true));

		look(ctx, server, x, Y + 1, -20, 0, -5);
		settle(ctx);
		trajectoryHeld(ctx, sp, "snowball", "minecraft:snowball", Snowball.class, 0);
		trajectoryHeld(ctx, sp, "bow_full", "minecraft:bow", Arrow.class, 25);
		trajectoryHeld(ctx, sp, "bow_half", "minecraft:bow", Arrow.class, 10);
		trajectoryHeld(ctx, sp, "trident", "minecraft:trident", ThrownTrident.class, 15);
		trajectoryHeld(ctx, sp, "crossbow", "minecraft:crossbow[charged_projectiles=[{id:\"minecraft:arrow\"}]]", Arrow.class, 0);
		server.runCommand("item replace entity @p weapon.mainhand with minecraft:air");

		look(ctx, server, x + 36, Y + 14, 0, 90, 10);
		trajectoryFlying(ctx, sp, "snowball", "snowball", Snowball.class, x + 24, "0.0,0.3,1.0", "");
		trajectoryFlying(ctx, sp, "splash_potion", "splash_potion", ThrownSplashPotion.class, x + 30, "0.0,0.3,1.0", "");
		trajectoryFlying(ctx, sp, "experience_bottle", "experience_bottle", ThrownExperienceBottle.class, x - 18, "0.0,0.3,1.0", "");
		trajectoryFlying(ctx, sp, "arrow", "arrow", Arrow.class, x - 12, "0.0,0.2,2.0", "");
		trajectoryFlying(ctx, sp, "trident", "trident", ThrownTrident.class, x - 6, "0.0,0.2,2.0", "");
		trajectoryFlying(ctx, sp, "wind_charge", "wind_charge", WindCharge.class, x, "0.0,-0.3,1.0", "");
		trajectoryFlying(ctx, sp, "fireball", "fireball", LargeFireball.class, x + 6, "0.0,-0.3,1.0", "");
		trajectoryFlying(ctx, sp, "wither_skull", "wither_skull", WitherSkull.class, x + 12, "0.0,-0.3,1.0", "");
		trajectoryFlying(ctx, sp, "wither_skull_dangerous", "wither_skull", WitherSkull.class, x + 18, "0.0,-0.3,1.0", ",dangerous:1b");

		server.runCommand(fill(x + 20, Y + 1, -40, x + 40, Y + 8, 40, "water"));
		ctx.waitTicks(20);
		trajectoryFlying(ctx, sp, "arrow_water", "arrow", Arrow.class, x + 30, "0.0,-0.5,1.0", "");
		trajectoryFlying(ctx, sp, "trident_water", "trident", ThrownTrident.class, x + 26, "0.0,-0.5,1.0", "");
		trajectoryFlying(ctx, sp, "snowball_water", "snowball", Snowball.class, x + 34, "0.0,-0.5,1.0", "");
		server.runCommand(fill(x + 20, Y + 1, -40, x + 40, Y + 8, 40, "air"));

		server.runCommand("summon minecraft:zombie " + (x + 0.5) + " " + (Y + 1) + " -20 {NoAI:1b,Rotation:[0f,-25f],equipment:{mainhand:{id:\"minecraft:snowball\",count:1}}}");
		server.runCommand("summon minecraft:skeleton " + (x + 6.5) + " " + (Y + 1) + " -20 {NoAI:1b,equipment:{mainhand:{id:\"minecraft:bow\",count:1}}}");
		look(ctx, server, x + 30, Y + 10, -5, 90, 15);
		ctx.waitTicks(5);
		LOGGER.info("[trajectory] with zombie holding snowball and idle skeleton holding bow: {}", ctx.computeOnClient(RenderingGameTest::trajectoryShapeIds));
		shot(ctx, "trajectory_mob_snowball");
		server.runCommand("kill @e[type=!player]");
		ctx.waitTicks(30);
		LOGGER.info("[trajectory] after killing the mobs: {}", ctx.computeOnClient(RenderingGameTest::trajectoryShapeIds));

		server.runCommand("item replace entity @p weapon.mainhand with minecraft:snowball");
		ctx.waitTicks(3);
		LOGGER.info("[trajectory] holding snowball: {}", ctx.computeOnClient(RenderingGameTest::trajectoryShapeIds));
		ctx.runOnClient(mc -> setToggle(FeatureToggle.TRAJECTORY, false));
		ctx.waitTicks(2);
		LOGGER.info("[trajectory] toggled off: {}", ctx.computeOnClient(RenderingGameTest::trajectoryShapeIds));
		server.runCommand("item replace entity @p weapon.mainhand with minecraft:air");
		server.runCommand("gamemode spectator @p");
	}

	private static void trajectoryHeld(ClientGameTestContext ctx, TestSingleplayerContext sp, String name, String item, Class<? extends Projectile> type, int drawTicks) {
		sp.getServer().runCommand("item replace entity @p weapon.mainhand with " + item);
		ctx.waitTicks(3);
		if (drawTicks > 0) {
			ctx.getInput().holdKey(options -> options.keyUse);
			ctx.waitTicks(drawTicks);
		}
		shot(ctx, "trajectory_held_" + name);
		List<Vec3> predicted = ctx.computeOnClient(mc -> trajectoryLine(mc.player));
		if (drawTicks > 0) {
			ctx.getInput().releaseKey(options -> options.keyUse);
		} else {
			ctx.runOnClient(mc -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
		}
		trajectoryCompare(ctx, sp, "held " + name, type, predicted);
		ctx.waitTicks(3);
	}

	private static void trajectoryFlying(ClientGameTestContext ctx, TestSingleplayerContext sp, String name, String id, Class<? extends Projectile> type, int x, String motion, String nbt) {
		sp.getServer().runCommand("summon minecraft:" + id + " " + (x + 0.5) + " " + (Y + 12) + " -30.5 {Motion:[" + motion + "]" + nbt + "}");
		List<Vec3> predicted = List.of();
		for (int i = 0; i < 10 && predicted.isEmpty(); i++) {
			ctx.waitTick();
			predicted = ctx.computeOnClient(mc -> {
				for (Entity entity : mc.level.entitiesForRendering()) {
					if (type.isInstance(entity)) {
						return trajectoryLine(entity);
					}
				}
				return List.of();
			});
		}
		shot(ctx, "trajectory_flying_" + name);
		trajectoryCompare(ctx, sp, "flying " + name, type, predicted);
		ctx.waitTicks(3);
		LOGGER.info("[trajectory] after {} landed: {}", name, ctx.computeOnClient(RenderingGameTest::trajectoryShapeIds));
	}

	private static void trajectoryCompare(ClientGameTestContext ctx, TestSingleplayerContext sp, String name, Class<? extends Projectile> type, List<Vec3> predicted) {
		List<Vec3> observed = new java.util.ArrayList<>();
		for (int tick = 0; tick < 200; tick++) {
			ctx.waitTick();
			Vec3 position = sp.getServer().computeOnServer(server -> {
				for (Entity entity : server.overworld().getAllEntities()) {
					if (type.isInstance(entity)) {
						return entity.position();
					}
				}
				return null;
			});
			if (position == null) {
				if (!observed.isEmpty()) {
					break;
				}
			} else {
				if (!observed.isEmpty() && position.distanceTo(observed.getLast()) < 1.0E-3) {
					break;
				}
				observed.add(position);
			}
		}
		double maxDeviation = 0;
		for (Vec3 position : observed) {
			double nearest = Double.MAX_VALUE;
			for (int i = 0; i + 1 < predicted.size(); i++) {
				nearest = Math.min(nearest, distanceToSegment(position, predicted.get(i), predicted.get(i + 1)));
			}
			maxDeviation = Math.max(maxDeviation, nearest);
		}
		LOGGER.info("[trajectory] {}: predicted {} points, end {} | observed {} samples, end {} | max deviation {}",
			name, predicted.size(), predicted.isEmpty() ? null : predicted.getLast(), observed.size(), observed.isEmpty() ? null : observed.getLast(), maxDeviation);
		sp.getServer().runCommand("kill @e[type=!player]");
	}

	private static double distanceToSegment(Vec3 point, Vec3 a, Vec3 b) {
		Vec3 ab = b.subtract(a);
		double length = ab.lengthSqr();
		double t = length == 0 ? 0 : Math.clamp(point.subtract(a).dot(ab) / length, 0.0, 1.0);
		return point.distanceTo(a.add(ab.scale(t)));
	}

	private static List<Vec3> trajectoryLine(Entity entity) {
		String path = "trajectory_line_" + entity.getStringUUID().toLowerCase();
		for (var manager : ShapeManagers.managers) {
			for (var map : List.of(manager.batchShapeGroup.normalShapeMap, manager.batchShapeGroup.seeThroughShapeMap)) {
				for (var shape : map.entrySet()) {
					if (shape.getKey().getPath().equals(path) && shape.getValue() instanceof StripLineShape line) {
						return List.copyOf(line.getVertexes());
					}
				}
			}
		}
		return List.of();
	}

	private static List<String> trajectoryShapeIds(net.minecraft.client.Minecraft mc) {
		List<String> ids = new java.util.ArrayList<>();
		for (var manager : ShapeManagers.managers) {
			for (var map : List.of(manager.batchShapeGroup.normalShapeMap, manager.batchShapeGroup.seeThroughShapeMap)) {
				for (var id : map.keySet()) {
					if (id.getPath().startsWith("trajectory_")) {
						ids.add(id.getPath());
					}
				}
			}
		}
		return ids;
	}

	private static void addRegion(BlockPos a, BlockPos b) {
		SelectiveRenderingManager.STORE.selectedRegionId = null;
		SelectiveRenderingManager.STORE.editor.setCorner(0, a);
		SelectiveRenderingManager.STORE.editor.setCorner(1, b);
		SelectiveRenderingManager.STORE.editor.addAreaFromSelection();
		SelectiveRenderingManager.STORE.editor.clearCorners();
	}

	private static void setToggle(FeatureToggle toggle, boolean value) {
		if (toggle.getBooleanValue() != value) {
			toggle.toggleBooleanValue();
		}
	}

	private static void setFloat(ConfigFloat config, String value) {
		config.setValueFromString(value);
	}

	private static void goTo(ClientGameTestContext ctx, TestSingleplayerContext sp, int x, int z) {
		sp.getServer().runCommand("forceload add " + (x - 48) + " " + (z - 48) + " " + (x + 48) + " " + (z + 48));
		sp.getServer().runCommand("tp @p " + (x + 0.5) + " " + (Y + 10) + " " + (z + 0.5));
		int cx = x >> 4;
		int cz = z >> 4;
		ctx.waitFor(mc -> {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					if (mc.level.getChunk(cx + dx, cz + dz) instanceof EmptyLevelChunk) {
						return false;
					}
				}
			}
			return true;
		}, 600);
		waitRendered(ctx, "goto", 400);
	}

	private static void checkBuilt(TestSingleplayerContext sp, ClientGameTestContext ctx, BlockPos pos) {
		String server = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(pos).toString());
		String client = ctx.computeOnClient(mc -> mc.level.getBlockState(pos).toString());
		LOGGER.info("[built] {} server={} client={}", pos.toShortString(), server, client);
	}

	private static void look(ClientGameTestContext ctx, TestServerContext server, double x, double y, double z, float yaw, float pitch) {
		server.runCommand("time set 6000");
		server.runCommand("tp @p " + (x + 0.5) + " " + y + " " + (z + 0.5) + " " + yaw + " " + pitch);
		ctx.waitTicks(5);
	}

	private static void settle(ClientGameTestContext ctx) {
		ctx.waitTicks(5);
		waitRendered(ctx, "settle", 200);
		ctx.waitTicks(10);
	}

	private static void waitRendered(ClientGameTestContext ctx, String label, int maxTicks) {
		for (int tick = 0; tick <= maxTicks; tick++) {
			boolean[] state = ctx.computeOnClient(mc -> new boolean[]{
				((ClientLevelAccessor) mc.level).getLightUpdateQueue().isEmpty(),
				mc.levelRenderer.hasRenderedAllSections()
			});
			if (state[0] && state[1]) {
				return;
			}
			if (tick % 40 == 0 && tick > 0) {
				LOGGER.info("[wait] {} tick {}: lightQueueEmpty={} allSectionsRendered={}", label, tick, state[0], state[1]);
			}
			ctx.waitTick();
		}
		LOGGER.warn("[wait] {} gave up after {} ticks", label, maxTicks);
	}

	private static java.nio.file.Path shot(ClientGameTestContext ctx, String name) {
		java.nio.file.Path path = ctx.takeScreenshot(name);
		String center = "?";
		try {
			java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(path.toFile());
			int rgb = image.getRGB(image.getWidth() / 2, image.getHeight() / 2);
			center = String.format("#%06X", rgb & 0xFFFFFF);
		} catch (Exception e) {
			LOGGER.warn("[shot] could not read {}", path, e);
		}
		LOGGER.info("[shot] {} center={} -> {}", name, center, path.getFileName());
		return path;
	}

	private static void logState(ClientGameTestContext ctx, String label) {
		ctx.runOnClient(mc -> {
			int sections = -1;
			try {
				Class<?> terrain = Class.forName("ml.mypals.lucidity.selectiverendering.render.hiding.TerrainTranslucency");
				Method method = terrain.getDeclaredMethod("sections");
				method.setAccessible(true);
				sections = ((Map<?, ?>) method.invoke(null)).size();
			} catch (ReflectiveOperationException e) {
				LOGGER.warn("[state] reflection failed", e);
			}
			LOGGER.info("[state] {} mode={} transparency={} alpha={} capturedSections={} guiTransparency={}", label,
				SelectiveRenderingManager.getMode(), SelectiveRenderingManager.getTransparency(), SelectiveRenderingManager.config().alpha(),
				sections, ModConfigs.TRANSPARENCY.getIntegerValue());
		});
	}

	private static void logLight(ClientGameTestContext ctx, String label, BlockPos sky, BlockPos block) {
		ctx.runOnClient(mc -> {
			var level = mc.level;
			LOGGER.info("[light] {} skyProbe {} sky={} block={} | blockProbe {} sky={} block={}", label,
				sky.toShortString(), level.getBrightness(LightLayer.SKY, sky), level.getBrightness(LightLayer.BLOCK, sky),
				block.toShortString(), level.getBrightness(LightLayer.SKY, block), level.getBrightness(LightLayer.BLOCK, block));
		});
	}

	private static void logProjected(ClientGameTestContext ctx) {
		try {
			logProjectedUnchecked(ctx);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	@SuppressWarnings("unchecked")
	private static void logProjectedUnchecked(ClientGameTestContext ctx) throws ReflectiveOperationException {
		ctx.<ReflectiveOperationException>runOnClient(mc -> {
			Class<?> terrain = Class.forName("ml.mypals.lucidity.selectiverendering.render.hiding.TerrainTranslucency");
			Method projected = terrain.getDeclaredMethod("projected");
			projected.setAccessible(true);
			Map<Object, List<Object>> map = (Map<Object, List<Object>>) projected.invoke(null);
			int quads = 0;
			int translucent = 0;
			Method isTranslucent = null;
			for (List<Object> list : map.values()) {
				for (Object quad : list) {
					if (isTranslucent == null) {
						isTranslucent = quad.getClass().getMethod("translucent");
					}
					quads++;
					if ((boolean) isTranslucent.invoke(quad)) {
						translucent++;
					}
				}
			}
			LOGGER.info("[projected] keys={} quads={} translucent={} opaque={}", map.size(), quads, translucent, quads - translucent);
		});
	}

	private static String fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
		return "fill " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " minecraft:" + block;
	}

	private static String setblock(int x, int y, int z, String block) {
		return "setblock " + x + " " + y + " " + z + " minecraft:" + block;
	}

	private static void portalPreview(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 13000;
		ctx.runOnClient(mc -> setToggle(FeatureToggle.NETHER_PORTAL_PREVIEW, true));
		try {
			goTo(ctx, sp, x, 0);
			server.runCommand(fill(x - 10, Y, -10, x + 10, Y, 10, "grass_block"));
			server.runCommand(fill(x - 1, Y, 0, x + 2, Y + 4, 0, "obsidian"));
			server.runCommand(fill(x, Y + 1, 0, x + 1, Y + 3, 0, "nether_portal[axis=x] strict"));
			server.runCommand(fill(x - 5, Y + 1, -5, x - 5, Y + 5, -5, "gold_block"));
			server.runCommand(fill(x + 5, Y + 1, 4, x + 5, Y + 7, 4, "diamond_block"));
			server.runCommand(fill(x - 3, Y + 1, 3, x - 1, Y + 1, 5, "glass"));
			server.runCommand(setblock(x + 3, Y + 1, -3, "water"));
			server.runCommand("gamemode creative @p");
			look(ctx, server, x, Y + 2, -6, 0, 10);
			settle(ctx);
			shot(ctx, "portal_preview_overworld_real");

			server.runCommand("gamemode spectator @p");
			server.runCommand("tp @p " + (x + 1.0) + " " + (Y + 1) + " 0.5 0 0");
			ctx.waitTicks(10);
			server.runCommand("gamemode survival @p");
			ctx.waitFor(mc -> mc.level.dimension() == net.minecraft.world.level.Level.NETHER, 600);
			ctx.waitFor(mc -> ml.mypals.lucidity.features.portalPreview.PortalFrame.touching(mc.level, mc.player.getBoundingBox().inflate(1.0)) != null, 400);
			ctx.waitTicks(2);

			int[] portal = ctx.computeOnClient(mc -> {
				var frame = ml.mypals.lucidity.features.portalPreview.PortalFrame.touching(mc.level, mc.player.getBoundingBox().inflate(1.0));
				return frame == null ? null : new int[]{frame.min().getX(), frame.min().getY(), frame.min().getZ(), frame.axis() == net.minecraft.core.Direction.Axis.X ? 1 : 0};
			});
			LOGGER.info("[portal] nether portal {}", portal == null ? "missing" : java.util.Arrays.toString(portal));
			if (portal == null) {
				return;
			}

			boolean alongX = portal[3] == 1;
			double viewX = alongX ? portal[0] + 1.0 : portal[0] - 2.5;
			double viewZ = alongX ? portal[2] - 2.5 : portal[2] + 1.0;
			float yaw = alongX ? 0 : -90;
			server.runCommand("execute in minecraft:the_nether run " + (alongX
				? fill(portal[0] - 1, portal[1], portal[2] - 4, portal[0] + 2, portal[1] + 3, portal[2] - 1, "air")
				: fill(portal[0] - 4, portal[1], portal[2] - 1, portal[0] - 1, portal[1] + 3, portal[2] + 2, "air")));
			server.runCommand("execute in minecraft:the_nether run " + (alongX
				? fill(portal[0] - 1, portal[1] - 1, portal[2] - 3, portal[0] + 2, portal[1] - 1, portal[2] - 1, "light_blue_stained_glass")
				: fill(portal[0] - 3, portal[1] - 1, portal[2] - 1, portal[0] - 1, portal[1] - 1, portal[2] + 2, "light_blue_stained_glass")));
			String netherView = "execute in minecraft:the_nether run tp @p " + viewX + " " + (portal[1] + 0.5) + " " + viewZ + " " + yaw + " 15";
			server.runCommand(netherView);
			ctx.waitTicks(5);
			server.runCommand("gamemode creative @p");
			ctx.waitTicks(2);
			ctx.runOnClient(mc -> mc.player.getAbilities().flying = true);
			ctx.waitFor(mc -> {
				String world = ml.mypals.lucidity.features.portalPreview.PortalPreviewStorage.worldFolder(mc);
				return world != null && !ml.mypals.lucidity.features.portalPreview.PortalPreviewStorage.keys(world, "minecraft:the_nether").isEmpty()
					&& !ml.mypals.lucidity.features.portalPreview.PortalPreviewStorage.keys(world, "minecraft:overworld").isEmpty();
			}, 1200);
			ctx.waitTicks(10);
			settle(ctx);
			shot(ctx, "portal_preview_nether_real");

			sneakUse(ctx, server, netherView);
			ctx.waitTicks(40);
			shot(ctx, "portal_preview_nether_shown");

			sneakUse(ctx, server, netherView);
			ctx.waitTicks(8);
			shot(ctx, "portal_preview_nether_fading");
			ctx.waitTicks(25);
			shot(ctx, "portal_preview_nether_hidden");

			String overworldView = "execute in minecraft:overworld run tp @p " + (x + 1.0) + " " + (Y + 1) + " -2.5 0 15";
			server.runCommand(overworldView);
			ctx.waitFor(mc -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD, 600);
			ctx.runOnClient(mc -> mc.player.getAbilities().flying = true);
			ctx.waitTicks(20);
			settle(ctx);
			sneakUse(ctx, server, overworldView);
			ctx.waitTicks(40);
			shot(ctx, "portal_preview_overworld_shown");

			sneakUse(ctx, server, overworldView);
			ctx.waitTicks(8);
			shot(ctx, "portal_preview_overworld_fading");
			ctx.waitTicks(25);
			shot(ctx, "portal_preview_overworld_hidden");
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.NETHER_PORTAL_PREVIEW, false));
			server.runCommand("execute in minecraft:overworld run tp @p " + (x + 0.5) + " " + (Y + 10) + " 0.5");
			server.runCommand("gamemode spectator @p");
		}
	}

	private static void sneakUse(ClientGameTestContext ctx, TestServerContext server, String view) {
		server.runCommand(view);
		ctx.runOnClient(mc -> mc.player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO));
		ctx.waitTicks(3);
		String target = ctx.computeOnClient(mc -> mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit
			? mc.level.getBlockState(hit.getBlockPos()).toString() : String.valueOf(mc.hitResult == null ? null : mc.hitResult.getType()));
		LOGGER.info("[portal] use target {}", target);
		ctx.getInput().holdKey(options -> options.keyShift);
		ctx.waitTicks(2);
		ctx.getInput().pressKey(options -> options.keyUse);
		ctx.waitTicks(4);
		ctx.getInput().releaseKey(options -> options.keyShift);
	}

	private static void mobFollowRange(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 13000;
		goTo(ctx, sp, x + 12, 0);
		server.runCommand("difficulty normal");
		server.runCommand(fill(x, Y, -34, x + 30, Y, 6, "stone"));
		server.runCommand(fill(x + 8, Y + 1, -1, x + 8, Y + 4, 1, "stone"));
		String noAi = " {NoAI:1b,PersistenceRequired:1b}";
		server.runCommand("summon minecraft:zombie " + (x + 10.5) + " " + (Y + 1) + " 0.5" + noAi);
		server.runCommand("summon minecraft:villager " + (x + 14.5) + " " + (Y + 1) + " 0.5" + noAi);
		server.runCommand("summon minecraft:villager " + (x + 5.5) + " " + (Y + 1) + " 0.5" + noAi);
		server.runCommand("summon minecraft:villager " + (x + 10.5) + " " + (Y + 1) + " 45.5" + noAi);
		server.runCommand("summon minecraft:warden " + (x + 20.5) + " " + (Y + 1) + " -29.5" + noAi);
		server.runOnServer(s -> {
			for (net.minecraft.world.entity.Entity entity : s.overworld().getAllEntities()) {
				if (entity instanceof net.minecraft.world.entity.monster.Monster monster && entity.getX() >= x && entity.getX() <= x + 30) {
					var followRange = monster.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
					followRange.removeModifiers();
					followRange.setBaseValue(monster instanceof net.minecraft.world.entity.monster.warden.Warden ? 12 : 20);
				}
			}
		});
		look(ctx, server, x + 12, Y + 40, -14, 0, 70);
		ctx.runOnClient(mc -> {
			setToggle(FeatureToggle.MOB_CHASE_RANGE, true);
			setToggle(FeatureToggle.MOB_EYE_LINE, true);
			setToggle(FeatureToggle.WARDEN_SONIC_BOOM_RANGE, true);
		});
		settle(ctx);
		logMobFollowRange(ctx, "on");
		shot(ctx, "mob_follow_range_on");

		ctx.runOnClient(mc -> {
			for (var warden : mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.warden.Warden.class, mc.player.getBoundingBox().inflate(64))) {
				warden.handleEntityEvent((byte) 62);
			}
		});
		ctx.waitTicks(5);
		logMobFollowRange(ctx, "sonic_boom_charging");
		shot(ctx, "mob_follow_range_sonic_boom");
		ctx.waitTicks(60);
		logMobFollowRange(ctx, "sonic_boom_finished");

		server.runCommand("kill @e[type=minecraft:villager,x=" + (x + 14.5) + ",y=" + (Y + 1) + ",z=0.5,distance=..1]");
		ctx.waitTicks(30);
		logMobFollowRange(ctx, "visible_villager_killed");

		server.runCommand("kill @e[type=minecraft:zombie,x=" + (x + 10.5) + ",y=" + (Y + 1) + ",z=0.5,distance=..1]");
		ctx.waitTicks(30);
		logMobFollowRange(ctx, "zombie_killed");

		server.runCommand("tp @p " + (x + 12.5) + " " + (Y + 10) + " 200.5");
		ctx.waitTicks(10);
		logMobFollowRange(ctx, "player_far_away");

		server.runCommand("gamemode creative @p");
		server.runCommand("tp @p " + (x + 20.5) + " " + (Y + 1) + " -24.5 135 0");
		ctx.waitTicks(20);
		ctx.runOnClient(mc -> {
			var camera = ml.mypals.lucidity.selectiverendering.compat.Platform.camera(mc);
			var forward = camera.forwardVector();
			var crosshair = camera.position().add(forward.x(), forward.y(), forward.z());
			for (var manager : ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers.managers) {
				for (var entry : manager.immediateShapeGroup.seeThroughShapeMap.entrySet()) {
					if (entry.getKey().getPath().startsWith("mob_eye_line_") && entry.getValue() instanceof ml.mypals.ryansrenderingkit.shape.line.LineShape line
						&& entry.getKey().getPath().endsWith(mc.player.getStringUUID())) {
						LOGGER.info("[mob_follow_range] first_person line end={} crosshair={} distance={}", line.getEnd(false), crosshair, line.getEnd(false).distanceTo(crosshair));
					}
				}
			}
		});
		shot(ctx, "mob_follow_range_first_person");
		server.runCommand("gamemode spectator @p");

		server.runCommand("tp @p " + (x + 12.5) + " " + (Y + 40) + " -13.5");
		ctx.waitTicks(10);
		ctx.runOnClient(mc -> {
			setToggle(FeatureToggle.MOB_CHASE_RANGE, false);
			setToggle(FeatureToggle.MOB_EYE_LINE, false);
			setToggle(FeatureToggle.WARDEN_SONIC_BOOM_RANGE, false);
		});
		ctx.waitTicks(2);
		logMobFollowRange(ctx, "off");
	}

	private static void logMobFollowRange(ClientGameTestContext ctx, String label) {
		ctx.runOnClient(mc -> {
			for (var mob : mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, mc.player.getBoundingBox().inflate(64))) {
				LOGGER.info("[mob_follow_range] {} mob {} alive={} pos={} clientAttribute={} usedRange={}", label, mob.getClass().getSimpleName(), mob.isAlive(),
					mob.position(), mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE),
					ml.mypals.lucidity.features.visualizers.mobFollowRange.MobFollowRangeManager.getFollowRange(mob));
			}
			int chase = 0;
			int eyeLine = 0;
			int sonicBoom = 0;
			for (var manager : ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers.managers) {
				for (var map : List.of(manager.batchShapeGroup.normalShapeMap, manager.batchShapeGroup.seeThroughShapeMap, manager.immediateShapeGroup.seeThroughShapeMap)) {
					for (var entry : map.entrySet()) {
						String path = entry.getKey().getPath();
						if (path.startsWith("mob_chase_range_") && entry.getValue() instanceof ml.mypals.ryansrenderingkit.shape.round.LineCircleShape circle) {
							chase++;
							LOGGER.info("[mob_follow_range] {} circle radius={}", label, circle.getRadius(false));
						} else if (path.startsWith("mob_eye_line_") && entry.getValue() instanceof ml.mypals.ryansrenderingkit.shape.line.LineShape line) {
							eyeLine++;
							LOGGER.info("[mob_follow_range] {} line color={} start={} end={}", label,
								line.getBaseColor().equals(java.awt.Color.GREEN) ? "green" : line.getBaseColor().equals(java.awt.Color.RED) ? "red" : line.getBaseColor(),
								line.getStart(false), line.getEnd(false));
						} else if (path.startsWith("warden_sonic_boom_range_") && entry.getValue() instanceof ml.mypals.ryansrenderingkit.shape.cylinder.CylinderWireframeShape cylinder) {
							sonicBoom++;
							LOGGER.info("[mob_follow_range] {} sonic boom radius={} height={}", label, cylinder.getRadius(false), cylinder.getHeight(false));
						}
					}
				}
			}
			LOGGER.info("[mob_follow_range] {} shapes chase={} eyeLine={} sonicBoom={}", label, chase, eyeLine, sonicBoom);
		});
	}

	private static int undoRedoFailures;

	private static void undoRedo(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 61000;
		undoRedoFailures = 0;
		goTo(ctx, sp, x, 0);
		server.runCommand(fill(x - 12, Y - 1, -12, x + 12, Y - 1, 12, "stone"));
		server.runCommand(fill(x - 12, Y, -12, x + 12, Y + 8, 12, "air"));
		server.runCommand(fill(x - 2, Y - 1, -32, x + 2, Y - 1, -28, "stone"));
		server.runCommand("kill @e[type=!player,x=" + x + ",y=" + Y + ",z=0,distance=..40]");
		server.runCommand("gamemode creative @p");
		look(ctx, server, x, Y, -6, 0, 30);
		settle(ctx);
		setOp(ctx, server, true);
		boolean op = ctx.computeOnClient(mc -> ml.mypals.lucidity.features.undoRedo.UndoRedoManager.canUseCommands(mc));
		LOGGER.info("[undo_redo] client sees command permission: {}", op);
		ctx.runOnClient(mc -> setToggle(FeatureToggle.UNDO_REDO, true));
		try {
			undoSetblock(ctx, server, x);
			undoFill(ctx, server, x);
			undoClone(ctx, server, x);
			undoWithoutPermission(ctx, server, x);
			undoCreativePlacement(ctx, server, x);
			undoSurvivalPlacement(ctx, server, x);
			undoSpawnEgg(ctx, server, x);
			undoSummon(ctx, server, x);
			undoKill(ctx, server, x);
		} finally {
			ctx.runOnClient(mc -> setToggle(FeatureToggle.UNDO_REDO, false));
			setOp(ctx, server, false);
			server.runCommand("gamemode creative @p");
			holdItem(server, "air");
			server.runCommand("gamemode spectator @p");
		}
		check(undoRedoFailures == 0, "every undo/redo expectation holds (" + undoRedoFailures + " failed)");
	}

	private static void undoSetblock(ClientGameTestContext ctx, TestServerContext server, int x) {
		BlockPos chest = new BlockPos(x, Y, 0);
		server.runCommand(setblock(x, Y, 0, "chest[facing=north]{Items:[{Slot:0b,id:\"minecraft:diamond\",count:5}]}"));
		ctx.waitTicks(5);
		String before = serverState(server, chest);
		LOGGER.info("[undo_redo] setblock before: {} {}", before, serverNbt(server, chest));
		recorded(ctx, "setblock", () -> clientCommand(ctx, "setblock " + x + " " + Y + " 0 minecraft:stone"));
		LOGGER.info("[undo_redo] setblock after command: {} {}", serverState(server, chest), serverNbt(server, chest));
		undoStep(ctx, "setblock", true, true);
		String nbt = serverNbt(server, chest);
		LOGGER.info("[undo_redo] setblock after undo: {} {}", serverState(server, chest), nbt);
		expect(serverState(server, chest).equals(before), "setblock undo brings the chest back");
		expect(nbt.contains("minecraft:diamond") && nbt.contains("count:5"), "setblock undo restores the chest contents");
		undoStep(ctx, "setblock", false, true);
		LOGGER.info("[undo_redo] setblock after redo: {} {}", serverState(server, chest), serverNbt(server, chest));
		expect(serverState(server, chest).equals("Block{minecraft:stone}"), "setblock redo places stone again");
	}

	private static void undoFill(ClientGameTestContext ctx, TestServerContext server, int x) {
		BlockPos min = new BlockPos(x + 2, Y, 2);
		BlockPos max = new BlockPos(x + 5, Y + 2, 5);
		BlockPos barrel = new BlockPos(x + 3, Y + 1, 3);
		server.runCommand(fill(x + 2, Y, 2, x + 5, Y + 1, 5, "stone"));
		server.runCommand(setblock(x + 2, Y, 2, "oak_planks"));
		server.runCommand(setblock(x + 5, Y + 1, 5, "oak_stairs[facing=east,half=top]"));
		server.runCommand(setblock(x + 3, Y + 1, 3, "barrel{Items:[{Slot:3b,id:\"minecraft:emerald\",count:7}]}"));
		ctx.waitTicks(5);
		Map<BlockPos, String> before = serverStates(server, min, max);
		LOGGER.info("[undo_redo] fill before: {} barrel={}", summarize(before), serverNbt(server, barrel));
		recorded(ctx, "fill", () -> clientCommand(ctx, "fill ~2 ~ ~8 ~5 ~2 ~11 minecraft:glass"));
		Map<BlockPos, String> after = serverStates(server, min, max);
		LOGGER.info("[undo_redo] fill after command: {}", summarize(after));
		undoStep(ctx, "fill", true, false);
		Map<BlockPos, String> undone = serverStates(server, min, max);
		LOGGER.info("[undo_redo] fill after undo: {} barrel={}", summarize(undone), serverNbt(server, barrel));
		expect(differences(before, undone) == 0, "fill undo restores all " + before.size() + " blocks");
		expect(serverNbt(server, barrel).contains("minecraft:emerald"), "fill undo restores the barrel contents");
		undoStep(ctx, "fill", false, false);
		Map<BlockPos, String> redone = serverStates(server, min, max);
		LOGGER.info("[undo_redo] fill after redo: {}", summarize(redone));
		expect(differences(after, redone) == 0, "fill redo matches the original fill");
	}

	private static void undoClone(ClientGameTestContext ctx, TestServerContext server, int x) {
		BlockPos copiedChest = new BlockPos(x - 5, Y + 1, 8);
		server.runCommand(fill(x - 6, Y, 2, x - 4, Y + 1, 4, "bricks"));
		server.runCommand(setblock(x - 5, Y + 1, 3, "chest{Items:[{Slot:1b,id:\"minecraft:gold_ingot\",count:3}]}"));
		server.runCommand(fill(x - 6, Y, 7, x - 4, Y + 1, 9, "oak_log"));
		ctx.waitTicks(5);
		BlockPos min = new BlockPos(x - 6, Y, 7);
		BlockPos max = new BlockPos(x - 4, Y + 1, 9);
		Map<BlockPos, String> before = serverStates(server, min, max);
		LOGGER.info("[undo_redo] clone destination before: {}", summarize(before));
		recorded(ctx, "clone", () -> clientCommand(ctx, "clone " + (x - 6) + " " + Y + " 2 " + (x - 4) + " " + (Y + 1) + " 4 " + (x - 6) + " " + Y + " 7"));
		Map<BlockPos, String> after = serverStates(server, min, max);
		LOGGER.info("[undo_redo] clone destination after command: {} chest={}", summarize(after), serverNbt(server, copiedChest));
		undoStep(ctx, "clone", true, false);
		Map<BlockPos, String> undone = serverStates(server, min, max);
		LOGGER.info("[undo_redo] clone destination after undo: {} chest={}", summarize(undone), serverNbt(server, copiedChest));
		expect(differences(before, undone) == 0, "clone undo restores the destination");
		undoStep(ctx, "clone", false, false);
		Map<BlockPos, String> redone = serverStates(server, min, max);
		LOGGER.info("[undo_redo] clone destination after redo: {} chest={}", summarize(redone), serverNbt(server, copiedChest));
		expect(differences(after, redone) == 0, "clone redo copies the source again");
		expect(serverNbt(server, copiedChest).contains("minecraft:gold_ingot"), "clone redo copies the chest contents again");
	}

	private static void undoWithoutPermission(ClientGameTestContext ctx, TestServerContext server, int x) {
		BlockPos min = new BlockPos(x - 3, Y, -2);
		BlockPos max = new BlockPos(x - 2, Y + 1, -1);
		server.runCommand(setblock(x - 2, Y + 1, -1, "oak_planks"));
		ctx.waitTicks(5);
		Map<BlockPos, String> before = serverStates(server, min, max);
		recorded(ctx, "fill without permission", () -> clientCommand(ctx, "fill " + (x - 3) + " " + Y + " -2 " + (x - 2) + " " + (Y + 1) + " -1 minecraft:sandstone"));
		LOGGER.info("[undo_redo] fill without permission after command: {}", summarize(serverStates(server, min, max)));
		setOp(ctx, server, false);
		List<String> report = undoStep(ctx, "fill without permission", true, false);
		Map<BlockPos, String> undone = serverStates(server, min, max);
		LOGGER.info("[undo_redo] fill without permission after packet undo: {}", summarize(undone));
		expect(undone.get(new BlockPos(x - 3, Y, -2)).equals("Block{minecraft:air}"), "without permission the blocks that were air are broken by packets");
		expect(undone.get(new BlockPos(x - 2, Y + 1, -1)).equals("Block{minecraft:sandstone}"), "without permission a replaced block cannot be put back");
		expect(report.stream().anyMatch(line -> line.contains("only be restored with commands")), "the report says some blocks needed commands");
		setOp(ctx, server, true);
		server.runCommand(fill(x - 3, Y, -2, x - 2, Y + 1, -1, "air"));
	}

	private static void setOp(ClientGameTestContext ctx, TestServerContext server, boolean op) {
		server.runOnServer(s -> {
			var player = s.getPlayerList().getPlayers().getFirst();
			if (op) {
				s.getPlayerList().op(player.nameAndId());
			} else {
				s.getPlayerList().deop(player.nameAndId());
			}
		});
		ctx.waitTicks(5);
		LOGGER.info("[undo_redo] op={} -> client command permission {}", op,
			ctx.computeOnClient(mc -> ml.mypals.lucidity.features.undoRedo.UndoRedoManager.canUseCommands(mc)));
	}

	private static void logSurvivalState(ClientGameTestContext ctx, TestServerContext server, String label) {
		String serverSide = server.computeOnServer(s -> {
			var player = s.getPlayerList().getPlayers().getFirst();
			return player.gameMode.getGameModeForPlayer() + " instabuild=" + player.getAbilities().instabuild + " eye=" + player.getEyePosition();
		});
		String clientSide = ctx.computeOnClient(mc -> mc.gameMode.getPlayerMode() + " instabuild=" + mc.player.getAbilities().instabuild + " eye=" + mc.player.getEyePosition());
		LOGGER.info("[undo_redo] {} server player {} / client player {}", label, serverSide, clientSide);
	}

	private static void undoCreativePlacement(ClientGameTestContext ctx, TestServerContext server, int x) {
		BlockPos placed = new BlockPos(x + 1, Y, -4);
		holdItem(server, "stone");
		ctx.waitTicks(3);
		BlockHitResult hit = new BlockHitResult(new Vec3(x + 1.5, Y, -3.5), Direction.UP, placed.below(), false);
		LOGGER.info("[undo_redo] creative placement before: {}", serverState(server, placed));
		recorded(ctx, "creative placement", () -> ctx.runOnClient(mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
		LOGGER.info("[undo_redo] creative placement after place: {}", serverState(server, placed));
		undoStep(ctx, "creative placement", true, false);
		LOGGER.info("[undo_redo] creative placement after undo: {}", serverState(server, placed));
		expect(serverState(server, placed).equals("Block{minecraft:air}"), "creative placement undo removes the block");
		undoStep(ctx, "creative placement", false, false);
		LOGGER.info("[undo_redo] creative placement after redo: {}", serverState(server, placed));
		expect(serverState(server, placed).equals("Block{minecraft:stone}"), "creative placement redo puts the block back");
	}

	private static void undoSurvivalPlacement(ClientGameTestContext ctx, TestServerContext server, int x) {
		server.runCommand("gamemode survival @p");
		server.runCommand("item replace entity @p weapon.mainhand with minecraft:oak_planks 16");
		ctx.waitTicks(5);
		BlockPos near = new BlockPos(x - 1, Y, -4);
		BlockHitResult nearHit = new BlockHitResult(new Vec3(x - 0.5, Y, -3.5), Direction.UP, near.below(), false);
		recorded(ctx, "survival placement", () -> ctx.runOnClient(mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, nearHit)));
		LOGGER.info("[undo_redo] survival placement after place: {}", serverState(server, near));
		logSurvivalState(ctx, server, "survival near");
		undoStep(ctx, "survival placement", true, false);
		LOGGER.info("[undo_redo] survival placement after undo: {}", serverState(server, near));
		expect(serverState(server, near).equals("Block{minecraft:air}"), "survival placement undo mines the block by packets");
		undoStep(ctx, "survival placement", false, false);
		LOGGER.info("[undo_redo] survival placement after redo: {}", serverState(server, near));
		expect(serverState(server, near).equals("Block{minecraft:oak_planks}"), "survival placement redo places it again by packets");

		BlockPos far = new BlockPos(x - 2, Y, -4);
		BlockHitResult farHit = new BlockHitResult(new Vec3(x - 1.5, Y, -3.5), Direction.UP, far.below(), false);
		recorded(ctx, "survival placement far", () -> ctx.runOnClient(mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, farHit)));
		int undoable = ctx.computeOnClient(mc -> ml.mypals.lucidity.features.undoRedo.UndoRedoManager.undoSize());
		look(ctx, server, x, Y, -30, 0, 30);
		logSurvivalState(ctx, server, "survival far");
		List<String> report = undoStep(ctx, "survival placement far", true, false);
		LOGGER.info("[undo_redo] survival placement far after undo from 26 blocks away: {}", serverState(server, far));
		expect(serverState(server, far).equals("Block{minecraft:oak_planks}"), "the server refuses to break a block that is out of reach");
		expect(report.stream().anyMatch(line -> line.contains(far.toShortString())), "the report names the block that was out of reach");
		expect(ctx.computeOnClient(mc -> ml.mypals.lucidity.features.undoRedo.UndoRedoManager.undoSize()) == undoable, "a failed undo stays on the undo stack");
		look(ctx, server, x, Y, -6, 0, 30);
		logSurvivalState(ctx, server, "survival back in reach");
		undoStep(ctx, "survival placement far", true, false);
		LOGGER.info("[undo_redo] survival placement far after undo back in reach: {}", serverState(server, far));
		expect(serverState(server, far).equals("Block{minecraft:air}"), "the same undo works back in reach");
		server.runCommand("gamemode creative @p");
	}

	private static void undoSpawnEgg(ClientGameTestContext ctx, TestServerContext server, int x) {
		holdItem(server, "pig_spawn_egg");
		ctx.waitTicks(3);
		BlockHitResult hit = new BlockHitResult(new Vec3(x + 2.5, Y, -2.5), Direction.UP, new BlockPos(x + 2, Y - 1, -3), false);
		recorded(ctx, "spawn egg", () -> ctx.runOnClient(mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
		java.util.UUID pig = findClientEntity(ctx, "minecraft:pig");
		expect(pig != null, "the spawned pig is on the client");
		if (pig == null) return;
		LOGGER.info("[undo_redo] spawn egg after spawn: {}", serverEntity(server, pig));
		undoStep(ctx, "spawn egg", true, false);
		LOGGER.info("[undo_redo] spawn egg after undo: {} drops={}", serverEntity(server, pig), serverDrops(server, x + 2, -3));
		expect(!serverEntity(server, pig).startsWith("alive"), "spawn egg undo kills the pig");
		expect(serverDrops(server, x + 2, -3) == 0, "spawn egg undo leaves no porkchops");
		undoStep(ctx, "spawn egg", false, false);
		LOGGER.info("[undo_redo] spawn egg after redo: {}", serverEntity(server, pig));
		expect(serverEntity(server, pig).startsWith("alive"), "spawn egg redo brings the same pig back");
	}

	private static void undoSummon(ClientGameTestContext ctx, TestServerContext server, int x) {
		recorded(ctx, "summon", () -> clientCommand(ctx, "summon minecraft:cow " + (x + 4) + " " + Y + " -3"));
		java.util.UUID cow = findClientEntity(ctx, "minecraft:cow");
		expect(cow != null, "the summoned cow is on the client");
		if (cow == null) return;
		LOGGER.info("[undo_redo] summon after command: {}", serverEntity(server, cow));
		undoStep(ctx, "summon", true, false);
		LOGGER.info("[undo_redo] summon after undo: {}", serverEntity(server, cow));
		expect(!serverEntity(server, cow).startsWith("alive"), "summon undo kills the cow");
	}

	private static void undoKill(ClientGameTestContext ctx, TestServerContext server, int x) {
		server.runCommand("summon minecraft:sheep " + (x + 3) + " " + Y + " 3 {NoAI:1b,PersistenceRequired:1b,CustomName:\"Bob\",Color:4b}");
		ctx.waitTicks(10);
		java.util.UUID sheep = findClientEntity(ctx, "minecraft:sheep");
		expect(sheep != null, "the sheep to kill is on the client");
		if (sheep == null) return;
		LOGGER.info("[undo_redo] kill before: {}", serverEntity(server, sheep));
		recorded(ctx, "kill", () -> clientCommand(ctx, "kill @e[type=minecraft:sheep,distance=..30]"));
		LOGGER.info("[undo_redo] kill after command: {}", serverEntity(server, sheep));
		undoStep(ctx, "kill", true, false);
		String revived = serverEntity(server, sheep);
		LOGGER.info("[undo_redo] kill after undo: {}", revived);
		expect(revived.startsWith("alive") && revived.contains("name=Bob"), "kill undo summons the same named sheep");
		undoStep(ctx, "kill", false, false);
		LOGGER.info("[undo_redo] kill after redo: {}", serverEntity(server, sheep));
		expect(!serverEntity(server, sheep).startsWith("alive"), "kill redo kills it again");
	}

	private static void expect(boolean condition, String description) {
		LOGGER.info("[check] {}: {}", condition ? "ok" : "FAILED", description);
		if (!condition) {
			undoRedoFailures++;
		}
	}

	private static void clientCommand(ClientGameTestContext ctx, String command) {
		ctx.runOnClient(mc -> mc.player.connection.sendCommand(command));
	}

	private static boolean waitClient(ClientGameTestContext ctx, java.util.function.Predicate<net.minecraft.client.Minecraft> condition, int ticks) {
		for (int tick = 0; tick < ticks; tick++) {
			if (ctx.computeOnClient(condition::test)) return true;
			ctx.waitTicks(1);
		}
		return ctx.computeOnClient(condition::test);
	}

	private static void recorded(ClientGameTestContext ctx, String label, Runnable action) {
		int before = ctx.computeOnClient(mc -> ml.mypals.lucidity.features.undoRedo.UndoRedoManager.undoSize());
		action.run();
		expect(waitClient(ctx, mc -> ml.mypals.lucidity.features.undoRedo.UndoRedoManager.undoSize() > before, 100), label + " is recorded");
		ctx.waitTicks(5);
	}

	private static List<String> undoStep(ClientGameTestContext ctx, String label, boolean undo, boolean viaHotkey) {
		boolean started = ctx.computeOnClient(mc -> {
			if (!viaHotkey) {
				return undo ? ml.mypals.lucidity.features.undoRedo.UndoRedoManager.undo() : ml.mypals.lucidity.features.undoRedo.UndoRedoManager.redo();
			}
			fi.dy.masa.malilib.config.options.ConfigHotkey hotkey = undo ? LucidityConfigs.Generic.UNDO_REDO_UNDO : LucidityConfigs.Generic.UNDO_REDO_REDO;
			LOGGER.info("[undo_redo] firing hotkey {}", hotkey.getKeybind().getStringValue());
			fireHotkey(hotkey.getKeybind(), fi.dy.masa.malilib.hotkeys.KeyAction.PRESS);
			return ml.mypals.lucidity.features.undoRedo.UndoRedoManager.busy() || ml.mypals.lucidity.features.undoRedo.UndoRedoManager.lastReport().stream().anyMatch(line -> !line.isEmpty());
		});
		boolean finished = waitClient(ctx, mc -> !ml.mypals.lucidity.features.undoRedo.UndoRedoManager.busy(), 1200);
		ctx.waitTicks(5);
		List<String> report = ctx.computeOnClient(mc -> ml.mypals.lucidity.features.undoRedo.UndoRedoManager.lastReport());
		LOGGER.info("[undo_redo] {} {}: started={} finished={} report={}", label, undo ? "undo" : "redo", started, finished, report);
		expect(started && finished, label + " " + (undo ? "undo" : "redo") + " runs to the end");
		return report;
	}

	private static java.util.UUID findClientEntity(ClientGameTestContext ctx, String type) {
		return ctx.computeOnClient(mc -> {
			for (Entity entity : mc.level.entitiesForRendering()) {
				if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString().equals(type) && entity.isAlive()) return entity.getUUID();
			}
			return null;
		});
	}

	private static String serverState(TestServerContext server, BlockPos pos) {
		return server.computeOnServer(s -> s.overworld().getBlockState(pos).toString());
	}

	private static Map<BlockPos, String> serverStates(TestServerContext server, BlockPos min, BlockPos max) {
		return server.computeOnServer(s -> {
			Map<BlockPos, String> states = new java.util.LinkedHashMap<>();
			for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
				states.put(pos.immutable(), s.overworld().getBlockState(pos).toString());
			}
			return states;
		});
	}

	private static String serverNbt(TestServerContext server, BlockPos pos) {
		return server.computeOnServer(s -> {
			var blockEntity = s.overworld().getBlockEntity(pos);
			return blockEntity == null ? "no block entity" : blockEntity.saveWithoutMetadata(s.registryAccess()).toString();
		});
	}

	private static String serverEntity(TestServerContext server, java.util.UUID uuid) {
		return server.computeOnServer(s -> {
			Entity entity = s.overworld().getEntity(uuid);
			if (entity == null) return "absent";
			return (entity.isAlive() ? "alive " : "dead ") + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
				+ " name=" + (entity.getCustomName() == null ? "-" : entity.getCustomName().getString()) + " at " + entity.blockPosition().toShortString();
		});
	}

	private static int serverDrops(TestServerContext server, int x, int z) {
		return server.computeOnServer(s -> s.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(x - 4, Y - 1, z - 4, x + 5, Y + 4, z + 5),
			item -> item.getItem().is(net.minecraft.world.item.Items.PORKCHOP)).size());
	}

	private static String summarize(Map<BlockPos, String> states) {
		Map<String, Integer> counts = new java.util.TreeMap<>();
		states.values().forEach(state -> counts.merge(state, 1, Integer::sum));
		return counts.toString();
	}

	private static int differences(Map<BlockPos, String> expected, Map<BlockPos, String> actual) {
		int differ = 0;
		for (Map.Entry<BlockPos, String> entry : expected.entrySet()) {
			if (!entry.getValue().equals(actual.get(entry.getKey()))) {
				differ++;
				LOGGER.info("[undo_redo]   {} expected {} got {}", entry.getKey().toShortString(), entry.getValue(), actual.get(entry.getKey()));
			}
		}
		return differ;
	}

	private static void raidVisualize(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 70000;
		goTo(ctx, sp, x, 0);
		server.runCommand("forceload add " + (x - 64) + " -64 " + (x + 128) + " 64");
		server.runCommand("difficulty normal");
		server.runCommand("kill @e[type=!player,x=" + x + ",y=" + Y + ",z=0,distance=..120]");
		server.runCommand(fill(x - 45, Y, -45, x + 45, Y, -1, "grass_block"));
		server.runCommand(fill(x - 45, Y, 0, x + 45, Y, 45, "grass_block"));
		server.runCommand(fill(x - 45, Y + 1, -45, x + 45, Y + 3, -1, "air"));
		server.runCommand(fill(x - 45, Y + 1, 0, x + 45, Y + 3, 45, "air"));
		for (int dx = -4; dx <= 4; dx += 4) {
			server.runCommand(setblock(x + dx, Y + 1, 0, "red_bed[facing=south,part=foot]"));
			server.runCommand(setblock(x + dx, Y + 1, 1, "red_bed[facing=south,part=head]"));
		}
		server.runCommand(setblock(x, Y + 1, 4, "bell[attachment=floor]"));
		for (int i = 0; i < 3; i++) {
			server.runCommand("summon minecraft:villager " + (x - 2 + i * 2 + 0.5) + " " + (Y + 1) + " 3.5");
		}
		checkBuilt(sp, ctx, new BlockPos(x, Y + 1, 1));
		long pois = server.computeOnServer(s -> s.overworld().getPoiManager()
			.getInRange(type -> type.is(net.minecraft.tags.PoiTypeTags.VILLAGE), new BlockPos(x, Y + 1, 0), 16,
				net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY).count());
		boolean village = server.computeOnServer(s -> s.overworld().isVillage(new BlockPos(x, Y + 1, 0)));
		LOGGER.info("[raid] village built: villagePois={} isVillage={}", pois, village);

		server.runCommand("gamemode creative @p");
		server.runCommand("tp @p " + (x + 0.5) + " " + (Y + 1) + " -2.5 0 30");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.RAID_VISUALIZE, true));
		server.runCommand("effect give @p minecraft:bad_omen 600 1");
		ctx.waitFor(mc -> mc.player.hasEffect(net.minecraft.world.effect.MobEffects.RAID_OMEN), 100);
		LOGGER.info("[raid] bad omen turned into raid omen, waiting for the raid to start");
		ctx.waitFor(mc -> !RaidVisualizerManager.raids(mc.level.dimension()).isEmpty(), 800);
		logRaid(ctx, "created");
		ctx.waitFor(mc -> RaidVisualizerManager.raids(mc.level.dimension()).stream()
			.anyMatch(raid -> raid.waveSpawnPos() != null || raid.wavesSpawned() > 0), 400);
		logRaid(ctx, "spawn_pos_picked");
		raidView(ctx, server, x, Y + 14, -16, 35);
		shot(ctx, "raid_visualize_cooldown");

		ctx.waitFor(mc -> RaidVisualizerManager.raids(mc.level.dimension()).stream()
			.anyMatch(raid -> raid.wavesSpawned() > 0 && !raid.raiders().isEmpty()), 400);
		ctx.waitTicks(40);
		logRaid(ctx, "wave_1");
		raidView(ctx, server, x, Y + 14, -16, 35);
		shot(ctx, "raid_visualize_wave_1");
		raidView(ctx, server, x, Y + 90, -70, 50);
		shot(ctx, "raid_visualize_wave_1_overview");

		ctx.runOnClient(mc -> setToggle(FeatureToggle.RAID_VISUALIZE, false));
		ctx.waitTicks(2);
		LOGGER.info("[raid] toggled off: shapes={} (expected 0)", (int) ctx.computeOnClient(mc -> countAllShapes("raid_visualize/")));
		ctx.runOnClient(mc -> setToggle(FeatureToggle.RAID_VISUALIZE, true));
		ctx.waitTicks(5);
		LOGGER.info("[raid] toggled on again: shapes={}", (int) ctx.computeOnClient(mc -> countAllShapes("raid_visualize/")));

		placeClaimedBed(ctx, server, x + 48);
		for (int dx = -4; dx <= 4; dx += 4) {
			server.runCommand(fill(x + dx, Y + 1, 0, x + dx, Y + 1, 1, "air"));
		}
		server.runCommand(setblock(x, Y + 1, 4, "air"));
		waitForCenterMoves(ctx, server, 1);
		logRaid(ctx, "center_moved_1");
		placeClaimedBed(ctx, server, x + 80);
		server.runCommand(fill(x + 48, Y + 1, 0, x + 48, Y + 1, 1, "air"));
		waitForCenterMoves(ctx, server, 2);
		logRaid(ctx, "center_moved_2");
		raidView(ctx, server, x + 36, Y + 25, -32, 35);
		shot(ctx, "raid_visualize_center_moved");

		server.runCommand(fill(x + 80, Y + 1, 0, x + 80, Y + 1, 1, "air"));
		ctx.waitFor(mc -> RaidVisualizerManager.raids(mc.level.dimension()).stream()
			.anyMatch(raid -> raid.status() != RaidSnapshot.Status.ONGOING), 200);
		ctx.waitTicks(5);
		logRaid(ctx, "village_removed");
		raidView(ctx, server, x, Y + 14, -16, 35);
		shot(ctx, "raid_visualize_lost");

		ctx.waitFor(mc -> RaidVisualizerManager.raids(mc.level.dimension()).isEmpty(), 900);
		ctx.waitTicks(2);
		boolean serverEmpty = server.computeOnServer(s -> ((ml.mypals.lucidity.mixin.features.visualizers.raid.RaidsAccessor) s.overworld().getRaids())
			.lucidity$getRaidMap().isEmpty());
		LOGGER.info("[raid] raid over: serverRaidsEmpty={} shapes={} (expected 0)", serverEmpty, ctx.computeOnClient(mc -> countAllShapes("raid_visualize/")));
		shot(ctx, "raid_visualize_over");

		ctx.runOnClient(mc -> setToggle(FeatureToggle.RAID_VISUALIZE, false));
		server.runCommand("kill @e[type=!player,x=" + x + ",y=" + Y + ",z=0,distance=..200]");
		server.runCommand("effect clear @p");
		server.runCommand("gamemode spectator @p");
		server.runCommand("forceload remove " + (x - 64) + " -64 " + (x + 128) + " 64");
	}

	private static void placeClaimedBed(ClientGameTestContext ctx, TestServerContext server, int bedX) {
		server.runCommand(fill(bedX, Y, 0, bedX, Y, 1, "stone"));
		server.runCommand(setblock(bedX, Y + 1, 0, "red_bed[facing=south,part=foot]"));
		server.runCommand(setblock(bedX, Y + 1, 1, "red_bed[facing=south,part=head]"));
		ctx.waitTicks(2);
		BlockPos head = new BlockPos(bedX, Y + 1, 1);
		boolean claimed = server.computeOnServer(s -> s.overworld().getPoiManager()
			.take(type -> type.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME), (type, pos) -> pos.equals(head), head, 1).isPresent());
		LOGGER.info("[raid] bed at {} claimed={}", head.toShortString(), claimed);
	}

	private static void waitForCenterMoves(ClientGameTestContext ctx, TestServerContext server, int moves) {
		try {
			ctx.waitFor(mc -> RaidVisualizerManager.raids(mc.level.dimension()).stream()
				.anyMatch(raid -> raid.previousCenters().size() >= moves), 200);
		} finally {
			ctx.waitTicks(5);
			String distances = server.computeOnServer(s -> {
				StringBuilder out = new StringBuilder();
				for (int sx = 4374; sx <= 4381; sx++) {
					out.append(sx).append('=').append(s.overworld().sectionsToVillage(net.minecraft.core.SectionPos.of(sx, 12, 0))).append(' ');
				}
				return out.toString();
			});
			LOGGER.info("[raid] sectionsToVillage along x (y=12, z=0): {}", distances);
		}
	}

	private static void raidView(ClientGameTestContext ctx, TestServerContext server, int x, int y, int z, float pitch) {
		look(ctx, server, x, y, z, 0, pitch);
		ctx.runOnClient(mc -> mc.player.getAbilities().flying = true);
		settle(ctx);
	}

	private static void logRaid(ClientGameTestContext ctx, String label) {
		ctx.runOnClient(mc -> {
			List<RaidSnapshot> raids = RaidVisualizerManager.raids(mc.level.dimension());
			for (RaidSnapshot raid : raids) {
				int onClient = 0;
				int leaders = 0;
				for (RaidSnapshot.RaiderInfo raider : raid.raiders()) {
					if (mc.level.getEntity(raider.entityId()) != null) {
						onClient++;
					}
					if (raider.leader()) {
						leaders++;
					}
				}
				LOGGER.info("[raid] {} #{} center={} status={} active={} wave={}/{} bonus={} moreWaves={} omen={}/{} raiders={} (on client {}, leaders {}) health={}/{} cooldown={} celebration={} ticksActive={} centerInVillage={} waveSpawnPos={} villageSections={} previousCenters={}",
					label, raid.id(), raid.center().toShortString(), raid.status(), raid.active(), raid.wavesSpawned(), raid.totalWaves(), raid.bonusWave(),
					raid.moreWaves(), raid.omenLevel(), raid.maxOmenLevel(), raid.raiders().size(), onClient, leaders, raid.health(), raid.totalHealth(),
					raid.cooldownTicks(), raid.celebrationTicks(), raid.ticksActive(), raid.centerInVillage(),
					raid.waveSpawnPos() == null ? "none" : raid.waveSpawnPos().toShortString(), raid.villageSections().size(),
					raid.previousCenters().stream().map(BlockPos::toShortString).toList());
				for (RaidSnapshot.RaiderInfo raider : raid.raiders()) {
					Entity entity = mc.level.getEntity(raider.entityId());
					LOGGER.info("[raid] {}   raider id={} wave={} leader={} client={}", label, raider.entityId(), raider.wave(), raider.leader(),
						entity == null ? "missing" : entity.getType().toShortString() + " @ " + entity.blockPosition().toShortString());
				}
			}
			int[] kinds = new int[6];
			for (var manager : ShapeManagers.managers) {
				for (var group : List.of(manager.immediateShapeGroup, manager.batchShapeGroup)) {
					for (var map : List.of(group.normalShapeMap, group.seeThroughShapeMap)) {
						for (Identifier id : map.keySet()) {
							String path = id.getPath();
							if (!path.startsWith("raid_visualize/")) {
								continue;
							}
							if (path.contains("/range_") || path.contains("/removal_")) {
								kinds[0]++;
							} else if (path.contains("/village_")) {
								kinds[1]++;
							} else if (path.endsWith("_line")) {
								kinds[2]++;
							} else if (path.contains("/wave_spawn")) {
								kinds[3]++;
							} else if (path.contains("/center_trail") || path.contains("/previous_center_")) {
								kinds[5]++;
							}
						}
					}
				}
			}
			for (var manager : ShapeManagers.emptyManagers) {
				for (Identifier id : manager.shapeGroup.shapeMap.keySet()) {
					if (id.getPath().startsWith("raid_visualize/")) {
						kinds[4]++;
					}
				}
			}
			LOGGER.info("[raid] {} raids={} shapes: rangeCircles={} villageBoxes={} raiderLines={} waveSpawnBox={} centerTrail={} texts={} total={}", label, raids.size(),
				kinds[0], kinds[1], kinds[2], kinds[3], kinds[5], kinds[4], countAllShapes("raid_visualize/"));
		});
	}

	private static int countAllShapes(String prefix) {
		int count = 0;
		for (var manager : ShapeManagers.managers) {
			for (var group : List.of(manager.immediateShapeGroup, manager.batchShapeGroup, manager.bufferedShapeGroup)) {
				for (var map : List.of(group.normalShapeMap, group.seeThroughShapeMap)) {
					for (Identifier id : map.keySet()) {
						if (id.getPath().startsWith(prefix)) {
							count++;
						}
					}
				}
			}
		}
		for (var manager : ShapeManagers.emptyManagers) {
			for (Identifier id : manager.shapeGroup.shapeMap.keySet()) {
				if (id.getPath().startsWith(prefix)) {
					count++;
				}
			}
		}
		return count;
	}

	private static int spearMismatches;

	private static void spearAttack(ClientGameTestContext ctx, TestSingleplayerContext sp) {
		TestServerContext server = sp.getServer();
		int x = 92000;
		spearMismatches = 0;
		goTo(ctx, sp, x + 10, 20);
		server.runCommand("difficulty normal");
		server.runCommand(fill(x - 4, Y, -4, x + 24, Y, 46, "stone"));
		server.runCommand(fill(x - 4, Y + 1, -4, x + 24, Y + 8, 46, "air"));
		server.runCommand("kill @e[type=!minecraft:player,x=" + (x - 4) + ",y=" + Y + ",z=-4,dx=28,dy=10,dz=50]");
		server.runCommand("gamemode survival @p");
		server.runCommand("effect give @p minecraft:resistance infinite 255 true");
		server.runCommand("effect give @p minecraft:saturation infinite 255 true");
		look(ctx, server, x, Y + 1, 0, -90, 0);
		holdItem(server, "minecraft:iron_spear");
		ctx.runOnClient(mc -> setToggle(FeatureToggle.SPEAR_ATTACK_VISUALIZE, true));
		settle(ctx);

		spearJab(ctx, server, "jab_too_close_and_edge", x, 20, false, null, new double[]{1.0, 4.4}, "villager");
		spearJab(ctx, server, "jab_in_range_and_beyond", x, 24, false, "spear_attack_jab_first_person", new double[]{3.0, 4.8}, "villager");
		server.runCommand(setblock(x + 2, Y + 2, 28, "stone"));
		spearJab(ctx, server, "jab_blocked", x, 28, false, null, new double[]{3.0}, "villager");
		spearJab(ctx, server, "jab_cow_standing", x, 32, false, null, new double[]{3.0}, "cow");
		spearJab(ctx, server, "jab_cow_sneaking", x, 36, true, null, new double[]{3.0}, "cow");

		spearCharge(ctx, server, "charge_0bps", x, 0, 0.0, 20, false, null);
		spearCharge(ctx, server, "charge_3bps", x, 4, 0.15, 20, false, null);
		ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
		spearCharge(ctx, server, "charge_6bps", x, 8, 0.3, 20, false, "spear_attack_charge_third_person");
		spearCharge(ctx, server, "charge_12bps_mounted", x, 12, 0.6, 16, true, "spear_attack_charge_fast");
		ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));

		spearMob(ctx, server, x, 42);

		ctx.runOnClient(mc -> setToggle(FeatureToggle.SPEAR_ATTACK_VISUALIZE, false));
		ctx.waitTicks(3);
		int left = ctx.computeOnClient(mc -> spearTexts("spear_attack/").size() + spearLineColors("spear_attack/").size());
		LOGGER.info("[spear_attack] shapes after toggle off: {}", left);
		if (left != 0) {
			spearMismatches++;
		}
		server.runCommand("effect clear @p");
		server.runCommand("gamemode spectator @p");
		LOGGER.info("[spear_attack] mismatches: {}", spearMismatches);
	}

	private static String spearSummon(String type, double x, double z, String tag) {
		return "summon minecraft:" + type + " " + x + " " + (Y + 1) + " " + z
			+ " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[90f,0f],Tags:[\"spear_target\",\"" + tag + "\"],"
			+ "attributes:[{id:\"minecraft:max_health\",base:100.0}],Health:100f}";
	}

	private static void spearJab(ClientGameTestContext ctx, TestServerContext server, String label, int x, int z, boolean sneak, String shotName,
		double[] nearFaces, String type) {
		double eyeX = x + 0.5;
		for (int i = 0; i < nearFaces.length; i++) {
			server.runCommand(spearSummon(type, eyeX + nearFaces[i] + (type.equals("cow") ? 0.45 : 0.3), z + 0.5, "spear_" + label + "_" + i));
		}
		server.runCommand("tp @p " + eyeX + " " + (Y + 1) + " " + (z + 0.5) + " -90 0");
		ctx.runOnClient(mc -> mc.player.setDeltaMovement(Vec3.ZERO));
		if (sneak) {
			ctx.getInput().holdKey(options -> options.keyShift);
		}
		ctx.waitTicks(30);
		Map<Integer, double[]> before = spearPoll(server, z);
		LOGGER.info("[spear_attack] {} predicted {}", label, ctx.computeOnClient(mc -> describeSpear(mc.player)));
		if (shotName != null) {
			waitRendered(ctx, label, 100);
			ctx.waitTicks(2);
			LOGGER.info("[spear_attack] {} readout {}", label, ctx.computeOnClient(mc -> spearTexts("spear_attack/self/readout").toString()));
			LOGGER.info("[spear_attack] {} labels {}", label, ctx.computeOnClient(mc -> spearTexts("spear_attack/target/").toString()));
			shot(ctx, shotName);
		}
		Map<Integer, String> predicted = ctx.computeOnClient(mc -> predictedEffects(mc.player));
		ctx.getInput().pressKey(options -> options.keyAttack);
		ctx.waitTicks(6);
		Map<Integer, double[]> after = spearPoll(server, z);
		if (sneak) {
			ctx.getInput().releaseKey(options -> options.keyShift);
		}
		compareSpear(label, predicted, before, after);
		server.runCommand("kill @e[tag=spear_target,x=" + (x - 2) + ",y=" + Y + ",z=" + (z - 1) + ",dx=26,dy=8,dz=3]");
	}

	private static void spearCharge(ClientGameTestContext ctx, TestServerContext server, String label, int x, int z, double speed, int ticks,
		boolean mounted, String shotName) {
		double eyeX = x + 0.5;
		double inlineX = eyeX + 12 * speed + 3.8;
		if (mounted) {
			server.runCommand("summon minecraft:pig " + inlineX + " " + (Y + 1) + " " + (z + 0.5)
				+ " {NoAI:1b,Silent:1b,Tags:[\"spear_target\",\"spear_" + label + "_mount\"],Passengers:[{id:\"minecraft:villager\",NoAI:1b,Silent:1b,"
				+ "Tags:[\"spear_target\",\"spear_" + label + "_rider\"],attributes:[{id:\"minecraft:max_health\",base:100.0}],Health:100f}]}");
		} else {
			server.runCommand(spearSummon("villager", inlineX, z + 0.5, "spear_" + label + "_inline"));
		}
		server.runCommand(spearSummon("villager", inlineX, z + 2.0, "spear_" + label + "_offline"));
		server.runCommand("tp @p " + eyeX + " " + (Y + 1) + " " + (z + 0.5) + " -90 0");
		ctx.runOnClient(mc -> mc.player.setDeltaMovement(Vec3.ZERO));
		ctx.waitTicks(30);
		Map<Integer, double[]> start = spearPoll(server, z);
		Map<Integer, double[]> previous = start;
		Map<Integer, String> firstPredicted = new java.util.HashMap<>();
		Map<Integer, String> firstActual = new java.util.HashMap<>();
		int predictedHits = 0;
		int actualHits = 0;
		ctx.getInput().holdKey(options -> options.keyUse);
		for (int tick = 0; tick < ticks; tick++) {
			ctx.runOnClient(mc -> mc.player.setDeltaMovement(speed, mc.player.getDeltaMovement().y, 0));
			ctx.waitTick();
			String prediction = ctx.computeOnClient(mc -> describeSpear(mc.player));
			Map<Integer, String> effects = ctx.computeOnClient(mc -> predictedEffects(mc.player));
			Map<Integer, double[]> now = spearPoll(server, z);
			LOGGER.info("[spear_attack] {} tick {} predicted {}", label, tick, prediction);
			for (var entry : effects.entrySet()) {
				if (!entry.getValue().equals("none")) {
					predictedHits++;
					firstPredicted.putIfAbsent(entry.getKey(), entry.getValue());
				}
			}
			for (var entry : now.entrySet()) {
				String actual = actualEffect(previous.get(entry.getKey()), entry.getValue());
				if (!actual.equals("none")) {
					actualHits++;
					firstActual.putIfAbsent(entry.getKey(), actual);
					LOGGER.info("[spear_attack] {} tick {} actual target {} {}", label, tick, entry.getKey(), actual);
				}
			}
			previous = now;
			if (shotName != null && tick == ticks - 3) {
				LOGGER.info("[spear_attack] {} readout {}", label, ctx.computeOnClient(mc -> spearTexts("spear_attack/self/readout").toString()));
				LOGGER.info("[spear_attack] {} labels {}", label, ctx.computeOnClient(mc -> spearTexts("spear_attack/target/").toString()));
				LOGGER.info("[spear_attack] {} line {}", label, ctx.computeOnClient(mc -> spearLineColors("spear_attack/self/").toString()));
				shot(ctx, shotName);
			}
		}
		ctx.getInput().releaseKey(options -> options.keyUse);
		ctx.runOnClient(mc -> mc.player.setDeltaMovement(Vec3.ZERO));
		ctx.waitTicks(4);
		for (Integer id : start.keySet()) {
			String predicted = firstPredicted.getOrDefault(id, "none");
			String actual = firstActual.getOrDefault(id, "none");
			boolean match = predicted.equals(actual);
			if (!match) {
				spearMismatches++;
			}
			LOGGER.info("[spear_attack] {} target {} first predicted={} first actual={} {}", label, id, predicted, actual, match ? "MATCH" : "MISMATCH");
		}
		LOGGER.info("[spear_attack] {} hits predicted={} actual={}", label, predictedHits, actualHits);
		server.runCommand("kill @e[tag=spear_target,x=" + (x - 2) + ",y=" + Y + ",z=" + (z - 1) + ",dx=26,dy=8,dz=4]");
	}

	private static void spearMob(ClientGameTestContext ctx, TestServerContext server, int x, int z) {
		server.runCommand("summon minecraft:husk " + (x + 6.5) + " " + (Y + 1) + " " + (z + 0.5)
			+ " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[90f,0f],Tags:[\"spear_mob\"],equipment:{mainhand:{id:\"minecraft:iron_spear\",count:1}}}");
		server.runCommand("tp @p " + (x + 4.5) + " " + (Y + 1) + " " + (z - 4.5) + " 0 20");
		ctx.waitTicks(10);
		LOGGER.info("[spear_attack] mob idle {}", (Object) ctx.computeOnClient(RenderingGameTest::describeMobs));
		LOGGER.info("[spear_attack] mob idle line {}", (Object) ctx.computeOnClient(mc -> spearLineColors("spear_attack/mob/").toString()));
		server.runOnServer(s -> {
			for (Entity entity : s.overworld().getAllEntities()) {
				if (entity.entityTags().contains("spear_mob") && entity instanceof net.minecraft.world.entity.LivingEntity husk) {
					husk.startUsingItem(InteractionHand.MAIN_HAND);
				}
			}
		});
		ctx.waitTicks(5);
		LOGGER.info("[spear_attack] mob charging {}", (Object) ctx.computeOnClient(RenderingGameTest::describeMobs));
		LOGGER.info("[spear_attack] mob charging line {}", (Object) ctx.computeOnClient(mc -> spearLineColors("spear_attack/mob/").toString()));
		waitRendered(ctx, "spear_mob", 100);
		shot(ctx, "spear_attack_mob");
		server.runCommand("kill @e[tag=spear_mob]");
	}

	private static String describeSpear(net.minecraft.world.entity.LivingEntity attacker) {
		var prediction = ml.mypals.lucidity.features.visualizers.spear.SpearAttackManager.predict(attacker);
		if (prediction == null) {
			return "none";
		}
		StringBuilder builder = new StringBuilder();
		builder.append(String.format(java.util.Locale.ROOT, "eye=%.3f,%.3f,%.3f reach=%.3f..%.3f end=%.3f blocked=%s", prediction.eye().x, prediction.eye().y,
			prediction.eye().z, prediction.minReach(), prediction.maxReach(), prediction.reachEnd(), prediction.blocked()));
		var charge = prediction.charge();
		if (charge != null) {
			builder.append(String.format(java.util.Locale.ROOT, " charge ticksUsed=%d speed=%.3f windingUp=%s anyEffect=%s", charge.ticksUsed(),
				charge.attackerSpeed(), charge.windingUp(), charge.anyEffect()));
		} else {
			builder.append(" jabReady=").append(prediction.jabReady());
		}
		for (var target : prediction.targets()) {
			builder.append(String.format(java.util.Locale.ROOT, " [%s#%d hit=%.2f,%.2f,%.2f dmg=%.1f damage=%s kb=%s dismount=%s cooldown=%d]",
				target.entity().getType().toShortString(), target.entity().getId(), target.hit().x, target.hit().y, target.hit().z, target.damage(),
				target.dealsDamage(), target.knockback(), target.dismount(), target.cooldown()));
		}
		return builder.toString();
	}

	private static Map<Integer, String> predictedEffects(net.minecraft.world.entity.LivingEntity attacker) {
		Map<Integer, String> effects = new java.util.HashMap<>();
		var prediction = ml.mypals.lucidity.features.visualizers.spear.SpearAttackManager.predict(attacker);
		if (prediction == null) {
			return effects;
		}
		for (var target : prediction.targets()) {
			if (!target.affected() || (prediction.charge() != null && prediction.charge().windingUp())) {
				effects.put(target.entity().getId(), "none");
				continue;
			}
			effects.put(target.entity().getId(), effectString(target.dealsDamage() ? target.damage() : 0, target.knockback(), target.dismount()));
		}
		return effects;
	}

	private static String effectString(double damage, boolean knockback, boolean dismount) {
		if (damage <= 0.001 && !knockback && !dismount) {
			return "none";
		}
		return String.format(java.util.Locale.ROOT, "dmg=%.1f kb=%s dismount=%s", Math.max(0, damage), knockback, dismount);
	}

	private static Map<Integer, double[]> spearPoll(TestServerContext server, int z) {
		return server.computeOnServer(s -> {
			Map<Integer, double[]> state = new java.util.HashMap<>();
			for (Entity entity : s.overworld().getAllEntities()) {
				if (entity.entityTags().contains("spear_target") && entity.getZ() > z && entity.getZ() < z + 3
					&& entity instanceof net.minecraft.world.entity.LivingEntity living && !(entity instanceof net.minecraft.world.entity.animal.pig.Pig)) {
					state.put(entity.getId(), new double[]{living.getHealth(), entity.getDeltaMovement().horizontalDistance(), entity.isPassenger() ? 1 : 0,
						entity.getX(), entity.getZ()});
				}
			}
			return state;
		});
	}

	private static String actualEffect(double[] before, double[] after) {
		if (before == null || after == null) {
			return "none";
		}
		double damage = before[0] - after[0];
		boolean knockback = after[1] > before[1] + 0.01 || Math.abs(after[3] - before[3]) + Math.abs(after[4] - before[4]) > 0.01;
		boolean dismount = before[2] == 1 && after[2] == 0;
		return effectString(damage, knockback, dismount);
	}

	private static void compareSpear(String label, Map<Integer, String> predicted, Map<Integer, double[]> before, Map<Integer, double[]> after) {
		for (Integer id : before.keySet()) {
			String expected = predicted.getOrDefault(id, "none");
			String actual = actualEffect(before.get(id), after.get(id));
			boolean match = expected.equals(actual);
			if (!match) {
				spearMismatches++;
			}
			LOGGER.info("[spear_attack] {} target {} predicted={} actual={} {}", label, id, expected, actual, match ? "MATCH" : "MISMATCH");
		}
	}

	private static String describeMobs(net.minecraft.client.Minecraft mc) {
		StringBuilder builder = new StringBuilder();
		for (var mob : mc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, mc.player.getBoundingBox().inflate(16),
			mob -> ml.mypals.lucidity.features.visualizers.spear.SpearAttackManager.isSpear(mob.getMainHandItem()))) {
			builder.append(mob.getType().toShortString()).append(' ').append(describeSpear(mob)).append("; ");
		}
		return builder.toString();
	}

	private static List<String> spearTexts(String prefix) {
		List<String> texts = new java.util.ArrayList<>();
		for (var manager : ShapeManagers.emptyManagers) {
			for (var entry : manager.shapeGroup.shapeMap.entrySet()) {
				if (entry.getKey().getPath().startsWith(prefix) && entry.getValue() instanceof ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape text) {
					texts.add(entry.getKey().getPath() + "=" + text.contents);
				}
			}
		}
		return texts;
	}

	private static List<String> spearLineColors(String prefix) {
		List<String> lines = new java.util.ArrayList<>();
		for (var manager : ShapeManagers.managers) {
			for (var map : List.of(manager.immediateShapeGroup.normalShapeMap, manager.immediateShapeGroup.seeThroughShapeMap)) {
				for (var entry : map.entrySet()) {
					if (entry.getKey().getPath().startsWith(prefix)) {
						String detail = entry.getValue() instanceof ml.mypals.ryansrenderingkit.shape.line.LineShape line
							? " start=" + line.getStart(false) + " end=" + line.getEnd(false) : "";
						lines.add(entry.getKey().getPath() + "=" + Integer.toHexString(entry.getValue().getBaseColor().getRGB()) + detail);
					}
				}
			}
		}
		return lines;
	}
}
