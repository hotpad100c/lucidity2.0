package ml.mypals.lucidity.gametest;

import fi.dy.masa.malilib.config.options.ConfigFloat;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import ml.mypals.lucidity.selectiverendering.SelectiveRenderingManager;
import ml.mypals.lucidity.selectiverendering.config.entrypoint.ModConfigs;
import ml.mypals.lucidity.selectiverendering.region.RegionEditor;
import ml.mypals.ryansrenderingkit.shape.line.StripLineShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.mixin.client.gametest.ClientLevelAccessor;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class RenderingGameTest implements FabricClientGameTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("lucidity-gametest");
	private static final int Y = 200;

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
			scene(ctx, "fluid_transparency", () -> fluidTransparency(ctx, sp));
			scene(ctx, "invisible_entity", () -> invisibleEntity(ctx, sp));
			scene(ctx, "creaking_heart", () -> creakingHeart(ctx, sp));
			scene(ctx, "trajectory", () -> trajectory(ctx, sp));
		}
	}

	private static void scene(ClientGameTestContext ctx, String name, Runnable body) {
		LOGGER.info("[scene] {} start", name);
		try {
			body.run();
		} catch (Throwable t) {
			LOGGER.error("[scene] {} failed", name, t);
		} finally {
			ctx.runOnClient(mc -> {
				SelectiveRenderingManager.setMode(SelectiveRenderingManager.Mode.OFF);
				RegionEditor.removeRegions(List.copyOf(SelectiveRenderingManager.regions()));
				RegionEditor.clearCorners();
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
			RegionEditor.moveProjection(SelectiveRenderingManager.regions().getFirst(), 5, 0, 0);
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
		SelectiveRenderingManager.selectedRegionId = null;
		RegionEditor.setCorner(0, a);
		RegionEditor.setCorner(1, b);
		RegionEditor.addAreaFromSelection();
		RegionEditor.clearCorners();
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

	private static void shot(ClientGameTestContext ctx, String name) {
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
}
