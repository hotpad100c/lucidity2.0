package ml.mypals.lucidity.gui.worldEater;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.config.LucidityConfigs.Generic;
import net.minecraft.ChatFormatting;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import static ml.mypals.lucidity.config.FeatureToggle.WORLD_EATER_MINE_HELPER;

public final class WorldEaterTargetsPanel {
    private static final String KEY = "lucidity.config.world_eater_helper.gui.";
    static final int ICON = 16;
    private static final int MESSAGE_TIME = 4000;
    private static final int MAX_RULE_LENGTH = 256;
    private static final int FIELD_HEIGHT = 16;
    private static final int RESULT_HEIGHT = 18;
    private static final int TOOLTIP_WIDTH = 220;
    private static final int TOOLTIP_LINES = 12;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int ADDED_COLOR = 0xFF8EC28B;
    private static final int INFO_COLOR = 0xFFA0A0A0;
    private static final int INVALID_COLOR = 0xFFFF8080;
    private static final int RESULTS_BACKGROUND = 0x70000000;
    private static final int HOVER_COLOR = 0x30FFFFFF;
    private static final int MISSING_ICON_COLOR = 0xFF3A3F47;

    private static String query = "";

    private final GuiBase screen;
    private final Supplier<? extends WidgetListConfigOptionsBase<?, ?>> list;
    private final Map<String, TargetRule> rules = new HashMap<>();
    private TextFieldWrapper<GuiTextFieldGeneric> search;
    private List<Result> results = List.of();
    private String resultsQuery;
    private boolean resultsTagsLoaded;
    private int scroll;
    private boolean active;
    private int x;
    private int y;
    private int width;
    private int resultsTop;
    private int resultsHeight;
    private List<String> tooltip;
    private int tooltipX;
    private int tooltipY;

    private record Result(String rule, String name, List<Block> blocks, boolean tag, int score) {
    }

    public WorldEaterTargetsPanel(GuiBase screen, Supplier<? extends WidgetListConfigOptionsBase<?, ?>> list) {
        this.screen = screen;
        this.list = list;
    }

    static String text(String key, Object... args) {
        return StringUtils.translate(KEY + key, args);
    }

    public static List<String> targets() {
        return Generic.WORLD_EATER_MINE_HELPER_TARGETS.getStrings();
    }

    public List<ConfigOptionWrapper> listEntries() {
        List<ConfigOptionWrapper> entries = new ArrayList<>();
        entries.add(new ConfigOptionWrapper(new TargetToolbarConfig(this)));
        List<String> strings = targets();
        for (int i = 0; i < strings.size(); i++) {
            entries.add(new ConfigOptionWrapper(new TargetRowConfig(i, strings.get(i), this)));
        }
        return entries;
    }

    static String stateLabel() {
        boolean enabled = WORLD_EATER_MINE_HELPER.getBooleanValue();
        return (enabled ? GuiBase.TXT_GREEN : GuiBase.TXT_RED) + text(enabled ? "enabled" : "disabled") + GuiBase.TXT_RST;
    }

    void toggleEnabled() {
        WORLD_EATER_MINE_HELPER.toggleBooleanValue();
        LucidityConfigs.saveToFile();
        this.screen.initGui();
    }

    void exportToClipboard() {
        Generic.EXPORT_WORLD_EATER_MINE_HELPER_TARGETS.exportToClipboard();
        this.screen.addMessage(Message.MessageType.SUCCESS, MESSAGE_TIME, "lucidity.config.selective_rendering.export_success");
    }

    void importFromClipboard() {
        this.list.get().applyPendingModifications();
        if (Generic.EXPORT_WORLD_EATER_MINE_HELPER_TARGETS.importFromClipboard(null)) {
            LucidityConfigs.saveToFile();
            this.screen.initGui();
            this.screen.addMessage(Message.MessageType.SUCCESS, MESSAGE_TIME, "lucidity.config.selective_rendering.import_success");
        } else {
            this.screen.addMessage(Message.MessageType.WARNING, MESSAGE_TIME, "lucidity.config.selective_rendering.import_fail");
        }
    }

    public void init(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.active = true;
        this.resultsQuery = null;

        String add = text("add");
        int addWidth = this.screen.getStringWidth(add) + 10;
        GuiTextFieldGeneric field = new GuiTextFieldGeneric(x, y + 1, width - addWidth - 2, FIELD_HEIGHT, this.screen.font);
        field.setMaxLength(MAX_RULE_LENGTH);
        field.setValue(query);
        field.setHint(Component.literal(this.fit(text("search_hint"), width - addWidth - 10)).withStyle(ChatFormatting.DARK_GRAY));
        this.search = this.screen.addTextField(field, null);
        this.screen.addButton(new ButtonGeneric(x + width - addWidth, y, addWidth, FIELD_HEIGHT + 2, add, text("add_hint")),
                (button, mouseButton) -> this.addTyped());

        this.resultsTop = y + FIELD_HEIGHT + 16;
        this.resultsHeight = Math.max(RESULT_HEIGHT + 2, y + height - this.resultsTop);
    }

    public void close() {
        this.active = false;
        this.search = null;
        this.tooltip = null;
    }

    public void focusSearch() {
        if (this.search != null) {
            this.search.setFocused(true);
        }
    }

    TargetRule rule(String raw) {
        if (this.rules.size() > 256) {
            this.rules.clear();
        }
        return this.rules.computeIfAbsent(raw, TargetRule::parse);
    }

    private static String canonical(TargetRule rule, String raw) {
        return rule.valid() ? rule.target() + rule.states() : TargetRule.normalize(raw);
    }

    public boolean add(String raw) {
        String value = TargetRule.normalize(raw);
        if (value.isEmpty()) {
            return false;
        }
        String key = canonical(this.rule(value), value);
        List<String> strings = new ArrayList<>(targets());
        for (String existing : strings) {
            if (canonical(this.rule(existing), existing).equalsIgnoreCase(key)) {
                this.message(Message.MessageType.INFO, "duplicate", value);
                return false;
            }
        }
        this.list.get().applyPendingModifications();
        strings.add(value);
        apply(strings);
        this.screen.initGui();
        this.list.get().getScrollbar().setValue(Integer.MAX_VALUE);
        this.list.get().refreshEntries();
        this.message(Message.MessageType.SUCCESS, "added", value);
        return true;
    }

    public void remove(int index) {
        this.list.get().applyPendingModifications();
        List<String> strings = new ArrayList<>(targets());
        if (index < 0 || index >= strings.size()) {
            return;
        }
        strings.remove(index);
        apply(strings);
        this.screen.initGui();
    }

    void set(int index, String raw) {
        String value = raw.trim();
        List<String> strings = new ArrayList<>(targets());
        if (value.isEmpty() || index < 0 || index >= strings.size() || value.equals(strings.get(index))) {
            return;
        }
        strings.set(index, value);
        apply(strings);
    }

    private static void apply(List<String> strings) {
        Generic.WORLD_EATER_MINE_HELPER_TARGETS.setStrings(strings);
        LucidityConfigs.saveToFile();
    }

    private void addTyped() {
        if (this.search == null) {
            return;
        }
        String typed = this.search.textField().getValue().trim();
        if (typed.isEmpty()) {
            return;
        }
        if (this.rule(typed).valid()) {
            this.add(typed);
        } else if (!this.results.isEmpty()) {
            this.add(this.results.getFirst().rule());
        } else {
            this.message(Message.MessageType.WARNING, "invalid_rule", typed);
        }
    }

    private void updateResults() {
        String typed = this.search.textField().getValue();
        query = typed;
        String needle = typed.trim().toLowerCase(Locale.ROOT);
        boolean tagsLoaded = TargetRule.tagsLoaded();
        if (needle.equals(this.resultsQuery) && tagsLoaded == this.resultsTagsLoaded) {
            return;
        }
        this.resultsQuery = needle;
        this.resultsTagsLoaded = tagsLoaded;
        this.scroll = 0;

        boolean tagsOnly = needle.startsWith("#");
        String term = tagsOnly ? needle.substring(1) : needle;
        int bracket = term.indexOf('[');
        if (bracket >= 0) {
            term = term.substring(0, bracket);
        }
        String tagTerm = term;
        List<Result> found = new ArrayList<>();

        if (!tagsOnly) {
            for (Block block : BuiltInRegistries.BLOCK) {
                if (block.defaultBlockState().isAir()) {
                    continue;
                }
                String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                String name = block.getName().getString();
                int score = score(id, name, term);
                if (score >= 0) {
                    found.add(new Result(id, name, List.of(block), false, score));
                }
            }
        }

        BuiltInRegistries.BLOCK.getTags().forEach(named -> {
            String id = "#" + named.key().location();
            int score = score(id.substring(1), id, tagTerm);
            if (score >= 0) {
                found.add(new Result(id, id, members(named), true, score));
            }
        });

        found.sort(Comparator.comparingInt(Result::score).thenComparing(Result::tag).thenComparing(Result::rule));
        this.results = found;
    }

    private static List<Block> members(HolderSet.Named<Block> named) {
        return named.stream().map(Holder::value).toList();
    }

    private static int score(String id, String name, String term) {
        if (term.isEmpty()) {
            return 3;
        }
        String path = id.substring(id.indexOf(':') + 1);
        if (path.equals(term) || id.equals(term)) {
            return 0;
        }
        if (path.startsWith(term) || id.startsWith(term)) {
            return 1;
        }
        if (id.contains(term) || name.toLowerCase(Locale.ROOT).contains(term)) {
            return 2;
        }
        return -1;
    }

    private boolean contains(String rule) {
        String key = canonical(this.rule(rule), rule);
        for (String existing : targets()) {
            if (canonical(this.rule(existing), existing).equalsIgnoreCase(key)) {
                return true;
            }
        }
        return false;
    }

    private int visibleRows() {
        return Math.max(0, (this.resultsHeight - 2) / RESULT_HEIGHT);
    }

    private int maxScroll() {
        return Math.max(0, this.results.size() - this.visibleRows());
    }

    public void draw(GuiContext ctx, int mouseX, int mouseY) {
        if (!this.active || this.search == null) {
            this.tooltip = null;
            return;
        }
        this.updateResults();

        String hint = TargetRule.tagsLoaded() ? text("results", this.results.size()) : text("tags_not_loaded");
        this.screen.drawString(ctx, this.fit(hint, this.width), this.x, this.y + FIELD_HEIGHT + 5, INFO_COLOR);

        RenderUtils.drawRect(ctx, this.x, this.resultsTop, this.width, this.resultsHeight, RESULTS_BACKGROUND);
        if (this.results.isEmpty()) {
            String empty = this.fit(text("no_results"), this.width - 8);
            this.screen.drawString(ctx, empty, this.x + (this.width - this.screen.getStringWidth(empty)) / 2,
                    this.resultsTop + (this.resultsHeight - this.screen.fontHeight) / 2, INFO_COLOR);
        }

        int rows = this.visibleRows();
        int textWidth = this.width - ICON - 10;
        for (int row = 0; row < rows; row++) {
            int index = this.scroll + row;
            if (index >= this.results.size()) {
                break;
            }
            Result result = this.results.get(index);
            int rowY = this.resultsTop + 1 + row * RESULT_HEIGHT;
            boolean hovered = mouseX >= this.x && mouseX < this.x + this.width - 3 && mouseY >= rowY && mouseY < rowY + RESULT_HEIGHT;
            if (hovered) {
                RenderUtils.drawRect(ctx, this.x, rowY, this.width - 3, RESULT_HEIGHT, HOVER_COLOR);
            }
            drawLeadIcon(ctx, result.blocks(), this.x + 2, rowY + 1);

            boolean added = this.contains(result.rule());
            String detail = added ? text("added_mark") : result.tag() ? text("block_count", result.blocks().size()) : result.rule();
            String name = this.fit(result.name(), textWidth);
            int detailWidth = Math.min(this.screen.getStringWidth(detail), Math.max(0, textWidth - this.screen.getStringWidth(name) - 6));
            int textY = rowY + (RESULT_HEIGHT - this.screen.fontHeight) / 2 + 1;
            this.screen.drawStringWithShadow(ctx, name, this.x + ICON + 6, textY, added ? ADDED_COLOR : NAME_COLOR);
            this.screen.drawString(ctx, this.fit(detail, detailWidth), this.x + this.width - 5 - detailWidth, textY, added ? ADDED_COLOR : INFO_COLOR);

            if (hovered) {
                this.showTooltip(result.tag() ? this.describe(this.rule(result.rule())) : List.of(result.name(), "§7" + result.rule()), mouseX, mouseY);
            }
        }

        int max = this.maxScroll();
        if (max > 0) {
            int track = this.resultsHeight - 2;
            int thumb = Math.max(8, track * rows / this.results.size());
            int thumbY = this.resultsTop + 1 + (track - thumb) * this.scroll / max;
            RenderUtils.drawRect(ctx, this.x + this.width - 3, thumbY, 2, thumb, HOVER_COLOR);
        }
    }

    public void drawTooltip(GuiContext ctx) {
        if (this.tooltip != null) {
            RenderUtils.drawHoverText(ctx, this.tooltipX, this.tooltipY, this.tooltip);
            this.tooltip = null;
        }
    }

    void showTooltip(List<String> lines, int mouseX, int mouseY) {
        this.tooltip = lines;
        this.tooltipX = mouseX;
        this.tooltipY = mouseY;
    }

    List<String> describe(TargetRule rule) {
        List<String> lines = new ArrayList<>();
        switch (rule.kind()) {
            case INVALID -> lines.add("§c" + text("invalid"));
            case ANY -> lines.add(text("any"));
            case BLOCK -> lines.add(rule.blocks().getFirst().getName().getString() + " §7" + rule.target());
            case TAG -> {
                lines.add(rule.target() + " §7" + text("block_count", rule.blocks().size()));
                if (rule.blocks().isEmpty()) {
                    lines.add("§7" + text(TargetRule.tagsLoaded() ? "empty_tag" : "tags_not_loaded"));
                }
                this.wrapNames(rule.blocks(), lines);
            }
        }
        if (!rule.states().isEmpty()) {
            lines.add("§7" + text("states", rule.states()));
        }
        return lines;
    }

    private void wrapNames(List<Block> blocks, List<String> lines) {
        StringBuilder line = new StringBuilder();
        int start = lines.size();
        for (int i = 0; i < blocks.size(); i++) {
            String name = blocks.get(i).getName().getString() + (i + 1 < blocks.size() ? ", " : "");
            if (!line.isEmpty() && this.screen.getStringWidth(line + name) > TOOLTIP_WIDTH) {
                if (lines.size() - start == TOOLTIP_LINES - 1) {
                    lines.add("§7" + text("more", blocks.size() - i));
                    return;
                }
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(name);
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
    }

    static void drawLeadIcon(GuiContext ctx, List<Block> blocks, int x, int y) {
        if (blocks.isEmpty()) {
            drawMissing(ctx, x, y, "?");
            return;
        }
        drawBlock(ctx, blocks.get((int) (Util.getMillis() / 1000 % blocks.size())), x, y);
    }

    static void drawBlock(GuiContext ctx, Block block, int x, int y) {
        ItemStack stack = iconOf(block);
        if (stack.isEmpty()) {
            String initial = block.getName().getString();
            drawMissing(ctx, x, y, initial.isEmpty() ? "?" : initial.substring(0, 1));
        } else {
            ctx.getGuiGraphics().fakeItem(stack, x, y);
        }
    }

    private static void drawMissing(GuiContext ctx, int x, int y, String label) {
        RenderUtils.drawRect(ctx, x + 1, y + 1, ICON - 2, ICON - 2, MISSING_ICON_COLOR);
        RenderUtils.renderText(ctx, x + 5, y + 4, INFO_COLOR, label);
    }

    private static ItemStack iconOf(Block block) {
        if (block.asItem() != Items.AIR) {
            return new ItemStack(block);
        }
        FluidState fluid = block.defaultBlockState().getFluidState();
        return fluid.isEmpty() ? ItemStack.EMPTY : new ItemStack(fluid.getType().getBucket());
    }

    void drawStrip(GuiContext ctx, TargetRule rule, int x, int y, int width) {
        int textY = y + (ICON - this.screen.fontHeight) / 2 + 1;
        if (rule.kind() != TargetRule.Kind.TAG || rule.blocks().isEmpty()) {
            String label = switch (rule.kind()) {
                case INVALID -> text("invalid");
                case ANY -> text("any");
                case BLOCK -> rule.blocks().getFirst().getName().getString();
                case TAG -> text(TargetRule.tagsLoaded() ? "empty_tag" : "tags_not_loaded");
            };
            this.screen.drawString(ctx, this.fit(label, width), x, textY, rule.valid() ? INFO_COLOR : INVALID_COLOR);
            return;
        }

        List<Block> blocks = rule.blocks();
        int fits = Math.max(0, width / (ICON + 1));
        int shown = blocks.size() <= fits ? blocks.size() : Math.max(0, fits - 1);
        for (int i = 0; i < shown; i++) {
            drawBlock(ctx, blocks.get(i), x + i * (ICON + 1), y);
        }
        if (shown < blocks.size()) {
            String more = "+" + (blocks.size() - shown);
            this.screen.drawString(ctx, this.fit(more, width - shown * (ICON + 1)), x + shown * (ICON + 1) + 1, textY, INFO_COLOR);
        }
    }

    public boolean onMouseClicked(double mouseX, double mouseY) {
        if (!this.active || mouseX < this.x || mouseX >= this.x + this.width - 3 || mouseY < this.resultsTop + 1) {
            return false;
        }
        int row = (int) (mouseY - this.resultsTop - 1) / RESULT_HEIGHT;
        int index = this.scroll + row;
        if (row >= this.visibleRows() || index >= this.results.size()) {
            return false;
        }
        Result result = this.results.get(index);
        if (!this.contains(result.rule())) {
            this.add(result.rule());
        }
        return true;
    }

    public boolean onMouseScrolled(double mouseX, double mouseY, double amount) {
        if (!this.active || amount == 0 || mouseX < this.x || mouseX >= this.x + this.width
                || mouseY < this.resultsTop || mouseY >= this.resultsTop + this.resultsHeight) {
            return false;
        }
        this.scroll = Math.clamp(this.scroll - (int) Math.signum(amount) * 3L, 0, this.maxScroll());
        return true;
    }

    public boolean onKeyTyped(KeyEvent input) {
        if (this.search == null || !this.search.isFocused()) {
            return false;
        }
        int key = input.key();
        if (key == InputConstants.KEY_ESCAPE) {
            return false;
        }
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
            this.addTyped();
            return true;
        }
        return this.search.onKeyTyped(input);
    }

    public boolean onCharTyped(CharacterEvent input) {
        return this.search != null && this.search.isFocused() && this.search.onCharTyped(input);
    }

    public int[] resultCenter(String rule) {
        for (int row = 0; row < this.visibleRows() && this.scroll + row < this.results.size(); row++) {
            if (this.results.get(this.scroll + row).rule().equals(rule)) {
                return new int[]{this.x + this.width / 2, this.resultsTop + 1 + row * RESULT_HEIGHT + RESULT_HEIGHT / 2};
            }
        }
        return null;
    }

    public int[] searchCenter() {
        GuiTextFieldGeneric field = this.search.textField();
        return new int[]{field.getX() + field.getWidth() / 2, field.getY() + field.getHeight() / 2};
    }

    private String fit(String line, int width) {
        return this.screen.font.plainSubstrByWidth(line, Math.max(0, width));
    }

    private void message(Message.MessageType type, String key, Object... args) {
        this.screen.addMessage(type, MESSAGE_TIME, KEY + key, args);
    }
}
