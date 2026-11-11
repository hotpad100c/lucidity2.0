package ml.mypals.lucidity.gui.worldEater;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.config.ConfigType;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.options.ConfigBase;

final class TargetToolbarConfig extends ConfigBase<TargetToolbarConfig> implements IConfigValue {
    private final WorldEaterTargetsPanel panel;

    TargetToolbarConfig(WorldEaterTargetsPanel panel) {
        super(ConfigType.STRING, "world_eater_toolbar");
        this.panel = panel;
    }

    WorldEaterTargetsPanel panel() {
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
