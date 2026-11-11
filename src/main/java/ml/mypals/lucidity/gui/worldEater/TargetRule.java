package ml.mypals.lucidity.gui.worldEater;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

record TargetRule(Kind kind, String target, String states, List<Block> blocks) {
    enum Kind {BLOCK, TAG, ANY, INVALID}

    private static final Set<String> WILDCARDS = Set.of("%", "?", "*", "any");

    static boolean tagsLoaded() {
        return BuiltInRegistries.BLOCK.getTags().findAny().isPresent();
    }

    static String normalize(String raw) {
        return raw.replace(" ", "");
    }

    static TargetRule parse(String raw) {
        String input = normalize(raw);
        int bracket = input.indexOf('[');
        String target = bracket < 0 ? input : input.substring(0, bracket);
        String states = bracket < 0 ? "" : input.substring(bracket);

        TargetRule rule;
        if (WILDCARDS.contains(target.toLowerCase())) {
            rule = new TargetRule(Kind.ANY, target, states, List.of());
        } else if (target.startsWith("#")) {
            Identifier id = Identifier.tryParse(withNamespace(target.substring(1)));
            TagKey<Block> tag = id == null ? null : TagKey.create(Registries.BLOCK, id);
            if (tag == null || tagsLoaded() && BuiltInRegistries.BLOCK.get(tag).isEmpty()) {
                return invalid(target, states);
            }
            List<Block> members = new ArrayList<>();
            for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
                members.add(holder.value());
            }
            rule = new TargetRule(Kind.TAG, "#" + id, states, List.copyOf(members));
        } else {
            Identifier id = Identifier.tryParse(withNamespace(target));
            if (id == null || id.getPath().isEmpty() || !BuiltInRegistries.BLOCK.containsKey(id)) {
                return invalid(target, states);
            }
            rule = new TargetRule(Kind.BLOCK, id.toString(), states, List.of(BuiltInRegistries.BLOCK.getValue(id)));
        }
        return rule.statesValid() ? rule : invalid(target, states);
    }

    private static TargetRule invalid(String target, String states) {
        return new TargetRule(Kind.INVALID, target, states, List.of());
    }

    private static String withNamespace(String id) {
        return id.contains(":") ? id : "minecraft:" + id;
    }

    boolean valid() {
        return this.kind != Kind.INVALID;
    }

    private boolean statesValid() {
        if (this.states.isEmpty()) {
            return true;
        }
        if (!this.states.endsWith("]") || this.states.length() < 3) {
            return false;
        }
        if (this.kind == Kind.TAG && this.blocks.isEmpty()) {
            return true;
        }
        for (String pair : this.states.substring(1, this.states.length() - 1).split(",")) {
            String[] kv = pair.split("=");
            if (kv.length != 2 || !this.acceptsState(kv[0], kv[1])) {
                return false;
            }
        }
        return true;
    }

    private boolean acceptsState(String key, String value) {
        Iterable<Block> candidates = this.kind == Kind.ANY ? BuiltInRegistries.BLOCK : this.blocks;
        for (Block block : candidates) {
            Property<?> property = block.getStateDefinition().getProperty(key);
            if (property != null && property.getValue(value).isPresent()) {
                return true;
            }
        }
        return false;
    }
}
