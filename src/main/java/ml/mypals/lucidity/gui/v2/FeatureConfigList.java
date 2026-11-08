package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigStringList;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.gui.LucidityGuiConfigs.ConfigImportExportButtons;
import ml.mypals.lucidity.gui.LucidityGuiConfigs.ExportableConfigStringList;
import ml.mypals.lucidity.gui.LucidityGuiConfigs.WidgetImportExportButtons;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class FeatureConfigList extends WidgetListConfigOptions {
    static final int MOD_HEIGHT = 24;
    static final int SECTION_HEIGHT = 18;
    static final int FEATURE_HEIGHT = 26;
    static final int SETTING_HEIGHT = 22;
    private static final int INDENT = 14;
    private static final int COLUMN_GAP = 12;
    private static final int MIN_COLUMN_WIDTH = 220;
    private static final int GROUP_COLOR = 0x66000000;
    private static final int GROUP_BORDER = 0xFF4B5262;
    private static final int HOVER_COLOR = 0x20FFFFFF;
    private static final String ELLIPSIS = "…";

    private Object clickedCategory;
    private int clickedScroll = -1;

    public FeatureConfigList(int x, int y, int width, int height, GuiConfigsBase parent) {
        super(x, y, width, height, 0, 0.f, false, parent);
        this.widgetSearchBar = null;
        this.browserEntriesOffsetY = 0;
    }

    @Override
    public void initGui() {
        int saved = this.savedScroll();
        super.initGui();
        this.scrollBar.setValue(saved);
        this.reCreateListEntryWidgets();
    }

    protected int savedScroll() {
        return FeatureListState.scroll;
    }

    protected void saveScroll(int scroll) {
        FeatureListState.scroll = scroll;
    }

    protected static String filter() {
        return FeatureListState.filter.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    protected Collection<ConfigOptionWrapper> getAllEntries() {
        List<ConfigOptionWrapper> entries = new ArrayList<>();
        for (FeatureCategory category : FeatureCategory.values()) {
            this.addFeatures(entries, category, filter());
        }
        return entries;
    }

    protected void addFeatures(List<ConfigOptionWrapper> entries, FeatureCategory category, String filter) {
        int columns = this.columns();
        List<ConfigOptionWrapper> rows = new ArrayList<>();
        for (FeatureEntry feature : FeatureRegistry.in(category)) {
            List<IConfigBase> shown;

            if (filter.isEmpty() || matches(filter, featureStrings(feature))) {
                shown = FeatureListState.isExpanded(feature.toggle()) ? withListButtons(feature.settings()) : List.of();
            } else {
                shown = withListButtons(feature.settings().stream().filter(setting -> matches(filter, settingStrings(setting))).toList());
                if (shown.isEmpty()) {
                    continue;
                }
            }

            rows.add(FeatureListEntry.feature(feature, !shown.isEmpty()));
            for (int i = 0; i < shown.size(); i++) {
                rows.add(FeatureListEntry.setting(feature, shown.get(i), i % columns));
            }
        }

        if (!rows.isEmpty()) {
            entries.add(FeatureListEntry.section(category, category.getDisplayName()));
            entries.addAll(rows);
        }
    }

    protected void addConfigs(List<ConfigOptionWrapper> entries, Object section, String label, List<IConfigBase> configs,
                              String filter, boolean matchesAll) {
        List<IConfigBase> shown = withListButtons(filter.isEmpty() || matchesAll ? configs
                : configs.stream().filter(config -> matches(filter, settingStrings(config))).toList());
        if (shown.isEmpty()) {
            return;
        }
        int columns = this.columns();
        entries.add(FeatureListEntry.section(section, label));
        for (int i = 0; i < shown.size(); i++) {
            entries.add(FeatureListEntry.config(section, shown.get(i), i % columns));
        }
    }

    private static List<IConfigBase> withListButtons(List<IConfigBase> settings) {
        if (!LucidityConfigs.Other.EXPORTABLE_LIST.getBooleanValue()) {
            return settings;
        }
        List<IConfigBase> all = new ArrayList<>();
        for (IConfigBase setting : settings) {
            all.add(setting);
            if (setting instanceof IConfigStringList list && !(setting instanceof ExportableConfigStringList)) {
                all.add(new ConfigImportExportButtons(list));
            }
        }
        return all;
    }

    private static List<String> featureStrings(FeatureEntry feature) {
        String key = feature.toggle().getName();
        return List.of(key.substring(key.lastIndexOf('.') + 1), feature.toggle().getTranslatedName(), feature.toggle().getComment());
    }

    private static List<String> settingStrings(IConfigBase setting) {
        return List.of(setting.getName(), setting.getConfigGuiDisplayName(), setting.getComment() == null ? "" : setting.getComment());
    }

    protected static boolean matches(String filter, List<String> strings) {
        for (String string : strings) {
            String plain = ChatFormatting.stripFormatting(string);
            if (plain != null && plain.toLowerCase(Locale.ROOT).contains(filter)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected int getBrowserEntryHeightFor(ConfigOptionWrapper entry) {
        if (entry instanceof FeatureListEntry row) {
            return switch (row.kind()) {
                case MOD -> MOD_HEIGHT;
                case SECTION -> SECTION_HEIGHT;
                case FEATURE -> FEATURE_HEIGHT;
                case SETTING -> SETTING_HEIGHT;
            };
        }
        return super.getBrowserEntryHeightFor(entry);
    }

    @Override
    protected void reCreateListEntryWidgets() {
        this.applyPendingModifications();
        if (!this.configsModified) {
            this.wereConfigsModified();
        }
        this.textFields.clear();
        this.listWidgets.clear();
        this.maxVisibleBrowserEntries = 0;

        int usableHeight = this.browserHeight - this.browserPaddingY - this.browserEntriesOffsetY;
        int usedHeight = 0;
        int x = this.posX + 2;
        int y = this.posY + 4 + this.browserEntriesOffsetY;
        int index = this.scrollBar.getValue();
        if (index > 0 && index < this.listContents.size() && this.entry(index).column() > 0) {
            index--;
        }

        while (index < this.listContents.size()) {
            FeatureListEntry entry = this.entry(index);
            int height = this.getBrowserEntryHeightFor(entry);
            if (usedHeight + height > usableHeight) {
                break;
            }

            this.listWidgets.add(this.createListEntryWidget(x, y, index, (index & 1) != 0, entry));
            this.maxVisibleBrowserEntries++;
            index++;

            while (entry.kind() == FeatureListEntry.Kind.SETTING && index < this.listContents.size()
                    && this.entry(index).kind() == FeatureListEntry.Kind.SETTING && this.entry(index).column() > 0) {
                this.listWidgets.add(this.createListEntryWidget(x, y, index, (index & 1) != 0, this.entry(index)));
                this.maxVisibleBrowserEntries++;
                index++;
            }

            usedHeight += height;
            y += height;
        }

        this.scrollBar.setMaxValue(this.listContents.size() - this.maxVisibleBrowserEntries);
        this.saveScroll(this.scrollBar.getValue());
    }

    private FeatureListEntry entry(int index) {
        return (FeatureListEntry) this.listContents.get(index);
    }

    @Override
    protected WidgetConfigOption createListEntryWidget(int x, int y, int listIndex, boolean isOdd, ConfigOptionWrapper wrapper) {
        if (!(wrapper instanceof FeatureListEntry entry)) {
            return super.createListEntryWidget(x, y, listIndex, isOdd, wrapper);
        }
        return switch (entry.kind()) {
            case MOD -> new WidgetModHeader(x, y, this.browserEntryWidth, MOD_HEIGHT, entry, listIndex, this.parent, this);
            case SECTION -> new WidgetFeatureSection(x, y, this.browserEntryWidth, SECTION_HEIGHT, entry, listIndex, this.parent, this);
            case FEATURE -> new WidgetFeatureRow(x, y, this.browserEntryWidth, FEATURE_HEIGHT, entry, listIndex, this.parent, this);
            case SETTING -> this.createSettingWidget(y, listIndex, entry);
        };
    }

    private WidgetConfigOption createSettingWidget(int y, int listIndex, FeatureListEntry row) {
        int columnWidth = this.columnWidth();
        int x = this.posX + 2 + INDENT + row.column() * (columnWidth + COLUMN_GAP);
        int resetWidth = this.getStringWidth(StringUtils.translate("malilib.gui.button.reset.caps")) + 10;
        int configWidth = Mth.clamp(columnWidth * 2 / 5, 80, 180);
        int labelWidth = Math.max(30, columnWidth - 12 - configWidth - resetWidth);

        if (row.getConfig() instanceof ConfigImportExportButtons buttons) {
            return new WidgetImportExportButtons(x, y, columnWidth, SETTING_HEIGHT, labelWidth, configWidth, row, listIndex,
                    this.parent, this, buttons::exportToClipboard, buttons::importFromClipboard) {
                @Override
                public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
                    FeatureConfigList.this.drawGroup(ctx, row, listIndex, this.getY(), this.getHeight(), false);
                    super.render(ctx, mouseX, mouseY, selected);
                }
            };
        }
        return new WidgetFeatureSetting(x, y, columnWidth, SETTING_HEIGHT, labelWidth, configWidth, row, listIndex, this.parent, this);
    }

    private int columns() {
        return this.browserEntryWidth - INDENT >= 2 * MIN_COLUMN_WIDTH + COLUMN_GAP ? 2 : 1;
    }

    private int columnWidth() {
        int columns = this.columns();
        return (this.browserEntryWidth - INDENT - 4 - (columns - 1) * COLUMN_GAP) / columns;
    }

    void drawGroup(GuiContext ctx, FeatureListEntry entry, int listIndex, int y, int height, boolean hovered) {
        if (entry.column() > 0) {
            return;
        }
        int x = this.posX + 2;
        int width = this.browserEntryWidth;

        if (!entry.open()) {
            if (hovered) {
                RenderUtils.drawRect(ctx, x, y, width, height, HOVER_COLOR);
            }
            return;
        }

        RenderUtils.drawRect(ctx, x, y, width, height, GROUP_COLOR);
        RenderUtils.drawRect(ctx, x, y, 1, height, GROUP_BORDER);
        RenderUtils.drawRect(ctx, x + width - 1, y, 1, height, GROUP_BORDER);

        if (entry.kind() == FeatureListEntry.Kind.FEATURE) {
            RenderUtils.drawRect(ctx, x, y, width, 1, GROUP_BORDER);
            RenderUtils.drawRect(ctx, x + INDENT, y + height - 1, width - INDENT * 2, 1, GROUP_BORDER);
        } else if (this.isLastSettingRow(entry, listIndex)) {
            RenderUtils.drawRect(ctx, x, y + height - 1, width, 1, GROUP_BORDER);
        }
    }

    private boolean isLastSettingRow(FeatureListEntry entry, int listIndex) {
        for (int i = listIndex + 1; i < this.listContents.size(); i++) {
            FeatureListEntry next = this.entry(i);
            if (next.kind() != FeatureListEntry.Kind.SETTING || next.feature() != entry.feature()) {
                return true;
            }
            if (next.column() == 0) {
                return false;
            }
        }
        return true;
    }

    public static String clip(Font font, String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width(ELLIPSIS))) + ELLIPSIS;
    }

    public Object currentCategory() {
        int value = this.scrollBar.getValue();
        if (this.clickedCategory != null && value == this.clickedScroll) {
            return this.clickedCategory;
        }
        this.clickedCategory = null;

        Object current = null;
        for (int i = 0; i < this.listContents.size() && (i <= value || current == null); i++) {
            FeatureListEntry entry = this.entry(i);
            if (entry.kind() == FeatureListEntry.Kind.SECTION) {
                current = entry.section();
            } else if (entry.kind() == FeatureListEntry.Kind.MOD) {
                current = null;
            }
        }
        return current;
    }

    public void scrollTo(Object category) {
        for (int i = 0; i < this.listContents.size(); i++) {
            FeatureListEntry entry = this.entry(i);
            if (entry.kind() == FeatureListEntry.Kind.SECTION && entry.section() == category) {
                this.scrollBar.setValue(i > 0 && this.entry(i - 1).kind() == FeatureListEntry.Kind.MOD ? i - 1 : i);
                this.reCreateListEntryWidgets();
                this.clickedCategory = category;
                this.clickedScroll = this.scrollBar.getValue();
                return;
            }
        }
    }

    public boolean hasCategory(Object category) {
        return this.listContents.stream().anyMatch(entry -> entry instanceof FeatureListEntry row
                && row.kind() == FeatureListEntry.Kind.SECTION && row.section() == category);
    }

    public int[] settingsButtonCenter(FeatureToggle toggle) {
        for (WidgetConfigOption widget : this.listWidgets) {
            if (widget instanceof WidgetFeatureRow row && row.toggle() == toggle) {
                return row.settingsButtonCenter();
            }
        }
        return null;
    }

    public int[] configButtonCenter(IConfigBase config) {
        for (WidgetConfigOption widget : this.listWidgets) {
            if (widget instanceof WidgetFeatureSetting setting && setting.config() == config) {
                return setting.buttonCenter();
            }
        }
        return null;
    }

    public int[] openScreenButtonCenter(MalilibMods.Mod mod) {
        for (WidgetConfigOption widget : this.listWidgets) {
            if (widget instanceof WidgetModHeader header && header.mod() == mod) {
                return header.buttonCenter();
            }
        }
        return null;
    }

    public int visibleFeatureCount() {
        return this.visibleRows(FeatureListEntry.Kind.FEATURE);
    }

    public int visibleRows(FeatureListEntry.Kind kind) {
        return (int) this.listContents.stream().filter(entry -> entry instanceof FeatureListEntry row
                && row.kind() == kind && !(row.getConfig() instanceof ConfigImportExportButtons)).count();
    }

    public void refreshFromTop() {
        this.resetScrollbarPosition();
        this.refreshEntries();
    }

    @Override
    public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks) {
        super.drawContents(ctx, mouseX, mouseY, partialTicks);
        if (this.listContents.isEmpty()) {
            String text = StringUtils.translate("lucidity.config_gui.no_results");
            this.drawString(ctx, text, this.posX + (this.browserWidth - this.getStringWidth(text)) / 2, this.posY + 20, 0xFFA8ADB5);
        }
    }
}
