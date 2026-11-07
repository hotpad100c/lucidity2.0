package ml.mypals.lucidity.features.advancedAdvancedTooltip;

import ml.mypals.lucidity.LucidityModInfo;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.mixin.features.advancedAdvancedTooltip.BlockPropertiesAccessor;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdvancedAdvancedTooltip {
    private static final String KEY = LucidityModInfo.MOD_ID + ".tooltip.block_attribute.";

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (FeatureToggle.ADVANCED_ADVANCED_TOOLTIP.getBooleanValue() && stack.getItem() instanceof BlockItem blockItem) {
                lines.addAll(buildLines(blockItem.getBlock()));
            }
        });
    }

    public static List<Component> buildLines(Block block) {
        List<Component> lines = new ArrayList<>();
        for (String attribute : LucidityConfigs.Generic.BLOCK_TOOLTIP_ATTRIBUTES.getStrings()) {
            appendAttribute(attribute.trim(), block, lines);
        }
        if (!lines.isEmpty()) {
            lines.addFirst(Component.empty());
        }
        return lines;
    }

    private static void appendAttribute(String attribute, Block block, List<Component> lines) {
        BlockState state = block.defaultBlockState();
        BlockPropertiesAccessor properties = (BlockPropertiesAccessor) block.properties();
        switch (attribute) {
            case "mapColorProvider" -> lines.add(entry(attribute,
                    String.format("#%06X", state.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col)));
            case "collidable" -> lines.add(entry(attribute, properties.lucidity$hasCollision()));
            case "soundGroup" -> {
                lines.add(Component.translatable(KEY + attribute));
                SoundType sound = state.getSoundType();
                for (SoundEvent event : List.of(sound.getBreakSound(), sound.getFallSound(), sound.getHitSound(), sound.getPlaceSound(), sound.getStepSound())) {
                    lines.add(Component.literal("-  " + event.location()));
                }
            }
            case "luminance" -> lines.add(entry(attribute, state.getLightEmission()));
            case "resistance" -> lines.add(entry(attribute, block.getExplosionResistance()));
            case "hardness" -> lines.add(entry(attribute, block.defaultDestroyTime()));
            case "toolRequired" -> lines.add(entry(attribute, getTools(block)));
            case "randomTicks" -> lines.add(entry(attribute, state.isRandomlyTicking()));
            case "slipperiness" -> lines.add(entry(attribute, block.getFriction()));
            case "velocityMultiplier" -> lines.add(entry(attribute, block.getSpeedFactor()));
            case "jumpVelocityMultiplier" -> lines.add(entry(attribute, block.getJumpFactor()));
            case "lootTableKey" -> lines.add(entry(attribute,
                    block.getLootTable().map(key -> key.identifier().toString()).orElse("-")));
            case "opaque" -> lines.add(entry(attribute, state.canOcclude()));
            case "isAir" -> lines.add(entry(attribute, state.isAir()));
            case "burnable" -> lines.add(entry(attribute, state.ignitedByLava()));
            case "forceSolid" -> lines.add(entry(attribute, properties.lucidity$forceSolidOn()));
            case "forceNotSolid" -> lines.add(entry(attribute, properties.lucidity$forceSolidOff()));
            case "pistonBehavior" -> lines.add(Component.translatable(KEY + attribute).append(": ")
                    .append(Component.translatable(KEY + "push_reaction." + state.getPistonPushReaction().name().toLowerCase(Locale.ROOT))));
            case "blockBreakParticles" -> lines.add(entry(attribute, state.shouldSpawnTerrainParticles()));
            case "instrument" -> lines.add(entry(attribute, state.instrument().getSerializedName()));
            case "replaceable" -> lines.add(entry(attribute, state.canBeReplaced()));
            case "solidBlockPredicate" -> lines.add(entry(attribute, state.isSolid()));
            case "dynamicBounds" -> lines.add(entry(attribute, block.hasDynamicShape()));
            case "offsetter" -> lines.add(entry(attribute, state.hasOffsetFunction()));
            default -> {
            }
        }
    }

    private static Component entry(String attribute, Object value) {
        return Component.translatable(KEY + attribute).append(": " + value);
    }

    private static List<String> getTools(Block block) {
        List<String> tools = new ArrayList<>();
        block.builtInRegistryHolder().tags().forEach(tag -> {
            String path = tag.location().getPath();
            if (path.startsWith("mineable/")) {
                tools.add(capitalize(path.substring("mineable/".length())));
            } else if (path.startsWith("needs_") && path.endsWith("_tool")) {
                tools.add(capitalize(path.substring("needs_".length(), path.length() - "_tool".length())));
            }
        });
        return tools;
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
    }
}
