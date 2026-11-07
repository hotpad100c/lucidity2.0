package ml.mypals.lucidity.gui.imageRendering;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.config.ConfigType;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.options.ConfigBase;
import ml.mypals.lucidity.features.imageRender.ImageConfigEditor;
import ml.mypals.lucidity.features.imageRender.ImageEntry;
import org.jetbrains.annotations.Nullable;

final class ImageRowConfig extends ConfigBase<ImageRowConfig> implements IConfigValue {
    private final int index;
    private final String raw;
    private final ImageRenderingPanel panel;

    ImageRowConfig(int index, String raw, ImageRenderingPanel panel) {
        super(ConfigType.STRING, searchName(raw));
        this.index = index;
        this.raw = raw;
        this.panel = panel;
    }

    private static String searchName(String raw) {
        ImageEntry entry = ImageEntry.parse(raw);
        return entry == null ? raw : entry.name();
    }

    int index() {
        return this.index;
    }

    String raw() {
        return this.raw;
    }

    ImageRenderingPanel panel() {
        return this.panel;
    }

    @Nullable
    ImageEntry entry() {
        return ImageConfigEditor.get(this.index);
    }

    @Override
    public String getConfigGuiDisplayName() {
        return "";
    }

    @Override
    public String getStringValue() {
        ImageEntry entry = this.entry();
        return entry == null ? this.raw : entry.name();
    }

    @Override
    public String getDefaultStringValue() {
        return this.getStringValue();
    }

    @Override
    public void setValueFromString(String value) {
        ImageEntry entry = this.entry();
        if (entry == null) return;

        String name = value.trim();
        if (name.isEmpty() || name.contains(";")) {
            this.panel.warnInvalidName();
            return;
        }
        if (!name.equals(entry.name())) {
            ImageConfigEditor.set(this.index, entry.withName(ImageConfigEditor.uniqueName(name, this.index)));
        }
    }

    @Override
    public boolean isModified() {
        return false;
    }

    @Override
    public boolean isModified(String newValue) {
        return false;
    }

    @Override
    public void resetToDefault() {
    }

    @Override
    public void setValueFromJsonElement(JsonElement element) {
    }

    @Override
    public JsonElement getAsJsonElement() {
        return new JsonPrimitive(this.raw);
    }
}
