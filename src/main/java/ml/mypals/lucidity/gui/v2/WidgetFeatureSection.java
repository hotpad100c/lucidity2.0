package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;

final class WidgetFeatureSection extends WidgetConfigOption {
    private static final int TITLE_COLOR = 0xFFFFD27A;
    private static final int LINE_COLOR = 0xFF3C4250;

    WidgetFeatureSection(int x, int y, int width, int height, FeatureListEntry entry, int listIndex,
                         IKeybindConfigGui host, FeatureConfigList list) {
        super(x, y, width, height, 0, 0, entry, listIndex, host, list);
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        FeatureListEntry entry = (FeatureListEntry) this.wrapper;
        this.drawStringWithShadow(ctx, this.x + 2, this.y + this.height - 12, TITLE_COLOR, entry.category().getDisplayName());
        RenderUtils.drawRect(ctx, this.x, this.y + this.height - 2, this.width, 1, LINE_COLOR);
    }
}
