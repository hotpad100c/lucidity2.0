package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigBoolean;
import fi.dy.masa.malilib.config.IConfigStringList;
import fi.dy.masa.malilib.config.IStringRepresentable;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.interfaces.IConfigGuiAllTab;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;
import ml.mypals.lucidity.Lucidity;
import ml.mypals.lucidity.LucidityModInfo;
import ml.mypals.lucidity.gui.LucidityGuiConfigs;
import ml.mypals.lucidity.gui.LucidityGuiTab;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class MalilibMods {
    public static final String ALL_ID = LucidityModInfo.MOD_ID + "_all";
    public static final String ALL_NAME = "All";

    public record Mod(String id, String name, Supplier<GuiBase> screen, List<FeatureCategory> features, List<Category> categories) {
    }

    public static final class Category {
        private final Mod mod;
        private final String label;
        private final List<IConfigBase> configs;

        Category(Mod mod, String label, List<IConfigBase> configs) {
            this.mod = mod;
            this.label = label;
            this.configs = configs;
        }

        public Mod mod() {
            return this.mod;
        }

        public String label() {
            return this.label;
        }

        public List<IConfigBase> configs() {
            return this.configs;
        }
    }

    private final List<Mod> mods = new ArrayList<>();
    private final Map<IConfigBase, String> snapshot = new IdentityHashMap<>();

    public MalilibMods() {
        this.mods.add(lucidity());
        for (ModInfo info : Registry.CONFIG_SCREEN.getAllModsWithConfigScreens()) {
            if (info.configScreenSupplier() == null || info.modId().equals(LucidityModInfo.MOD_ID) || info.modId().equals(ALL_ID)) {
                continue;
            }
            this.mods.add(scan(info));
        }
        this.takeSnapshot();
    }

    public List<Mod> mods() {
        return this.mods;
    }

    private static Mod lucidity() {
        List<FeatureCategory> features = new ArrayList<>();
        for (FeatureCategory category : FeatureCategory.values()) {
            if (!FeatureRegistry.in(category).isEmpty()) {
                features.add(category);
            }
        }
        List<Category> categories = new ArrayList<>();
        Mod mod = new Mod(LucidityModInfo.MOD_ID, LucidityModInfo.MOD_NAME, LucidityGuiConfigs::new, features, categories);
        categories.add(new Category(mod, LucidityGuiTab.EXPLOSION_VISUALIZER.getDisplayName(), FeatureRegistry.EXPLOSION_VISUALIZER));
        categories.add(new Category(mod, LucidityGuiTab.OTHER.getDisplayName(), FeatureRegistry.HOTKEYS_AND_OTHER));
        return mod;
    }

    private static Mod scan(ModInfo info) {
        List<Category> categories = new ArrayList<>();
        Mod mod = new Mod(info.modId(), info.modName(), info.configScreenSupplier(), List.of(), categories);
        try {
            if (info.configScreenSupplier().get() instanceof GuiConfigsBase gui) {
                Set<String> seen = new HashSet<>();
                Field tab = tabField(gui.getClass());
                if (tab != null) {
                    Object original = tab.get(null);
                    try {
                        for (Object value : tab.getType().getEnumConstants()) {
                            if (!isAllTab(value)) {
                                tab.set(null, value);
                                add(categories, mod, tabName(value), configsOf(gui), seen);
                            }
                        }
                    } finally {
                        tab.set(null, original);
                    }
                }
                if (categories.isEmpty()) {
                    List<ConfigOptionWrapper> all = gui instanceof IConfigGuiAllTab allTab && allTab.useAllTab() ? allTab.getAllConfigs() : configsOf(gui);
                    add(categories, mod, info.modName(), all, seen);
                }
            }
        } catch (Throwable throwable) {
            Lucidity.LOGGER.warn("Could not read the config screen of {}", info.modId(), throwable);
        }
        return mod;
    }

    private static Field tabField(Class<?> type) {
        for (Class<?> c = type; c != null && c != GuiConfigsBase.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) && !Modifier.isFinal(modifiers) && field.getType().isEnum()) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean isAllTab(Object tab) {
        return ((Enum<?>) tab).name().equals("ALL") || tabName(tab).equals(IConfigGuiAllTab.getDisplayName());
    }

    private static String tabName(Object tab) {
        try {
            Method method = tab.getClass().getMethod("getDisplayName");
            method.setAccessible(true);
            if (method.invoke(tab) instanceof String name) {
                return name;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        String name = ((Enum<?>) tab).name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static List<ConfigOptionWrapper> configsOf(GuiConfigsBase gui) {
        try {
            return gui.getConfigs();
        } catch (Throwable throwable) {
            return List.of();
        }
    }

    private static void add(List<Category> categories, Mod mod, String label, List<ConfigOptionWrapper> wrappers, Set<String> seen) {
        List<IConfigBase> configs = new ArrayList<>();
        for (ConfigOptionWrapper wrapper : wrappers) {
            IConfigBase config = wrapper.getConfig();
            if (wrapper.getType() == ConfigOptionWrapper.Type.CONFIG && config != null && seen.add(config.getName())) {
                configs.add(config);
            }
        }
        if (!configs.isEmpty()) {
            categories.add(new Category(mod, label, configs));
        }
    }

    private static List<IConfigBase> configsOf(Mod mod) {
        List<IConfigBase> configs = new ArrayList<>();
        for (FeatureCategory category : mod.features()) {
            for (FeatureEntry entry : FeatureRegistry.in(category)) {
                configs.add(entry.toggle());
                configs.addAll(entry.settings());
            }
        }
        for (Category category : mod.categories()) {
            configs.addAll(category.configs());
        }
        return configs;
    }

    private void takeSnapshot() {
        this.snapshot.clear();
        for (Mod mod : this.mods) {
            for (IConfigBase config : configsOf(mod)) {
                this.snapshot.put(config, fingerprint(config));
            }
        }
    }

    public List<String> saveChanged() {
        List<String> saved = new ArrayList<>();
        for (Mod mod : this.mods) {
            if (configsOf(mod).stream().anyMatch(config -> !fingerprint(config).equals(this.snapshot.get(config)))) {
                ConfigManager.getInstance().onConfigsChanged(mod.id());
                saved.add(mod.id());
            }
        }
        if (!saved.isEmpty()) {
            InputEventHandler.getKeybindManager().updateUsedKeys();
            this.takeSnapshot();
        }
        return saved;
    }

    private static String fingerprint(IConfigBase config) {
        StringBuilder builder = new StringBuilder();
        try {
            builder.append(config.getAsJsonElement());
        } catch (Throwable ignored) {
        }
        if (config instanceof IConfigBoolean value) {
            builder.append('|').append(value.getBooleanValue());
        }
        if (config instanceof IStringRepresentable value) {
            builder.append('|').append(value.getStringValue());
        }
        if (config instanceof IConfigStringList value) {
            builder.append('|').append(value.getStrings());
        }
        if (config instanceof IHotkey value) {
            builder.append('|').append(value.getKeybind().getAsJsonElement());
        }
        return builder.toString();
    }
}
