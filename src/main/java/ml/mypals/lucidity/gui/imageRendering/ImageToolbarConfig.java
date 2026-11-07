package ml.mypals.lucidity.gui.imageRendering;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.config.ConfigType;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.options.ConfigBase;

final class ImageToolbarConfig extends ConfigBase<ImageToolbarConfig> implements IConfigValue {
    private final ImageRenderingPanel panel;

    ImageToolbarConfig(ImageRenderingPanel panel) {
        super(ConfigType.STRING, "image_toolbar");
        this.panel = panel;
    }

    ImageRenderingPanel panel() {
        return this.panel;
    }

    @Override
    public String getConfigGuiDisplayName() {
        return "";
    }

    @Override
    public String getStringValue() {
        return "";
    }

    @Override
    public String getDefaultStringValue() {
        return "";
    }

    @Override
    public void setValueFromString(String value) {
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
        return new JsonPrimitive("");
    }
}
