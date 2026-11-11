package ml.mypals.lucidity.features.visualizers.raid;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import ml.mypals.lucidity.features.visualizers.raid.RaidSnapshot.RaiderInfo;
import ml.mypals.lucidity.features.visualizers.raid.RaidSnapshot.Status;
import ml.mypals.lucidity.mixin.features.visualizers.raid.RaidAccessor;
import ml.mypals.lucidity.mixin.features.visualizers.raid.RaidsAccessor;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.TextBuilder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.RAID_VISUALIZE;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.RAID_VISUALIZE_RAIDERS;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.RAID_VISUALIZE_RANGES;
import static ml.mypals.lucidity.config.LucidityConfigs.Generic.RAID_VISUALIZE_VILLAGE_SECTIONS;
import static ml.mypals.lucidity.config.VisualizerColors.RAID_CENTER_TRAIL_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.RAID_RAIDER_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.RAID_RANGE_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.RAID_REMOVAL_RANGE_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.RAID_VILLAGE_SECTION_COLOR;
import static ml.mypals.lucidity.config.VisualizerColors.RAID_WAVE_SPAWN_COLOR;
import static ml.mypals.lucidity.utils.LucidityColorHelper.c4f2C;

public class RaidVisualizerManager {
    private static final String ROOT = "raid_visualize/";
    private static final String KEY = MOD_ID + ".raid_visualize.";
    private static final float VALID_RAID_RADIUS = (float) Math.sqrt(Raid.VALID_RAID_RADIUS_SQR);
    private static final float REMOVAL_RADIUS = (float) Math.sqrt(Raid.RAID_REMOVAL_THRESHOLD_SQR);
    private static final int VILLAGE_SECTION_SEARCH_RADIUS = 2;
    private static final long RAID_TIMEOUT_TICKS = 48000;
    private static final Color GOLD = new Color(255, 200, 40);
    private static final float INFO_TEXT_SCALE = 3;
    private static final float LABEL_SCALE = 2;

    private static final Map<Identifier, Object> shown = new HashMap<>();
    private static volatile Snapshots latest = new Snapshots(null, List.of());

    private record Snapshots(ResourceKey<Level> dimension, List<RaidSnapshot> raids) {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        IntegratedServer server = mc.getSingleplayerServer();
        if (!RAID_VISUALIZE.getBooleanValue() || mc.level == null || server == null) {
            latest = new Snapshots(null, List.of());
            clear();
            return;
        }
        ResourceKey<Level> dimension = mc.level.dimension();
        request(server, dimension);

        Set<Identifier> touched = new HashSet<>();
        for (RaidSnapshot raid : raids(dimension)) {
            show(mc.level, raid, touched);
        }
        shown.keySet().removeIf(id -> {
            if (touched.contains(id)) {
                return false;
            }
            ShapeManagers.removeShape(id);
            return true;
        });
    }

    public static List<RaidSnapshot> raids(ResourceKey<Level> dimension) {
        Snapshots snapshots = latest;
        return dimension.equals(snapshots.dimension()) ? snapshots.raids() : List.of();
    }

    private static void clear() {
        if (!shown.isEmpty()) {
            ShapeManagers.removeShapes(Identifier.fromNamespaceAndPath(MOD_ID, ROOT));
            shown.clear();
        }
    }

    private static void request(IntegratedServer server, ResourceKey<Level> dimension) {
        server.execute(() -> {
            ServerLevel level = server.getLevel(dimension);
            if (level == null) {
                return;
            }
            List<RaidSnapshot> raids = new ArrayList<>();
            for (Int2ObjectMap.Entry<Raid> entry : ((RaidsAccessor) level.getRaids()).lucidity$getRaidMap().int2ObjectEntrySet()) {
                raids.add(snapshot(level, entry.getIntKey(), entry.getValue()));
            }
            latest = new Snapshots(dimension, List.copyOf(raids));
        });
    }

    private static RaidSnapshot snapshot(ServerLevel level, int id, Raid raid) {
        RaidAccessor accessor = (RaidAccessor) raid;
        BlockPos center = raid.getCenter().immutable();
        int groups = accessor.lucidity$getGroupCount();
        int spawned = raid.getGroupsSpawned();
        boolean bonusWave = raid.getRaidOmenLevel() > 1;
        Status status = raid.isVictory() ? Status.VICTORY : raid.isLoss() ? Status.LOSS : raid.isStopped() ? Status.STOPPED : Status.ONGOING;

        List<RaiderInfo> raiders = new ArrayList<>();
        for (Raider raider : raid.getAllRaiders()) {
            raiders.add(new RaiderInfo(raider.getId(), raider.getWave(), raid.getLeader(raider.getWave()) == raider));
        }
        List<SectionPos> villageSections = SectionPos.cube(SectionPos.of(center), VILLAGE_SECTION_SEARCH_RADIUS).filter(level::isVillage).toList();

        return new RaidSnapshot(id, center, List.copyOf(((RaidCenterHistory) raid).lucidity$getPreviousCenters()), status, raid.isActive(), spawned, groups, bonusWave,
                bonusWave ? spawned <= groups : spawned < groups,
                raid.getRaidOmenLevel(), raid.getMaxRaidOmenLevel(), raid.getHealthOfLivingRaiders(), raid.getTotalHealth(),
                accessor.lucidity$getCooldownTicks(), accessor.lucidity$getCelebrationTicks(), accessor.lucidity$getTicksActive(),
                level.isVillage(center), accessor.lucidity$getWaveSpawnPos().map(BlockPos::immutable).orElse(null),
                List.copyOf(raiders), villageSections);
    }

    private static void show(ClientLevel level, RaidSnapshot raid, Set<Identifier> touched) {
        String root = ROOT + raid.id() + "/";
        BlockPos centerPos = raid.center();
        Vec3 center = Vec3.atBottomCenterOf(centerPos);
        Color rangeColor = c4f2C(RAID_RANGE_COLOR.getColor());

        put(root + "center", touched, List.of(centerPos, rangeColor), () -> ShapeGenerator.generateBoxWireframe()
                .aabb(Vec3.atLowerCornerOf(centerPos), Vec3.atLowerCornerOf(centerPos).add(1, 1, 1))
                .color(rangeColor)
                .seeThrough(true)
                .build(Shape.RenderingType.BATCH));
        List<String> lines = new ArrayList<>();
        List<Color> colors = new ArrayList<>();
        describe(raid, lines, colors);
        put(root + "info", touched, List.of(centerPos, lines, colors), () -> scaled(text(lines, colors, center.add(0, 5, 0)).build(), INFO_TEXT_SCALE));

        if (!raid.previousCenters().isEmpty()) {
            Color trailColor = c4f2C(RAID_CENTER_TRAIL_COLOR.getColor());
            List<Vec3> points = new ArrayList<>();
            for (BlockPos previous : raid.previousCenters()) {
                points.add(Vec3.atCenterOf(previous));
            }
            points.add(Vec3.atCenterOf(centerPos));
            put(root + "center_trail", touched, List.of(points, trailColor), () -> ShapeGenerator.generateStripLine()
                    .vertexes(points)
                    .color(trailColor)
                    .seeThrough(true)
                    .build(Shape.RenderingType.BATCH));
            for (int i = 0; i < raid.previousCenters().size(); i++) {
                BlockPos previous = raid.previousCenters().get(i);
                put(root + "previous_center_" + i, touched, List.of(previous, trailColor), () -> ShapeGenerator.generateBoxWireframe()
                        .aabb(Vec3.atLowerCornerOf(previous).add(0.25, 0.25, 0.25), Vec3.atLowerCornerOf(previous).add(0.75, 0.75, 0.75))
                        .color(trailColor)
                        .seeThrough(true)
                        .build(Shape.RenderingType.BATCH));
            }
        }

        if (RAID_VISUALIZE_RANGES.getBooleanValue()) {
            sphere(root + "range_", center, VALID_RAID_RADIUS, rangeColor, touched);
            sphere(root + "removal_", center, REMOVAL_RADIUS, c4f2C(RAID_REMOVAL_RANGE_COLOR.getColor()), touched);
        }

        BlockPos spawn = raid.waveSpawnPos();
        if (spawn != null) {
            Color spawnColor = c4f2C(RAID_WAVE_SPAWN_COLOR.getColor());
            put(root + "wave_spawn", touched, List.of(spawn, spawnColor), () -> ShapeGenerator.generateBoxWireframe()
                    .aabb(Vec3.atLowerCornerOf(spawn), Vec3.atLowerCornerOf(spawn).add(1, 2, 1))
                    .color(spawnColor)
                    .seeThrough(true)
                    .build(Shape.RenderingType.BATCH));
            List<String> label = List.of(I18n.get(KEY + "wave_spawn"));
            List<Color> labelColor = List.of(opaque(spawnColor));
            put(root + "wave_spawn_label", touched, List.of(spawn, label, labelColor),
                    () -> scaled(text(label, labelColor, Vec3.atBottomCenterOf(spawn).add(0, 2.8, 0)).build(), LABEL_SCALE));
        }

        if (RAID_VISUALIZE_VILLAGE_SECTIONS.getBooleanValue()) {
            Color sectionColor = c4f2C(RAID_VILLAGE_SECTION_COLOR.getColor());
            for (SectionPos section : raid.villageSections()) {
                Vec3 min = Vec3.atLowerCornerOf(section.origin());
                put(root + "village_" + section.x() + "_" + section.y() + "_" + section.z(), touched, sectionColor,
                        () -> ShapeGenerator.generateBoxWireframe()
                                .aabb(min, min.add(16, 16, 16))
                                .color(sectionColor)
                                .seeThrough(false)
                                .build(Shape.RenderingType.BATCH));
            }
        }

        if (RAID_VISUALIZE_RAIDERS.getBooleanValue()) {
            Color raiderColor = c4f2C(RAID_RAIDER_COLOR.getColor());
            Vec3 lineEnd = center.add(0, 0.5, 0);
            for (RaiderInfo info : raid.raiders()) {
                Entity entity = level.getEntity(info.entityId());
                if (entity == null) {
                    continue;
                }
                String path = root + "raider_" + info.entityId();
                put(path + "_line", touched, List.of(entity, lineEnd, raiderColor), () -> ShapeGenerator.generateLine()
                        .start(bodyCenter(entity, 1))
                        .end(lineEnd)
                        .color(raiderColor)
                        .seeThrough(true)
                        .transform(transformer -> ((LineShape) transformer.getShape()).forceSetStart(bodyCenter(entity, partialTick())))
                        .build(Shape.RenderingType.IMMEDIATE));
                List<String> label = List.of(I18n.get(KEY + (info.leader() ? "raider_leader" : "raider"), info.wave()));
                List<Color> labelColor = List.of(info.leader() ? GOLD : opaque(raiderColor));
                put(path + "_label", touched, List.of(entity, label, labelColor), () -> scaled(text(label, labelColor, labelPos(entity, 1))
                        .transform(transformer -> transformer.shape.forceSetWorldPosition(labelPos(entity, partialTick())))
                        .build(), LABEL_SCALE));
            }
        }
    }

    private static void describe(RaidSnapshot raid, List<String> lines, List<Color> colors) {
        String status = I18n.get(KEY + "status." + raid.status().name().toLowerCase(Locale.ROOT));
        lines.add(I18n.get(KEY + "header", raid.id(), status));
        colors.add(switch (raid.status()) {
            case ONGOING -> new Color(255, 170, 0);
            case VICTORY -> Color.GREEN;
            case LOSS -> Color.RED;
            case STOPPED -> Color.GRAY;
        });
        lines.add(I18n.get(KEY + "center", raid.center().getX(), raid.center().getY(), raid.center().getZ()));
        colors.add(Color.WHITE);
        if (!raid.previousCenters().isEmpty()) {
            lines.add(I18n.get(KEY + "center_moved", raid.previousCenters().size()));
            colors.add(opaque(c4f2C(RAID_CENTER_TRAIL_COLOR.getColor())));
        }
        if (raid.status() == Status.ONGOING && !raid.active()) {
            lines.add(I18n.get(KEY + "inactive"));
            colors.add(Color.GRAY);
        }
        lines.add(I18n.get(KEY + (raid.bonusWave() ? "wave_bonus" : "wave"), raid.wavesSpawned(), raid.totalWaves()));
        colors.add(Color.WHITE);
        lines.add(I18n.get(KEY + "omen", raid.omenLevel(), raid.maxOmenLevel()));
        colors.add(Color.WHITE);
        lines.add(I18n.get(KEY + "raiders", raid.raiders().size(),
                String.format(Locale.ROOT, "%.0f", raid.health()), String.format(Locale.ROOT, "%.0f", raid.totalHealth())));
        colors.add(Color.WHITE);
        if (raid.waitingForWave()) {
            lines.add(I18n.get(KEY + "next_wave", seconds(raid.cooldownTicks())));
            colors.add(Color.YELLOW);
        }
        if (raid.status() == Status.VICTORY || raid.status() == Status.LOSS) {
            lines.add(I18n.get(KEY + "celebration", seconds(Raid.MAX_CELEBRATION_TICKS - raid.celebrationTicks())));
            colors.add(Color.LIGHT_GRAY);
        }
        if (raid.status() == Status.ONGOING) {
            long remaining = Math.max(0, RAID_TIMEOUT_TICKS - raid.ticksActive()) / 20;
            lines.add(I18n.get(KEY + "timeout", String.format(Locale.ROOT, "%d:%02d", remaining / 60, remaining % 60)));
            colors.add(Color.LIGHT_GRAY);
            if (raid.active() && !raid.centerInVillage()) {
                lines.add(I18n.get(KEY + "not_village"));
                colors.add(Color.RED);
            }
        }
    }

    private static void sphere(String path, Vec3 center, float radius, Color color, Set<Identifier> touched) {
        for (CircleLikeShape.CircleAxis axis : CircleLikeShape.CircleAxis.values()) {
            put(path + axis.name().toLowerCase(Locale.ROOT), touched, List.of(center, color), () -> ShapeGenerator.generateLineCircle()
                    .axis(axis)
                    .segments(128)
                    .radius(radius)
                    .pos(center)
                    .color(color)
                    .seeThrough(false)
                    .build(Shape.RenderingType.BATCH));
        }
    }

    private static TextShape scaled(TextShape shape, float scale) {
        shape.forceSetWorldScale(new Vec3(scale, scale, scale));
        return shape;
    }

    private static TextBuilder text(List<String> lines, List<Color> colors, Vec3 pos) {
        return ShapeGenerator.generateText()
                .texts(lines)
                .textColors(colors)
                .pos(pos)
                .seeThrough(true)
                .shadow(true)
                .outline(false)
                .billBoardMode(TextShape.BillBoardMode.ALL);
    }

    private static void put(String path, Set<Identifier> touched, Object signature, Supplier<? extends Shape> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, path);
        touched.add(id);
        if (!signature.equals(shown.get(id))) {
            ShapeManagers.addShape(id, factory.get());
            shown.put(id, signature);
        }
    }

    private static Vec3 bodyCenter(Entity entity, float partialTick) {
        return entity.getPosition(partialTick).add(0, entity.getBbHeight() / 2, 0);
    }

    private static Vec3 labelPos(Entity entity, float partialTick) {
        return entity.getPosition(partialTick).add(0, entity.getBbHeight() + 0.8, 0);
    }

    private static float partialTick() {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    private static Color opaque(Color color) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue());
    }

    private static String seconds(int ticks) {
        return String.format(Locale.ROOT, "%.1f", Math.max(0, ticks) / 20f);
    }
}
