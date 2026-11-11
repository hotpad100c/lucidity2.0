package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigBoolean;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.gui.LucidityGuiTab;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public final class ConfigSidebar extends WidgetBase {
    public static final int SEARCH_HEIGHT = 16;
    private static final int HEADER_HEIGHT = 12;
    private static final int PADDING = 4;
    private static final int BACKGROUND = 0x50000000;
    private static final int BORDER = 0xFF262A33;
    private static final int HOVER_BACKGROUND = 0x30FFFFFF;
    private static final int TEXT = 0xFFECECEC;
    private static final int MUTED_TEXT = 0xFF8D939E;
    private static final int COUNT_TEXT = 0xFFA8ADB5;
    private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/button"),
            Identifier.withDefaultNamespace("widget/button_disabled"),
            Identifier.withDefaultNamespace("widget/button_highlighted"));

    public record Item(String label, Object key) {
        public static Item header(String label) {
            return new Item(label, null);
        }

        boolean header() {
            return this.key == null;
        }
    }

    private record Row(Item item, int y, int height) {
    }

    private final List<Row> rows = new ArrayList<>();
    private final Supplier<Object> selected;
    private final Consumer<Item> onClick;
    private final int top;
    private final int maxScroll;
    private int scroll;
    private Object lastSelected;

    public ConfigSidebar(int x, int y, int width, int height, List<Item> items, Supplier<Object> selected, Consumer<Item> onClick) {
        super(x, y, width, height);
        this.selected = selected;
        this.onClick = onClick;

        int headers = (int) items.stream().filter(Item::header).count();
        int itemCount = items.size() - headers;
        this.top = y + PADDING + SEARCH_HEIGHT + PADDING;
        int rowHeight = Mth.clamp((y + height - PADDING - this.top - headers * HEADER_HEIGHT) / Math.max(1, itemCount), 12, 18);

        int rowY = this.top;
        for (Item item : items) {
            int h = item.header() ? HEADER_HEIGHT : rowHeight;
            this.rows.add(new Row(item, rowY, h));
            rowY += h;
        }
        this.maxScroll = Math.max(0, rowY - (y + height - PADDING));
    }

    public static List<Item> defaultItems() {
        List<Item> items = new ArrayList<>();
        items.add(Item.header(LucidityGuiTab.FEATURES.getDisplayName()));
        for (FeatureCategory category : FeatureCategory.values()) {
            if (!FeatureRegistry.in(category).isEmpty()) {
                items.add(new Item(category.getDisplayName(), category));
            }
        }
        items.add(Item.header(StringUtils.translate("lucidity.config_gui.modules")));
        for (LucidityGuiTab tab : LucidityGuiTab.values()) {
            if (tab != LucidityGuiTab.FEATURES) {
                items.add(new Item(tab.getDisplayName(), tab));
            }
        }
        return items;
    }

    public static List<Item> allModsItems(MalilibMods mods) {
        List<Item> items = new ArrayList<>();
        for (MalilibMods.Mod mod : mods.mods()) {
            items.add(Item.header(mod.name()));
            for (FeatureCategory category : mod.features()) {
                items.add(new Item(category.getDisplayName(), category));
            }
            for (MalilibMods.Category category : mod.categories()) {
                items.add(new Item(category.label(), category));
            }
        }
        return items;
    }

    public static int preferredWidth(List<Item> items, ToIntFunction<String> measure) {
        int width = 0;
        for (Item item : items) {
            String count = item.header() ? null : count(item.key());
            String total = count == null ? null : count.substring(count.indexOf(" / ") + 3);
            width = Math.max(width, measure.applyAsInt(item.label()) + (total == null ? 0 : measure.applyAsInt(" " + total + " / " + total)));
        }
        return width + 20;
    }

    private static String count(Object key) {
        if (key instanceof FeatureCategory category) {
            List<FeatureEntry> entries = FeatureRegistry.in(category);
            long enabled = entries.stream().filter(entry -> entry.toggle().getBooleanValue()).count();
            return enabled + " / " + entries.size();
        }
        List<IConfigBase> configs = switch (key) {
            case MalilibMods.Category category -> category.configs();
            case LucidityGuiTab.EXPLOSION_VISUALIZER -> FeatureRegistry.EXPLOSION_VISUALIZER;
            case LucidityGuiTab.WORLD_EATER_HELPER -> List.of(FeatureToggle.WORLD_EATER_MINE_HELPER);
            case LucidityGuiTab.OTHER -> FeatureRegistry.HOTKEYS_AND_OTHER;
            case null, default -> List.of();
        };
        int toggles = 0;
        int enabled = 0;
        for (IConfigBase config : configs) {
            if (config instanceof IConfigBoolean toggle) {
                toggles++;
                if (toggle.getBooleanValue()) {
                    enabled++;
                }
            }
        }
        return toggles == 0 ? null : enabled + " / " + toggles;
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        boolean yacl = LucidityConfigs.Other.YACL_STYLE.getBooleanValue();
        Object current = this.selected.get();
        int accent = 0xFF000000 | LucidityConfigs.Other.SIDEBAR_SELECTED_COLOR.getIntegerValue();
        int selectedBackground = 0x40000000 | (accent & 0xFFFFFF);

        if (!yacl) {
            RenderUtils.drawRect(ctx, this.x, this.y, this.width, this.height, BACKGROUND);
            RenderUtils.drawRect(ctx, this.x + this.width - 1, this.y, 1, this.height, BORDER);
        }

        if (current != this.lastSelected) {
            this.lastSelected = current;
            this.scrollIntoView(current);
        }

        for (Row stored : this.rows) {
            Row row = this.shifted(stored);
            if (row.y() < this.top || row.y() + row.height() > this.y + this.height) {
                continue;
            }
            Item item = row.item();
            int textY = row.y() + (row.height() - 8) / 2;

            if (item.header()) {
                this.drawString(ctx, this.x + 6, textY + 1, MUTED_TEXT, FeatureConfigList.clip(this.textRenderer, item.label(), this.width - 10));
                continue;
            }

            boolean isSelected = item.key() == current;
            boolean hovered = this.isOver(row, mouseX, mouseY);
            int left = this.x + 2;
            int width = this.width - 5;

            if (yacl) {
                ctx.blitSprite(RenderPipelines.GUI_TEXTURED, BUTTON_SPRITES.get(true, isSelected || hovered), left, row.y(), width, row.height());
            } else if (isSelected) {
                RenderUtils.drawRect(ctx, left, row.y(), width, row.height(), selectedBackground);
                RenderUtils.drawRect(ctx, left, row.y(), 2, row.height(), accent);
            } else if (hovered) {
                RenderUtils.drawRect(ctx, left, row.y(), width, row.height(), HOVER_BACKGROUND);
            }

            int countWidth = 0;
            String count = count(item.key());
            if (count != null && width - 10 - this.getStringWidth(count) - 4 >= 40) {
                countWidth = this.getStringWidth(count) + 4;
                this.drawString(ctx, left + width - countWidth, textY, COUNT_TEXT, count);
            }

            String label = FeatureConfigList.clip(this.textRenderer, item.label(), width - 10 - countWidth);
            this.drawStringWithShadow(ctx, left + 6, textY, isSelected ? accent : TEXT, label);
        }

        if (this.maxScroll > 0) {
            int track = this.y + this.height - PADDING - this.top;
            int thumb = Math.max(10, track * track / (track + this.maxScroll));
            int thumbY = this.top + (track - thumb) * this.scroll / this.maxScroll;
            RenderUtils.drawRect(ctx, this.x + this.width - 3, thumbY, 2, thumb, HOVER_BACKGROUND);
        }
    }

    private Row shifted(Row row) {
        return this.scroll == 0 ? row : new Row(row.item(), row.y() - this.scroll, row.height());
    }

    private void scrollIntoView(Object key) {
        for (Row row : this.rows) {
            if (!row.item().header() && row.item().key() == key) {
                int bottom = this.y + this.height - PADDING;
                if (row.y() - this.scroll < this.top) {
                    this.setScroll(row.y() - this.top - HEADER_HEIGHT);
                } else if (row.y() + row.height() - this.scroll > bottom) {
                    this.setScroll(row.y() + row.height() - bottom);
                }
                return;
            }
        }
    }

    private void setScroll(int value) {
        this.scroll = Mth.clamp(value, 0, this.maxScroll);
    }

    private boolean isOver(Row row, int mouseX, int mouseY) {
        return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= row.y() && mouseY < row.y() + row.height()
                && row.y() >= this.top && mouseY >= this.top && mouseY < this.y + this.height;
    }

    @Override
    protected boolean onMouseClickedImpl(MouseButtonEvent click, boolean doubleClick) {
        for (Row row : this.rows) {
            Row shown = this.shifted(row);
            if (!row.item().header() && this.isOver(shown, (int) click.x(), (int) click.y())) {
                this.onClick.accept(row.item());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean onMouseScrolledImpl(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.maxScroll == 0 || verticalAmount == 0) {
            return false;
        }
        this.setScroll(this.scroll - (int) Math.signum(verticalAmount) * 3 * HEADER_HEIGHT);
        return true;
    }

    public int[] centerOf(Object key) {
        for (Row stored : this.rows) {
            if (stored.item().key() == key && !stored.item().header()) {
                this.scrollIntoView(key);
                Row row = this.shifted(stored);
                return new int[]{this.x + this.width / 2, row.y() + row.height() / 2};
            }
        }
        return null;
    }
}
