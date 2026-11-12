package ml.mypals.lucidity.gui.multiServerChat;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.config.ConfigType;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.options.ConfigBase;
import ml.mypals.lucidity.features.multiServerChat.SideServer;

final class ServerRowConfig extends ConfigBase<ServerRowConfig> implements IConfigValue {
    private final SideServer server;
    private final MultiServerChatPanel panel;

    ServerRowConfig(SideServer server, MultiServerChatPanel panel) {
        super(ConfigType.STRING, server.address());
        this.server = server;
        this.panel = panel;
    }

    SideServer server() {
        return this.server;
    }

    MultiServerChatPanel panel() {
        return this.panel;
    }

    @Override
    public String getConfigGuiDisplayName() {
        return "";
    }

    @Override
    public String getStringValue() {
        return this.server.address();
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
        return new JsonPrimitive(this.server.address());
    }
}
