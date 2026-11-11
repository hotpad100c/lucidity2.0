package ml.mypals.lucidity.features.messageToasts;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.LucidityModInfo;

public enum MessageToastPosition implements IConfigOptionListEntry {
    TOP_RIGHT("top_right", true, true),
    TOP_LEFT("top_left", true, false),
    BOTTOM_LEFT("bottom_left", false, false),
    BOTTOM_RIGHT("bottom_right", false, true);

    private final String key;
    private final boolean top;
    private final boolean right;

    MessageToastPosition(String key, boolean top, boolean right) {
        this.key = key;
        this.top = top;
        this.right = right;
    }

    public boolean top() {
        return top;
    }

    public boolean right() {
        return right;
    }

    @Override
    public String getStringValue() {
        return key;
    }

    @Override
    public String getDisplayName() {
        return StringUtils.translate(LucidityModInfo.MOD_ID + ".message_toasts.position." + key);
    }

    @Override
    public IConfigOptionListEntry cycle(boolean forward) {
        MessageToastPosition[] values = values();
        return values[Math.floorMod(ordinal() + (forward ? 1 : -1), values.length)];
    }

    @Override
    public IConfigOptionListEntry fromString(String value) {
        for (MessageToastPosition position : values()) {
            if (position.key.equalsIgnoreCase(value)) {
                return position;
            }
        }
        return TOP_RIGHT;
    }
}
