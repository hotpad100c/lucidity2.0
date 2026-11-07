package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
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

    public record Item(String label, FeatureCategory category, LucidityGuiTab module) {
        boolean header() {
            return this.category == null && this.module == null;
        }

        Object key() {
            return this.category != null ? this.category : this.module;
        }
    }

    private record Row(Item item, int y, int height) {
    }

    private final List<Row> rows = new ArrayList<>();
    private final Supplier<Object> selected;
    private final Consumer<Item> onClick;

    public ConfigSidebar(int x, int y, int width, int height, List<Item> items, Supplier<Object> selected, Consumer<Item> onClick) {
        super(x, y, width, height);
        this.selected = selected;
        this.onClick = onClick;

        int headers = (int) items.stream().filter(Item::header).count();
        int itemCount = items.size() - headers;
        int top = y + PADDING + SEARCH_HEIGHT + PADDING;
        int rowHeight = Mth.clamp((y + height - PADDING - top - headers * HEADER_HEIGHT) / Math.max(1, itemCount), 12, 18);

        for (Item item : items) {
            int h = item.header() ? HEADER_HEIGHT : rowHeight;
            this.rows.add(new Row(item, top, h));
            top += h;
        }
    }

    public static List<Item> defaultItems() {
        List<Item> items = new ArrayList<>();
        items.add(new Item(LucidityGuiTab.FEATURES.getDisplayName(), null, null));
        for (FeatureCategory category : FeatureCategory.values()) {
            if (!FeatureRegistry.in(category).isEmpty()) {
                items.add(new Item(category.getDisplayName(), category, null));
            }
        }
        items.add(new Item(StringUtils.translate("lucidity.config_gui.modules"), null, null));
        for (LucidityGuiTab tab : LucidityGuiTab.values()) {
            if (tab != LucidityGuiTab.FEATURES) {
                items.add(new Item(tab.getDisplayName(), null, tab));
            }
        }
        return items;
    }

    public static int preferredWidth(List<Item> items, ToIntFunction<String> measure) {
        int width = 0;
        for (Item item : items) {
            width = Math.max(width, measure.applyAsInt(item.label()) + (item.category() != null ? measure.applyAsInt(" 00 / 00") : 0));
        }
        return width + 20;
    }

    private static String count(FeatureCategory category) {
        List<FeatureEntry> entries = FeatureRegistry.in(category);
        long enabled = entries.stream().filter(entry -> entry.toggle().getBooleanValue()).count();
        return enabled + " / " + entries.size();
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

        for (Row row : this.rows) {
            Item item = row.item();
            int textY = row.y() + (row.height() - 8) / 2;

            if (item.header()) {
                this.drawString(ctx, this.x + 6, textY + 1, MUTED_TEXT, item.label());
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
            String count = item.category() != null ? count(item.category()) : null;
            if (count != null && width - 10 - this.getStringWidth(count) - 4 >= 40) {
                countWidth = this.getStringWidth(count) + 4;
                this.drawString(ctx, left + width - countWidth, textY, COUNT_TEXT, count);
            }

            String label = FeatureConfigList.clip(this.textRenderer, item.label(), width - 10 - countWidth);
            this.drawStringWithShadow(ctx, left + 6, textY, isSelected ? accent : TEXT, label);
        }
    }

    private boolean isOver(Row row, int mouseX, int mouseY) {
        return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= row.y() && mouseY < row.y() + row.height();
    }

    @Override
    protected boolean onMouseClickedImpl(MouseButtonEvent click, boolean doubleClick) {
        for (Row row : this.rows) {
            if (!row.item().header() && this.isOver(row, (int) click.x(), (int) click.y())) {
                this.onClick.accept(row.item());
                return true;
            }
        }
        return false;
    }

    public int[] centerOf(Object key) {
        for (Row row : this.rows) {
            if (row.item().key() == key && !row.item().header()) {
                return new int[]{this.x + this.width / 2, row.y() + row.height() / 2};
            }
        }
        return null;
    }
}
