package ml.mypals.lucidity.features.undoRedo.recorder;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ParsedCommand {
    private record Token(String text, int start, int end) {
    }

    private static final Pattern TOKEN = Pattern.compile("\\S+");

    private final String raw;
    private final List<Token> tokens = new ArrayList<>();
    private final Map<Integer, String> replacements = new TreeMap<>();

    ParsedCommand(String raw) {
        this.raw = raw;
        Matcher matcher = TOKEN.matcher(raw);
        while (matcher.find()) {
            tokens.add(new Token(matcher.group(), matcher.start(), matcher.end()));
        }
    }

    String raw() {
        return raw;
    }

    String name() {
        if (tokens.isEmpty()) return "";
        String name = tokens.getFirst().text();
        return name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;
    }

    int size() {
        return tokens.size();
    }

    String token(int index) {
        return index < tokens.size() ? tokens.get(index).text() : "";
    }

    String[] texts() {
        return tokens.stream().map(Token::text).toArray(String[]::new);
    }

    String from(int index) {
        return index < tokens.size() ? raw.substring(tokens.get(index).start()) : "";
    }

    boolean hasAfter(int index, String text) {
        for (int i = index; i < tokens.size(); i++) {
            if (tokens.get(i).text().equals(text)) return true;
        }
        return false;
    }

    int indexAfter(int index, String text) {
        for (int i = index; i < tokens.size(); i++) {
            if (tokens.get(i).text().equals(text)) return i;
        }
        return -1;
    }

    void pin(int index, BlockPos pos) {
        replacements.put(index, Integer.toString(pos.getX()));
        replacements.put(index + 1, Integer.toString(pos.getY()));
        replacements.put(index + 2, Integer.toString(pos.getZ()));
    }

    String pinned() {
        StringBuilder out = new StringBuilder();
        int copied = 0;
        for (Map.Entry<Integer, String> entry : replacements.entrySet()) {
            Token token = tokens.get(entry.getKey());
            out.append(raw, copied, token.start()).append(entry.getValue());
            copied = token.end();
        }
        return out.append(raw.substring(copied)).toString();
    }
}
