package ml.mypals.lucidity.gui.shaderBypass;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.features.shaderBypass.BypassTarget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.Arrays;
import java.util.List;

public final class ShaderBypassPanel {
    private static final String KEY = "lucidity.config.shader_bypass.gui.";
    private static final int DETAIL_ICON_SIZE = 32;
    private static final int TOGGLE_WIDTH = 100;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int MISSING_COLOR = 0xFF808080;
    private static final int INSTALLED_COLOR = 0xFF8EC28B;
    private static final int MISSING_STATUS_COLOR = 0xFF707070;
    private static final int DESCRIPTION_COLOR = 0xFFA0A0A0;
    private static final int SEPARATOR_COLOR = 0xFF3A3A3A;

    private static BypassTarget selected = BypassTarget.values()[0];

    private final GuiBase screen;
    private final Runnable refreshList;
    private final BypassIcons icons = new BypassIcons();
    private ButtonGeneric toggle;
    private List<FormattedCharSequence> description = List.of();
    private List<FormattedCharSequence> footer = List.of();
    private boolean active;
    private int x;
    private int y;
    private int width;
    private int height;

    public ShaderBypassPanel(GuiBase screen, Runnable refreshList) {
        this.screen = screen;
        this.refreshList = refreshList;
    }

    static String text(String key) {
        return StringUtils.translate(KEY + key);
    }

    static String shortStateLabel(BypassTarget target) {
        if (!target.installed()) return "";
        return text(target.enabled() ? "on" : "off");
    }

    static String stateLabel(BypassTarget target) {
        if (!target.installed()) return text("not_installed");
        return text(target.enabled() ? "enabled" : "disabled");
    }

    public List<ConfigOptionWrapper> listEntries() {
        return Arrays.stream(BypassTarget.values()).map(target -> new ConfigOptionWrapper(new BypassRowConfig(target, this))).toList();
    }

    GuiBase screen() {
        return this.screen;
    }

    BypassIcons icons() {
        return this.icons;
    }

    BypassTarget selected() {
        return selected;
    }

    void select(BypassTarget target) {
        if (target == selected) return;
        selected = target;
        this.screen.initGui();
    }

    public void init(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true;

        BypassTarget target = selected;
        int textWidth = Math.max(1, width);
        this.description = this.screen.font.split(Component.literal(target.config().getComment()), textWidth);
        this.footer = this.screen.font.split(Component.literal(text("saved_hint")), textWidth);

        this.toggle = new ButtonGeneric(x, y + DETAIL_ICON_SIZE + 6, Math.min(width, TOGGLE_WIDTH), 20, stateLabel(target), text("toggle_hint"));
        this.toggle.setEnabled(target.installed());
        this.screen.addButton(this.toggle, (button, mouseButton) -> {
            target.config().toggleBooleanValue();
            LucidityConfigs.saveToFile();
            this.toggle.setDisplayString(stateLabel(target));
            this.refreshList.run();
        });
    }

    public void close() {
        this.active = false;
        this.toggle = null;
        this.icons.close();
    }

    public void draw(GuiContext ctx) {
        if (!this.active) return;

        BypassTarget target = selected;
        boolean installed = target.installed();
        this.icons.draw(ctx, this.screen, target, this.x, this.y, DETAIL_ICON_SIZE);

        int textX = this.x + DETAIL_ICON_SIZE + 8;
        int textWidth = this.x + this.width - textX;
        this.screen.drawString(ctx, this.fit(target.displayName(), textWidth), textX, this.y + 2, installed ? NAME_COLOR : MISSING_COLOR);
        String status = text(installed ? "installed" : "not_installed");
        this.screen.drawString(ctx, this.fit(status, textWidth), textX, this.y + 4 + this.screen.fontHeight,
                installed ? INSTALLED_COLOR : MISSING_STATUS_COLOR);

        int separatorY = this.y + DETAIL_ICON_SIZE + 32;
        RenderUtils.drawRect(ctx, this.x, separatorY, this.width, 1, SEPARATOR_COLOR);

        int lineY = separatorY + 10;
        int footerY = this.y + this.height - this.footer.size() * this.screen.fontHeight;
        int color = installed ? DESCRIPTION_COLOR : MISSING_STATUS_COLOR;
        for (FormattedCharSequence line : this.description) {
            if (lineY + this.screen.fontHeight > footerY - 4) break;
            ctx.getGuiGraphics().text(this.screen.font, line, this.x, lineY, color);
            lineY += this.screen.fontHeight;
        }

        for (FormattedCharSequence line : this.footer) {
            ctx.getGuiGraphics().text(this.screen.font, line, this.x, footerY, DESCRIPTION_COLOR);
            footerY += this.screen.fontHeight;
        }
    }

    private String fit(String line, int width) {
        return this.screen.font.plainSubstrByWidth(line, Math.max(0, width));
    }
}
