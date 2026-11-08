package ml.mypals.lucidity.gui.v2;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.IKeybindConfigGui;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.Minecraft;

final class WidgetModHeader extends WidgetConfigOption {
    private static final int BACKGROUND = 0x60000000;

    private final ButtonGeneric openButton;

    WidgetModHeader(int x, int y, int width, int height, FeatureListEntry entry, int listIndex,
                    IKeybindConfigGui host, FeatureConfigList list) {
        super(x, y, width, height, 0, 0, entry, listIndex, host, list);
        String label = StringUtils.translate("lucidity.config_gui.open_screen");
        int buttonWidth = this.getStringWidth(label) + 12;
        this.openButton = new ButtonGeneric(x + width - 2 - buttonWidth, y + 2, buttonWidth, 20, label);
        this.addButton(this.openButton, (button, mouseButton) -> {
            Minecraft mc = Minecraft.getInstance();
            GuiBase screen = entry.mod().screen().get();
            screen.setParent(Platform.screen(mc));
            GuiBase.openGui(screen);
        });
    }

    MalilibMods.Mod mod() {
        return ((FeatureListEntry) this.wrapper).mod();
    }

    int[] buttonCenter() {
        return new int[]{this.openButton.getX() + this.openButton.getWidth() / 2, this.openButton.getY() + 10};
    }

    @Override
    public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected) {
        int accent = 0xFF000000 | LucidityConfigs.Other.SIDEBAR_SELECTED_COLOR.getIntegerValue();
        RenderUtils.drawRect(ctx, this.x, this.y + 1, this.width, this.height - 2, BACKGROUND);
        RenderUtils.drawRect(ctx, this.x, this.y + 1, 2, this.height - 2, accent);
        this.drawStringWithShadow(ctx, this.x + 8, this.y + (this.height - 8) / 2, accent, mod().name());
        super.render(ctx, mouseX, mouseY, selected);
    }
}
