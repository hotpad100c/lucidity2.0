package ml.mypals.lucidity.gui;

import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.lucidity.selectiverendering.config.WidgetModeRow;
import ml.mypals.lucidity.features.blockGlow.GlowConfigs;
import ml.mypals.lucidity.selectiverendering.config.entrypoint.ModConfigs;
import ml.mypals.lucidity.selectiverendering.config.presets.PresetRowConfig;
import ml.mypals.lucidity.selectiverendering.config.presets.WidgetPresetHeader;
import ml.mypals.lucidity.selectiverendering.config.presets.WidgetPresetRow;
import ml.mypals.lucidity.selectiverendering.config.region.GuiRegionConfigs;
import ml.mypals.lucidity.selectiverendering.config.region.RegionConfigHost;
import ml.mypals.lucidity.selectiverendering.config.region.RegionRowConfig;
import ml.mypals.lucidity.selectiverendering.config.region.WidgetRegionRow;
import ml.mypals.lucidity.selectiverendering.config.suggest.SuggestingStringList;
import ml.mypals.lucidity.selectiverendering.config.suggest.WidgetSuggestingList;
import ml.mypals.lucidity.selectiverendering.region.Region;
import fi.dy.masa.malilib.render.GuiContext;
import com.google.common.collect.ImmutableList;
import com.google.gson.*;
import fi.dy.masa.malilib.config.*;
import fi.dy.masa.malilib.config.options.ConfigBase;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.LucidityModInfo;
import ml.mypals.lucidity.config.*;
import ml.mypals.lucidity.gui.imageRendering.ImageRenderingList;
import ml.mypals.lucidity.gui.imageRendering.ImageRenderingPanel;
import ml.mypals.lucidity.gui.multiServerChat.MultiServerChatList;
import ml.mypals.lucidity.gui.multiServerChat.MultiServerChatPanel;
import ml.mypals.lucidity.gui.shaderBypass.ShaderBypassList;
import ml.mypals.lucidity.gui.shaderBypass.ShaderBypassPanel;
import ml.mypals.lucidity.gui.v2.ConfigSidebar;
import ml.mypals.lucidity.gui.v2.FeatureConfigList;
import ml.mypals.lucidity.gui.v2.FeatureListState;
import ml.mypals.lucidity.gui.v2.FeatureRegistry;
import ml.mypals.lucidity.gui.worldEater.WorldEaterTargetList;
import ml.mypals.lucidity.gui.worldEater.WorldEaterTargetsPanel;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class LucidityGuiConfigs extends GuiConfigsBase implements RegionConfigHost {
    public static LucidityGuiConfigs CONFIG_INSTANCE = null;
    private static final int LIST_Y = 30;
    private static final int MARGIN = 10;
    private static final Map<LucidityGuiTab, Integer> MODULE_SCROLL = new EnumMap<>(LucidityGuiTab.class);
    private final ImageRenderingPanel imagePanel = new ImageRenderingPanel(this, () -> this.getListWidget().refreshEntries());
    private final ShaderBypassPanel shaderBypassPanel = new ShaderBypassPanel(this, () -> this.getListWidget().refreshEntries());
    private final WorldEaterTargetsPanel worldEaterPanel = new WorldEaterTargetsPanel(this, this::getListWidget);
    private final MultiServerChatPanel multiServerChatPanel = new MultiServerChatPanel(this, () -> this.getListWidget().refreshEntries());
    private int imageListWidth;
    private WidgetListConfigOptions activeList;
    private ConfigSidebar sidebar;
    private TextFieldWrapper<GuiTextFieldGeneric> searchField;
    private boolean settingsChanged;
    private boolean restoreModuleScroll = true;

    public LucidityGuiConfigs()
    {
        super(
                MARGIN, LIST_Y, LucidityModInfo.MOD_ID, null,
                LucidityModInfo.MOD_ID+".title.configs",
                String.format("%s", LucidityModInfo.VERSION)
        );
        CONFIG_INSTANCE = this;
    }

    public static LucidityGuiTab tab = LucidityGuiTab.FEATURES;

    public LucidityGuiConfigs(int listX, int listY, String modId, Screen parent, String titleKey, Object... args) {
        super(listX, listY, modId, parent, titleKey, args);
    }

    @Override
    protected boolean useKeybindSearch()
    {
        return true;
    }
    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor guiGraphics, int i, int j, float f) {
        if (this.minecraft.level == null) {
            this.extractPanorama(guiGraphics, f);
        }
        this.extractMenuBackground(guiGraphics);
        guiGraphics.blit( RenderPipelines.GUI_TEXTURED,Screen.HEADER_SEPARATOR, 0, this.getListY() - 6, 0.0F, 0.0F, this.width, 2, 32, 2);

        guiGraphics.blit( RenderPipelines.GUI_TEXTURED,Screen.HEADER_SEPARATOR, 0, this.getListY()+this.getBrowserHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
    }

    private int sidebarWidth()
    {
        int configured = LucidityConfigs.Other.SIDEBAR_WIDTH.getIntegerValue();
        if (configured > 0)
        {
            return Mth.clamp(configured, 60, Math.max(60, this.width / 2));
        }
        int preferred = ConfigSidebar.preferredWidth(this.sidebarItems(), this::getStringWidth);
        int imageRoom = this.width - 2 * MARGIN - 6 - 4 - ImageRenderingList.minimumWidth(this) - 100;
        return Mth.clamp(preferred, 60, Math.max(60, Math.min(this.width / 5, imageRoom)));
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.sidebar != null && this.sidebar.getWidth() != this.sidebarWidth())
        {
            this.initGui();
        }
        if (this.searchField != null)
        {
            this.onSearchChanged(this.searchField.textField().getValue());
        }
    }

    @Override
    public void initGui()
    {
        this.imagePanel.commit();

        int sidebarWidth = this.sidebarWidth();
        int listX = MARGIN + sidebarWidth + 6;
        boolean moved = listX != this.getListX() || LIST_Y != this.getListY();
        this.setListPosition(listX, LIST_Y);

        if (moved || (this.view() == LucidityGuiTab.IMAGE_RENDERING && this.imageListWidth != this.getBrowserWidth()))
        {
            this.imageListWidth = this.getBrowserWidth();
            this.reCreateListWidget();
        }

        super.initGui();
        this.clearOptions();

        this.sidebar = this.addWidget(new ConfigSidebar(MARGIN, LIST_Y, sidebarWidth, this.getBrowserHeight(),
                this.sidebarItems(), this::selectedSidebarKey, this::onSidebarClicked));

        GuiTextFieldGeneric search = new GuiTextFieldGeneric(MARGIN + 4, LIST_Y + 4, sidebarWidth - 10, ConfigSidebar.SEARCH_HEIGHT, this.font);
        search.setMaxLength(64);
        search.setValue(FeatureListState.filter());
        String hint = FeatureConfigList.clip(this.font, StringUtils.translate("lucidity.config_gui.search"), sidebarWidth - 18);
        search.setHint(Component.literal(hint).withStyle(ChatFormatting.DARK_GRAY));
        this.searchField = this.addTextField(search, field -> {
            this.onSearchChanged(field.getValue());
            return true;
        });

        if (this.restoreModuleScroll && this.view() != LucidityGuiTab.FEATURES)
        {
            this.getListWidget().getScrollbar().setValue(MODULE_SCROLL.getOrDefault(tab, 0));
            this.getListWidget().refreshEntries();
        }
        this.restoreModuleScroll = false;

        if (this.view() == LucidityGuiTab.IMAGE_RENDERING)
        {
            int panelX = this.getListX() + this.getBrowserWidth() + 4;
            this.imagePanel.init(panelX, this.getListY() + 4, this.width - panelX - MARGIN, this.getBrowserHeight() - 8);
        }
        else
        {
            this.imagePanel.close();
        }

        if (this.view() == LucidityGuiTab.SHADER_BYPASS)
        {
            int panelX = this.getListX() + this.getBrowserWidth() + 8;
            this.shaderBypassPanel.init(panelX, this.getListY() + 4, this.width - panelX - MARGIN, this.getBrowserHeight() - 8);
        }
        else
        {
            this.shaderBypassPanel.close();
        }

        if (this.view() == LucidityGuiTab.WORLD_EATER_HELPER)
        {
            int panelX = this.getListX() + this.getBrowserWidth() + 6;
            this.worldEaterPanel.init(panelX, this.getListY() + 4, this.width - panelX - MARGIN, this.getBrowserHeight() - 8);
        }
        else
        {
            this.worldEaterPanel.close();
        }

        if (this.view() == LucidityGuiTab.MULTI_SERVER_CHAT)
        {
            int panelX = this.getListX() + this.getBrowserWidth() + 8;
            this.multiServerChatPanel.init(panelX, this.getListY() + 4, this.width - panelX - MARGIN, this.getBrowserHeight() - 8);
        }
        else
        {
            this.multiServerChatPanel.close();
        }
    }

    protected LucidityGuiTab view()
    {
        return tab;
    }

    protected List<ConfigSidebar.Item> sidebarItems()
    {
        return ConfigSidebar.defaultItems();
    }

    protected FeatureConfigList createFeatureList(int listX, int listY)
    {
        return new FeatureConfigList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this);
    }

    private Object selectedSidebarKey()
    {
        if (this.view() == LucidityGuiTab.FEATURES && this.activeList instanceof FeatureConfigList list)
        {
            return list.currentCategory();
        }
        return tab;
    }

    private void onSidebarClicked(ConfigSidebar.Item item)
    {
        if (item.key() instanceof LucidityGuiTab module)
        {
            this.switchTab(module);
            return;
        }

        boolean fromModule = this.view() != LucidityGuiTab.FEATURES;
        if (fromModule)
        {
            this.switchTab(LucidityGuiTab.FEATURES);
        }

        if (this.activeList instanceof FeatureConfigList list)
        {
            if ((fromModule || !list.hasCategory(item.key())) && !FeatureListState.filter().isEmpty())
            {
                FeatureListState.setFilter("");
                this.searchField.textField().setValue("");
                list.refreshEntries();
            }
            list.scrollTo(item.key());
        }
    }

    private void onSearchChanged(String text)
    {
        if (text.equals(FeatureListState.filter()))
        {
            return;
        }

        FeatureListState.setFilter(text);

        if (this.view() != LucidityGuiTab.FEATURES && !text.isEmpty())
        {
            this.switchTab(LucidityGuiTab.FEATURES);
            this.searchField.setFocused(true);
        }

        if (this.activeList instanceof FeatureConfigList list)
        {
            list.refreshFromTop();
        }
    }

    private void switchTab(LucidityGuiTab next)
    {
        this.rememberModuleScroll();
        tab = next;
        this.restoreModuleScroll = true;
        this.reCreateListWidget();
        this.initGui();
    }

    @Nullable
    public ConfigSidebar sidebar()
    {
        return this.sidebar;
    }

    public WorldEaterTargetsPanel worldEaterPanel()
    {
        return this.worldEaterPanel;
    }

    @Nullable
    public WorldEaterTargetList worldEaterList()
    {
        return this.activeList instanceof WorldEaterTargetList list ? list : null;
    }

    @Nullable
    public FeatureConfigList featureList()
    {
        return this.activeList instanceof FeatureConfigList list ? list : null;
    }

    @Override
    protected int getBrowserWidth()
    {
        int available = this.width - this.getListX() - MARGIN;
        if (this.view() == LucidityGuiTab.IMAGE_RENDERING)
        {
            int minimum = ImageRenderingList.minimumWidth(this);
            return Math.max(minimum, Math.min(available * 11 / 20, available - 140));
        }
        if (this.view() == LucidityGuiTab.SHADER_BYPASS)
        {
            return Math.max(140, Math.min(available * 2 / 5, available - 160));
        }
        if (this.view() == LucidityGuiTab.WORLD_EATER_HELPER)
        {
            return Math.max(200, Math.min(available * 11 / 20, available - 150));
        }
        if (this.view() == LucidityGuiTab.MULTI_SERVER_CHAT)
        {
            return Math.max(140, Math.min(available * 2 / 5, available - 180));
        }
        return available;
    }

    @Override
    protected int getBrowserHeight()
    {
        return this.height - LIST_Y - 12;
    }

    @Override
    protected int getConfigWidth()
    {
        if (this.view() == LucidityGuiTab.IMAGE_RENDERING)
        {
            int labelWidth = Math.max(
                    this.getStringWidth(ImageRendererConfigs.IMAGER_RENDERING.getConfigGuiDisplayName()),
                    this.getStringWidth(ImageRendererConfigs.PIXELS_PER_BLOCK.getConfigGuiDisplayName()));
            int resetWidth = this.getStringWidth(StringUtils.translate("malilib.gui.button.reset.caps")) + 10;
            return Math.max(ImageRenderingList.MIN_CONFIG_WIDTH, this.getBrowserWidth() - 14 - labelWidth - 12 - resetWidth);
        }
        int labelWidth = 0;
        for (ConfigOptionWrapper wrapper : this.getConfigs())
        {
            if (wrapper.getConfig() != null)
            {
                labelWidth = Math.max(labelWidth, this.getStringWidth(wrapper.getConfig().getConfigGuiDisplayName()));
            }
        }
        int resetWidth = this.getStringWidth(StringUtils.translate("malilib.gui.button.reset.caps")) + 10;
        return Mth.clamp(this.getBrowserWidth() - 14 - labelWidth - 12 - resetWidth, 60, super.getConfigWidth());
    }

    @Override
    public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks)
    {
        super.drawContents(ctx, mouseX, mouseY, partialTicks);
        this.imagePanel.draw(ctx);
        this.shaderBypassPanel.draw(ctx);
        this.worldEaterPanel.draw(ctx, mouseX, mouseY);
        this.multiServerChatPanel.draw(ctx, mouseX, mouseY);
    }

    @Override
    protected void drawHoveredWidget(GuiContext ctx, int mouseX, int mouseY)
    {
        super.drawHoveredWidget(ctx, mouseX, mouseY);
        this.worldEaterPanel.drawTooltip(ctx);
    }

    @Override
    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick)
    {
        if (this.getListWidget() instanceof ImageRenderingList list)
        {
            this.imagePanel.commitUnlessEditing(click.x(), click.y());
            list.releaseFieldFocus();
        }
        if (this.worldEaterPanel.onMouseClicked(click.x(), click.y()) || this.multiServerChatPanel.onMouseClicked(click))
        {
            return true;
        }
        return super.onMouseClicked(click, doubleClick);
    }

    @Override
    public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        return this.worldEaterPanel.onMouseScrolled(mouseX, mouseY, verticalAmount)
                || this.multiServerChatPanel.onMouseScrolled(mouseX, mouseY, verticalAmount)
                || super.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean onKeyTyped(KeyEvent input)
    {
        if (this.searchField != null && this.searchField.isFocused() && input.key() != InputConstants.KEY_ESCAPE)
        {
            this.searchField.onKeyTyped(input);
            return true;
        }
        return this.imagePanel.onKeyTyped(input) || this.worldEaterPanel.onKeyTyped(input)
                || this.multiServerChatPanel.onKeyTyped(input) || super.onKeyTyped(input);
    }

    @Override
    public boolean onCharTyped(CharacterEvent input)
    {
        if (this.searchField != null && this.searchField.isFocused())
        {
            this.searchField.onCharTyped(input);
            return true;
        }
        return this.imagePanel.onCharTyped(input) || this.worldEaterPanel.onCharTyped(input)
                || this.multiServerChatPanel.onCharTyped(input) || super.onCharTyped(input);
    }

    @Override
    public void removed()
    {
        this.rememberModuleScroll();
        this.imagePanel.commit();
        this.imagePanel.close();
        this.shaderBypassPanel.close();
        this.worldEaterPanel.close();
        this.multiServerChatPanel.close();
        boolean unsaved = this.settingsChanged && (this.activeList == null || !this.activeList.wereConfigsModified());
        super.removed();
        if (unsaved)
        {
            this.onSettingsChanged();
        }
        this.settingsChanged = false;
    }

    @Override
    protected void reCreateListWidget()
    {
        if (this.activeList != null && this.activeList.wereConfigsModified())
        {
            this.activeList.applyPendingModifications();
            this.settingsChanged = true;
        }
        super.reCreateListWidget();
    }

    public int listScroll()
    {
        return this.getListWidget().getScrollbar().getValue();
    }

    private void rememberModuleScroll()
    {
        if (this.view() != LucidityGuiTab.FEATURES && this.activeList != null)
        {
            MODULE_SCROLL.put(tab, this.activeList.getScrollbar().getValue());
        }
    }

    @Override
    public void openRegion(RegionRowConfig row)
    {
        GuiBase.openGui(new GuiRegionConfigs(new LucidityGuiConfigs(), row));
    }
    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        return switch (this.view())
        {
            case FEATURES -> List.of();
            case EXPLOSION_VISUALIZER -> ConfigOptionWrapper.createFor(FeatureRegistry.EXPLOSION_VISUALIZER);
            case SELECTIVE_RENDERING -> ModConfigs.buildFullConfigList();
            case WORLD_EATER_HELPER -> this.worldEaterPanel.listEntries();
            case BLOCK_GLOW -> GlowConfigs.buildConfigList();
            case IMAGE_RENDERING -> this.imagePanel.listEntries();
            case SHADER_BYPASS -> this.shaderBypassPanel.listEntries();
            case MULTI_SERVER_CHAT -> this.multiServerChatPanel.listEntries();
            case OTHER -> ConfigOptionWrapper.createFor(FeatureRegistry.HOTKEYS_AND_OTHER);
        };
    }

    @Override
    protected WidgetListConfigOptions createListWidget(int listX, int listY) {
        this.activeList = this.createList(listX, listY);
        return this.activeList;
    }

    private WidgetListConfigOptions createList(int listX, int listY) {
        if (this.view() == LucidityGuiTab.FEATURES) {
            return this.createFeatureList(listX, listY);
        }
        if (this.view() == LucidityGuiTab.IMAGE_RENDERING) {
            return new ImageRenderingList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this.getConfigWidth(), this);
        }
        if (this.view() == LucidityGuiTab.WORLD_EATER_HELPER) {
            return new WorldEaterTargetList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this.getConfigWidth(), this);
        }
        if (this.view() == LucidityGuiTab.MULTI_SERVER_CHAT) {
            return new MultiServerChatList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this.getConfigWidth(), this, this.multiServerChatPanel);
        }
        if (this.view() == LucidityGuiTab.SHADER_BYPASS) {
            return new ShaderBypassList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this.getConfigWidth(), this);
        }
        return new WidgetListConfigOptions(listX, listY,
                this.getBrowserWidth(), this.getBrowserHeight(),
                this.getConfigWidth(), 0.f, this.useKeybindSearch(), this) {

            @Override
            protected WidgetConfigOption createListEntryWidget(int x, int y, int listIndex,
                                                               boolean isOdd, ConfigOptionWrapper entry) {

                if (entry.getType() == ConfigOptionWrapper.Type.CONFIG
                        && entry.getConfig() instanceof ConfigImportExportButtons ioButtons) {

                    return new WidgetImportExportButtons(
                            x, y,
                            this.width, 22,
                            this.maxLabelWidth,
                            this.configWidth,
                            entry, listIndex,
                            this.parent, this,
                            ioButtons::exportToClipboard,
                            ioButtons::importFromClipboard
                    );
                }

                if (entry.getType() == ConfigOptionWrapper.Type.LABEL
                        && ModConfigs.presetsHeading().equals(entry.getLabel())) {
                    return new WidgetPresetHeader(x, y, this.browserEntryWidth, this.browserEntryHeight,
                            this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
                }

                if (entry.getConfig() instanceof SuggestingStringList) {
                    return new WidgetSuggestingList(x, y, this.browserEntryWidth, this.browserEntryHeight,
                            this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
                }

                if (entry.getConfig() instanceof RegionRowConfig) {
                    return new WidgetRegionRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                            this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
                }

                if (entry.getConfig() instanceof PresetRowConfig) {
                    return new WidgetPresetRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                            this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
                }

                if (entry.getConfig() instanceof ModConfigs.ModeConfig) {
                    return new WidgetModeRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                            this.maxLabelWidth, this.configWidth, entry, listIndex, this.parent, this);
                }

                return super.createListEntryWidget(x, y, listIndex, isOdd, entry);
            }

            @Override
            public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks) {
                super.drawContents(ctx, mouseX, mouseY, partialTicks);

                for (WidgetConfigOption widget : this.listWidgets) {
                    if (widget instanceof WidgetModeRow row) {
                        row.drawOpenDropdown(ctx, mouseX, mouseY);
                    }
                }
            }
        };
    }

    public static class ConfigImportExportButtons extends ConfigBase<ConfigImportExportButtons> implements IConfigBoolean {

        private final IConfigStringList  target;
        public ConfigImportExportButtons(IConfigStringList target) {
            //super(ConfigType.BOOLEAN, target.getName() + "_io", "", "", "");
            super(ConfigType.BOOLEAN, "", "", "", "");
            this.target = target;
        }
        public void exportToClipboard() {
            JsonArray arr = new JsonArray();
            for (String s : this.target.getStrings()) {
                arr.add(new JsonPrimitive(s));
            }
            Minecraft.getInstance().keyboardHandler.setClipboard(arr.toString());
        }

        public boolean importFromClipboard(Void v) {
            String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard().trim();
            try {
                JsonElement element = JsonParser.parseString(clipboard);
                if (!element.isJsonArray()) return false;

                List<String> values = new ArrayList<>();
                for (JsonElement e : element.getAsJsonArray()) {
                    values.add(e.getAsString());
                }
                this.target.setStrings(values);
                return true;
            } catch (JsonParseException e) {
                return false;
            }
        }
        public IConfigStringList  getTarget() {
            return this.target;
        }
        @Override public boolean isModified() { return false; }
        @Override public void resetToDefault() {}
        @Override public void setValueFromJsonElement(JsonElement element) {}
        @Override public JsonElement getAsJsonElement() { return new JsonObject(); }

        @Override
        public boolean getBooleanValue() {
            return false;
        }

        @Override
        public boolean getDefaultBooleanValue() {
            return false;
        }

        @Override
        public void setBooleanValue(boolean b) {

        }

        @Override
        public String getDefaultStringValue() {
            return "";
        }

        @Override
        public void setValueFromString(String s) {

        }

        @Override
        public boolean isModified(String s) {
            return false;
        }

        @Override
        public String getStringValue() {
            return "";
        }
    }
    public static class ExportableConfigStringList extends ConfigStringList {

        public ExportableConfigStringList(String name, ImmutableList<String> defaultValue) {
            super(name, defaultValue);
        }

        public void importFrom(List<String> newValues) {
            this.setStrings(newValues);
        }

        public void exportToClipboard() {
            String json = this.getAsJsonElement().toString();
            Minecraft.getInstance().keyboardHandler.setClipboard(json);
        }
        @Override
        public ExportableConfigStringList apply(String key) {
            super.apply(key);
            return this;
        }
        public boolean importFromClipboard() {
            String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard().trim();
            try {
                JsonElement element = JsonParser.parseString(clipboard);
                if (!element.isJsonArray()) {
                    return false;
                }
                this.setValueFromJsonElement(element);
                this.setStrings(this.getStrings());
                ConfigManager.getInstance().onConfigsChanged(LucidityModInfo.MOD_ID);
                return true;
            } catch (JsonParseException e) {
                return false;
            }
        }
    }
    public static class WidgetImportExportButtons extends WidgetConfigOption {

        private final Runnable exportTask;
        private final Function<Void,Boolean> importTask;
        private ButtonGeneric exportBtn;
        private ButtonGeneric importBtn;

        public WidgetImportExportButtons(int x, int y, int width, int height,
                                         int labelWidth, int configWidth,
                                         ConfigOptionWrapper wrapper, int listIndex,
                                         IKeybindConfigGui host,
                                         WidgetListConfigOptionsBase<?, ?> parent,
                                         Runnable exportTask, Function<Void,Boolean> importTask) {
            super(x, y, width, height, labelWidth, configWidth, wrapper, listIndex, host, parent);
            this.exportTask = exportTask;
            this.importTask = importTask;
        }


        protected void addConfigOption(int x, int y, int labelWidth, int configWidth, IConfigBase config) {
            int btnX = x + labelWidth + 10;
            int btnY = y + 1;
            int btnWidth = (configWidth - 10) / 2;

            exportBtn = new ButtonGeneric(btnX, btnY, btnWidth, 20, Component.translatable("lucidity.config.selective_rendering.export").getString());
            importBtn = new ButtonGeneric(btnX + btnWidth + 10, btnY, btnWidth, 20, Component.translatable("lucidity.config.selective_rendering.import").getString());
            this.addWidget(exportBtn);
            this.addWidget(importBtn);
        }
        @Override
        public boolean isMouseOver(int mouseX, int mouseY) {
            return exportBtn.isMouseOver(mouseX, mouseY) || importBtn.isMouseOver(mouseX, mouseY) || super.isMouseOver(mouseX, mouseY);
        }


        @Override
        public boolean onMouseClicked(MouseButtonEvent mouseButtonEvent, boolean db) {
            int mouseY = (int) mouseButtonEvent.y();
            int mouseX = (int) mouseButtonEvent.x();
            if (this.exportBtn != null && this.exportBtn.isMouseOver(mouseX, mouseY)) {
                Screen screen = Platform.screen(Minecraft.getInstance());
                if (screen instanceof GuiBase guiBase) {
                    exportTask.run();
                    guiBase.addMessage(Message.MessageType.SUCCESS, 400,
                    Component.translatable("lucidity.config.selective_rendering.export_success").getString());
                }
                return true;
            }
            if (this.importBtn != null && this.importBtn.isMouseOver(mouseX, mouseY)) {
                boolean s = importTask.apply(null);
                Screen screen = Platform.screen(Minecraft.getInstance());
                if (screen instanceof GuiBase guiBase) {
                    if(s){
                        guiBase.initGui();
                        guiBase.addMessage(Message.MessageType.SUCCESS, 400,
                                Component.translatable("lucidity.config.selective_rendering.import_success").getString());
                    } else {
                        guiBase.addMessage(Message.MessageType.WARNING, 400,
                                Component.translatable("lucidity.config.selective_rendering.import_fail").getString());
                    }
                }
                return true;
            }
            return super.onMouseClicked(mouseButtonEvent, db);
        }
    }
}
