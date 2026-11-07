package ml.mypals.lucidity.features.commandHelper;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.COMMAND_HELPER;

public class CommandHelperManager {
    public static final String SHAPE_PREFIX = "command_helper/";
    private static final Identifier ROOT = Identifier.fromNamespaceAndPath(MOD_ID, SHAPE_PREFIX);
    private static final int MAX_PREVIEW_PARTICLES = 1000;
    private static final Color FIRST_CORNER = new Color(255, 0, 0, 120);
    private static final Color SECOND_CORNER = new Color(0, 0, 255, 120);
    private static final Color FILL_AREA = new Color(255, 165, 0);
    private static final Color CLONE_SOURCE = new Color(255, 0, 0);
    private static final Color CLONE_DESTINATION = new Color(0, 255, 255);

    public record Area(BlockPos first, BlockPos second, Color color) {
    }

    private static List<Area> shown = List.of();

    public static List<Area> shown() {
        return shown;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        List<Area> areas = List.of();
        if (COMMAND_HELPER.getBooleanValue() && mc.player != null && mc.level != null && Platform.screen(mc) instanceof ChatScreen chat) {
            String input = chatInput(chat);
            if (input != null && input.startsWith("/")) {
                areas = handle(mc.player, mc.level, input);
            }
        }
        if (!areas.equals(shown)) {
            show(areas);
        }
    }

    private static @Nullable String chatInput(ChatScreen chat) {
        for (GuiEventListener child : chat.children()) {
            if (child instanceof EditBox box) {
                return box.getValue();
            }
        }
        return null;
    }

    private static List<Area> handle(Player player, ClientLevel level, String input) {
        String[] tokens = input.substring(1).trim().split("\\s+");
        return switch (tokens[0]) {
            case "fill" -> fill(tokens, player);
            case "clone" -> clone(tokens, player, level);
            case "particle" -> {
                previewParticle(player, level, input);
                yield List.of();
            }
            default -> List.of();
        };
    }

    private static List<Area> fill(String[] tokens, Player player) {
        BlockPos first = CommandCoordinates.blockPos(tokens, 1, player);
        BlockPos second = CommandCoordinates.blockPos(tokens, 4, player);
        if (first == null || second == null) return List.of();
        return List.of(new Area(first, second, FILL_AREA));
    }

    private static List<Area> clone(String[] tokens, Player player, ClientLevel level) {
        int i = 1;
        String sourceLevel = null;
        if (i < tokens.length && tokens[i].equals("from")) {
            if (i + 1 >= tokens.length) return List.of();
            sourceLevel = tokens[i + 1];
            i += 2;
        }
        BlockPos begin = CommandCoordinates.blockPos(tokens, i, player);
        BlockPos end = CommandCoordinates.blockPos(tokens, i + 3, player);
        if (begin == null || end == null) return List.of();
        i += 6;
        String destinationLevel = sourceLevel;
        if (i < tokens.length && tokens[i].equals("to")) {
            if (i + 1 >= tokens.length) return List.of();
            destinationLevel = tokens[i + 1];
            i += 2;
        }

        List<Area> areas = new ArrayList<>();
        if (isCurrentLevel(sourceLevel, level)) {
            areas.add(new Area(begin, end, CLONE_SOURCE));
        }
        BlockPos destination = CommandCoordinates.blockPos(tokens, i, player);
        if (destination != null && isCurrentLevel(destinationLevel, level)) {
            BlockPos size = new BlockPos(
                    Math.abs(end.getX() - begin.getX()),
                    Math.abs(end.getY() - begin.getY()),
                    Math.abs(end.getZ() - begin.getZ()));
            areas.add(new Area(destination, destination.offset(size), CLONE_DESTINATION));
        }
        return areas;
    }

    private static boolean isCurrentLevel(@Nullable String name, ClientLevel level) {
        if (name == null) return true;
        Identifier id = Identifier.tryParse(name);
        return level.dimension().identifier().equals(id);
    }

    private static void previewParticle(Player player, ClientLevel level, String input) {
        StringReader reader = new StringReader(input);
        reader.skip();
        reader.readUnquotedString();
        reader.skipWhitespace();
        ParticleOptions particle;
        try {
            particle = ParticleArgument.readParticle(reader, level.registryAccess());
        } catch (CommandSyntaxException | RuntimeException e) {
            return;
        }
        String remaining = reader.getRemaining().trim();
        String[] tokens = remaining.isEmpty() ? new String[0] : remaining.split("\\s+");

        Vec3 pos = player.position();
        Vec3 delta = Vec3.ZERO;
        double speed = 0;
        int count = 0;
        boolean force = false;
        if (tokens.length > 0) {
            pos = CommandCoordinates.vec3(tokens, 0, player, true);
            if (pos == null) return;
            Vec3 parsedDelta = CommandCoordinates.vec3(tokens, 3, player, false);
            if (parsedDelta != null) delta = parsedDelta;
            try {
                if (tokens.length > 6) speed = Double.parseDouble(tokens[6]);
                if (tokens.length > 7) count = Integer.parseInt(tokens[7]);
            } catch (NumberFormatException ignored) {
            }
            force = tokens.length > 8 && tokens[8].equals("force");
        }

        RandomSource random = level.getRandom();
        if (count <= 0) {
            level.addParticle(particle, force, false, pos.x, pos.y, pos.z, delta.x * speed, delta.y * speed, delta.z * speed);
            return;
        }
        for (int n = Math.min(count, MAX_PREVIEW_PARTICLES); n > 0; n--) {
            level.addParticle(particle, force, false,
                    pos.x + random.nextGaussian() * delta.x,
                    pos.y + random.nextGaussian() * delta.y,
                    pos.z + random.nextGaussian() * delta.z,
                    random.nextGaussian() * speed,
                    random.nextGaussian() * speed,
                    random.nextGaussian() * speed);
        }
    }

    private static void show(List<Area> areas) {
        ShapeManagers.removeShapes(ROOT);
        for (int i = 0; i < areas.size(); i++) {
            Area area = areas.get(i);
            String prefix = SHAPE_PREFIX + i;
            AABB box = AABB.encapsulatingFullBlocks(area.first(), area.second());
            Color color = area.color();
            ShapeManagers.addShape(Identifier.fromNamespaceAndPath(MOD_ID, prefix + "/area"),
                    ShapeGenerator.generateWireframedBox()
                            .aabb(box.getMinPosition(), box.getMaxPosition())
                            .color(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50))
                            .edgeColor(color)
                            .lineSeeThrough(true)
                            .build(Shape.RenderingType.BATCH));
            addCorner(prefix + "/first", area.first(), FIRST_CORNER);
            addCorner(prefix + "/second", area.second(), SECOND_CORNER);
        }
        shown = areas;
    }

    private static void addCorner(String path, BlockPos pos, Color color) {
        Vec3 center = Vec3.atCenterOf(pos);
        ShapeManagers.addShape(Identifier.fromNamespaceAndPath(MOD_ID, path),
                ShapeGenerator.generateBoxFace()
                        .aabb(center.subtract(0.25, 0.25, 0.25), center.add(0.25, 0.25, 0.25))
                        .color(color)
                        .seeThrough(true)
                        .build(Shape.RenderingType.BATCH));
    }
}
