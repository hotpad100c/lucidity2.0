package ml.mypals.lucidity.features.messageToasts;

import fi.dy.masa.malilib.gui.Message;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.mixin.features.messageToasts.ToastManagerAccessor;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.lucidity.selectiverendering.render.information.WandHudRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MessageToasts {
    private static final int MARGIN = 6;
    private static final int GAP = 3;
    private static final int PAD_X = 6;
    private static final int PAD_Y = 5;
    private static final int ACCENT = 2;
    private static final int LINE_GAP = 1;
    private static final int MAX_TEXT_WIDTH = 220;
    private static final int MAX_TOASTS = 8;
    private static final int VANILLA_TOAST_SLOT = 32;
    private static final int BACKGROUND_ALPHA = 0xE0;
    private static final int BACKGROUND_RGB = 0x101216;

    private static final List<Toast> TOASTS = new ArrayList<>();
    private static long lastFrame;
    private static float anchorOffset = Float.NaN;

    private MessageToasts() {
    }

    public static boolean enabled() {
        return FeatureToggle.MALILIB_MESSAGE_TOASTS.getBooleanValue();
    }

    public static void add(Message.MessageType type, long displayTimeMs, String text) {
        long now = System.currentTimeMillis();
        for (Toast toast : TOASTS) {
            if (toast.type == type && toast.text.equals(text) && now < toast.expiresAt) {
                toast.expiresAt = now + displayTimeMs;
                toast.displayTime = displayTimeMs;
                return;
            }
        }

        TOASTS.addFirst(new Toast(type, text, now, displayTimeMs));
        for (int index = MAX_TOASTS; index < TOASTS.size(); index++) {
            Toast old = TOASTS.get(index);
            old.expiresAt = Math.min(old.expiresAt, now);
        }
    }

    public static List<String> describe() {
        List<String> lines = new ArrayList<>();
        for (Toast toast : TOASTS) {
            lines.add(String.format(Locale.ROOT, "%s '%s' x=%.1f y=%.1f w=%d h=%d enter=%.2f exit=%.2f",
                    toast.type, toast.text, toast.lastX, toast.lastY, toast.width, toast.height, toast.lastEnter, toast.lastExit));
        }
        return lines;
    }

    public static void clear() {
        TOASTS.clear();
    }

    public static void render(GuiGraphicsExtractor graphics) {
        long now = System.currentTimeMillis();
        long dt = lastFrame == 0 ? 0 : Math.max(0, now - lastFrame);
        lastFrame = now;

        int animation = LucidityConfigs.Generic.MESSAGE_TOAST_ANIMATION_MS.getIntegerValue();
        TOASTS.removeIf(toast -> now >= toast.expiresAt + animation);
        if (TOASTS.isEmpty()) {
            anchorOffset = Float.NaN;
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        boolean inScreen = Platform.screen(minecraft) != null;
        if (!inScreen && hudHidden(minecraft)) {
            return;
        }

        MessageToastPosition position = (MessageToastPosition) LucidityConfigs.Generic.MESSAGE_TOAST_POSITION.getOptionListValue();
        float follow = animation == 0 ? 1f : 1f - (float) Math.exp(-dt / (animation / 3.0));
        float offset = anchorOffset(minecraft, position, inScreen);
        anchorOffset = Float.isNaN(anchorOffset) ? offset : anchorOffset + (offset - anchorOffset) * follow;

        Font font = minecraft.font;
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        int wrapWidth = Math.max(40, Math.min(MAX_TEXT_WIDTH, screenWidth / 2 - PAD_X * 2));

        graphics.nextStratum();
        float stack = 0;
        for (Toast toast : TOASTS) {
            toast.layout(font, wrapWidth);

            float enter = animation == 0 ? 1f : clamp((now - toast.created) / (float) animation);
            float exit = animation == 0 ? (now >= toast.expiresAt ? 1f : 0f) : clamp((now - toast.expiresAt) / (float) animation);
            float shown = easeOut(clamp(enter * 2f)) * (1f - easeIn(exit));
            float slide = ((1f - easeOut(enter)) + easeIn(exit)) * (toast.width + MARGIN);

            float x = position.right() ? screenWidth - MARGIN - toast.width + slide : MARGIN - slide;
            float y = position.top() ? MARGIN + anchorOffset + stack : screenHeight - MARGIN - anchorOffset - stack - toast.height;

            toast.lastX = x;
            toast.lastY = y;
            toast.lastEnter = enter;
            toast.lastExit = exit;
            stack += (toast.height + GAP) * shown;
        }

        for (Toast toast : TOASTS.reversed()) {
            draw(graphics, font, toast, toast.lastX, toast.lastY, 1f - toast.lastExit, now);
        }
    }

    private static void draw(GuiGraphicsExtractor graphics, Font font, Toast toast, float x, float y, float alpha, long now) {
        if (alpha <= 0.02f) {
            return;
        }

        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);

        graphics.fill(0, 0, toast.width, toast.height, withAlpha(BACKGROUND_RGB, BACKGROUND_ALPHA * alpha));
        graphics.fill(0, 0, ACCENT, toast.height, withAlpha(toast.accent, 255 * alpha));

        float remaining = toast.displayTime <= 0 ? 0f : clamp((toast.expiresAt - now) / (float) toast.displayTime);
        int barEnd = ACCENT + Math.round((toast.width - ACCENT) * remaining);
        if (barEnd > ACCENT) {
            graphics.fill(ACCENT, toast.height - 1, barEnd, toast.height, withAlpha(toast.accent, 0x90 * alpha));
        }

        int textColor = withAlpha(0xFFFFFF, 255 * alpha);
        int textY = PAD_Y;
        for (FormattedCharSequence line : toast.lines) {
            graphics.text(font, line, ACCENT + PAD_X, textY, textColor, true);
            textY += font.lineHeight + LINE_GAP;
        }

        graphics.pose().popMatrix();
    }

    private static float anchorOffset(Minecraft minecraft, MessageToastPosition position, boolean inScreen) {
        return switch (position) {
            case TOP_RIGHT -> Math.max(vanillaToastsHeight(minecraft), inScreen ? 0 : effectIconsHeight(minecraft));
            case TOP_LEFT -> 0;
            case BOTTOM_LEFT -> inScreen ? 0 : WandHudRenderer.lastHeight();
            case BOTTOM_RIGHT -> !inScreen && FeatureToggle.RENDER_KEY_PRESSES.getBooleanValue() ? minecraft.font.lineHeight + MARGIN : 0;
        };
    }

    private static float vanillaToastsHeight(Minecraft minecraft) {
        //? if >=26.2 {
        /*ToastManager manager = minecraft.gui.toastManager();
        *///?} else {
        ToastManager manager = minecraft.getToastManager();
        //?}
        return ((ToastManagerAccessor) manager).lucidity$occupiedSlots().length() * VANILLA_TOAST_SLOT;
    }

    private static float effectIconsHeight(Minecraft minecraft) {
        if (minecraft.player == null) {
            return 0;
        }

        boolean beneficial = false;
        boolean harmful = false;
        for (MobEffectInstance effect : minecraft.player.getActiveEffects()) {
            if (effect.showIcon()) {
                if (effect.getEffect().value().isBeneficial()) {
                    beneficial = true;
                } else {
                    harmful = true;
                }
            }
        }
        return harmful ? 50 : beneficial ? 24 : 0;
    }

    private static boolean hudHidden(Minecraft minecraft) {
        //? if >=26.2 {
        /*return minecraft.gui.hud.isHidden();
        *///?} else {
        return minecraft.options.hideGui;
        //?}
    }

    private static int withAlpha(int rgb, float alpha) {
        return Math.clamp(Math.round(alpha), 0, 255) << 24 | rgb & 0xFFFFFF;
    }

    private static float clamp(float value) {
        return Math.clamp(value, 0f, 1f);
    }

    private static float easeOut(float t) {
        float inverse = 1f - t;
        return 1f - inverse * inverse * inverse;
    }

    private static float easeIn(float t) {
        return t * t * t;
    }

    private static int accentOf(Message.MessageType type) {
        String format = type.getFormatting();
        for (int index = 0; index + 1 < format.length(); index++) {
            if (format.charAt(index) == ChatFormatting.PREFIX_CODE) {
                ChatFormatting formatting = ChatFormatting.getByCode(format.charAt(index + 1));
                TextColor color = formatting == null ? null : TextColor.fromLegacyFormat(formatting);
                if (color != null) {
                    return color.getValue();
                }
            }
        }
        return 0xFFFFFF;
    }

    private static final class Toast {
        private final Message.MessageType type;
        private final String text;
        private final long created;
        private final int accent;
        private long expiresAt;
        private long displayTime;
        private List<FormattedCharSequence> lines = List.of();
        private int wrapWidth = -1;
        private int width;
        private int height;
        private float lastX;
        private float lastY;
        private float lastEnter;
        private float lastExit;

        private Toast(Message.MessageType type, String text, long created, long displayTime) {
            this.type = type;
            this.text = text;
            this.created = created;
            this.displayTime = displayTime;
            this.expiresAt = created + displayTime;
            this.accent = accentOf(type);
        }

        private void layout(Font font, int wrapWidth) {
            if (this.wrapWidth == wrapWidth) {
                return;
            }

            this.wrapWidth = wrapWidth;
            lines = font.split(Component.literal(type.getFormatting() + text), wrapWidth);
            int textWidth = 0;
            for (FormattedCharSequence line : lines) {
                textWidth = Math.max(textWidth, font.width(line));
            }
            width = ACCENT + PAD_X * 2 + textWidth;
            height = PAD_Y * 2 + lines.size() * (font.lineHeight + LINE_GAP) - LINE_GAP;
        }
    }
}
