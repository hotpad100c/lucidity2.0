package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.render.GuiContext;

final class WidgetFeatureSetting extends WidgetConfigOption {
    private static final int LABEL_COLOR = 0xFFC4C9D1;

    private String clippedName;

    WidgetFeatureSetting(int x, int y, int width, int height, int labelWidth, int configWidth, FeatureListEntry entry,
                         int listIndex, IKeybindConfigGui host, FeatureConfigList list) {
        super(x, y, width, height, labelWidth, configWidth, entry, listIndex, host, list);
    }

    @Override
    protected void addLabel(int x, int y, int width, int height, int textColor, String... lines) {
        String[] clipped = new String[lines.length];
        for (int i = 0; i < lines.length; i++) {
            clipped[i] = FeatureConfigList.clip(this.textRenderer, lines[i], width);
            if (!clipped[i].equals(lines[i])) {
                this.clippedName = lines[i];
            }
        }
        super.addLabel(x, y, width, height, LABEL_COLOR, clipped);
    }

    @Override
    protected void addConfigComment(int x, int y, int width, int height, String comment) {
        super.addConfigComment(x, y, width, height, this.clippedName == null ? comment : this.clippedName + "\n" + comment);
    }

    IConfigBase config() {
        return this.wrapper.getConfig();
    }

    int[] buttonCenter() {
        for (WidgetBase widget : this.subWidgets) {
            if (widget instanceof ButtonBase button) {
                return new int[]{button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2};
            }
        }
        return null;
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        FeatureListEntry entry = (FeatureListEntry) this.wrapper;
        ((FeatureConfigList) this.parent).drawGroup(ctx, entry, this.listIndex, this.y, this.height, false);
        super.render(ctx, mouseX, mouseY, selected);
    }
}
