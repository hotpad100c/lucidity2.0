package ml.mypals.lucidity.features.renderKeyPresses;

import com.mojang.blaze3d.platform.InputConstants;
import ml.mypals.lucidity.config.FeatureToggle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class KeyPressesManager {
    private static final int MARGIN = 6;
    private static final int TEXT = 0xFFFFFFFF;
    private static final Set<InputConstants.Key> PRESSED = new LinkedHashSet<>();

    private KeyPressesManager() {
    }

    public static void onInput(InputConstants.Key key, int action) {
        if (action == InputConstants.PRESS) {
            PRESSED.add(key);
        } else if (action == InputConstants.RELEASE) {
            PRESSED.remove(key);
        }
    }

    public static String display() {
        return PRESSED.stream()
                .map(key -> key.getDisplayName().getString())
                .collect(Collectors.joining(" + "));
    }

    public static void render(GuiGraphicsExtractor graphics) {
        if (!FeatureToggle.RENDER_KEY_PRESSES.getBooleanValue() || PRESSED.isEmpty()) {
            return;
        }

        Font font = Minecraft.getInstance().font;
        String text = display();
        int x = graphics.guiWidth() - font.width(text) - MARGIN;
        int y = graphics.guiHeight() - font.lineHeight - MARGIN;
        graphics.text(font, text, x, y, TEXT, true);
    }
}
