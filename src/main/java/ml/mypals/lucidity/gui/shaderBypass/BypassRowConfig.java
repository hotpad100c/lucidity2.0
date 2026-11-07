package ml.mypals.lucidity.gui.shaderBypass;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.config.ConfigType;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.options.ConfigBase;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;

final class BypassRowConfig extends ConfigBase<BypassRowConfig> implements IConfigValue {
    private final BypassTarget target;
    private final ShaderBypassPanel panel;

    BypassRowConfig(BypassTarget target, ShaderBypassPanel panel) {
        super(ConfigType.STRING, target.displayName());
        this.target = target;
        this.panel = panel;
    }

    BypassTarget target() {
        return this.target;
    }

    ShaderBypassPanel panel() {
        return this.panel;
    }

    @Override
    public String getConfigGuiDisplayName() {
        return "";
    }

    @Override
    public String getStringValue() {
        return this.target.displayName();
    }

    @Override
    public String getDefaultStringValue() {
        return this.getStringValue();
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
        return new JsonPrimitive(this.target.id());
    }
}
