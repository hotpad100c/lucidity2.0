package ml.mypals.lucidity.gui.worldEater;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.config.ConfigType;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.options.ConfigBase;

import java.util.List;

final class TargetRowConfig extends ConfigBase<TargetRowConfig> implements IConfigValue {
    private final int index;
    private final String raw;
    private final WorldEaterTargetsPanel panel;

    TargetRowConfig(int index, String raw, WorldEaterTargetsPanel panel) {
        super(ConfigType.STRING, raw);
        this.index = index;
        this.raw = raw;
        this.panel = panel;
    }

    int index() {
        return this.index;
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
        List<String> targets = WorldEaterTargetsPanel.targets();
        return this.index < targets.size() ? targets.get(this.index) : this.raw;
    }

    @Override
    public String getDefaultStringValue() {
        return this.getStringValue();
    }

    @Override
    public void setValueFromString(String value) {
        this.panel.set(this.index, value);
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
