package ml.mypals.lucidity.features.multiServerChat;

import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class ChatServerTabs {
    private static final int HEIGHT = 12;
    private static final int GAP = 2;
    private static final int PAD = 4;
    private static final int BOTTOM_OFFSET = 28;
    private static final int BACKGROUND = 0x80000000;
    private static final int SELECTED_BACKGROUND = 0xC0204060;
    private static final int HOVER_BACKGROUND = 0xA0303030;
    private static final int ACCENT = 0xFF55AAFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED_TEXT = 0xFFA0A0A0;
    private static final int UNREAD_TEXT = 0xFFFFD040;

    private record Tab(@Nullable SideServer server, String label, String badge, int x, int width) {
    }

    private ChatServerTabs() {
    }

    private static List<Tab> layout(Font font) {
        List<SideServer> servers = MultiServerChat.chatTabs();
        List<Tab> tabs = new ArrayList<>();
        if (servers.isEmpty()) {
            return tabs;
        }
        int x = 2;
        tabs.add(tab(font, null, StringUtils.translate("lucidity.multi_server_chat.main_tab"), "", x));
        x += tabs.getLast().width() + GAP;
        for (SideServer server : servers) {
            String badge = server.unread() > 0 ? " " + server.unread() : "";
            tabs.add(tab(font, server, server.name(), badge, x));
            x += tabs.getLast().width() + GAP;
        }
        return tabs;
    }

    private static Tab tab(Font font, @Nullable SideServer server, String label, String badge, int x) {
        return new Tab(server, label, badge, x, font.width(label) + font.width(badge) + PAD * 2);
    }

    public static void render(GuiGraphicsExtractor graphics, Font font, int screenHeight, int mouseX, int mouseY) {
        int y = screenHeight - BOTTOM_OFFSET;
        SideServer viewing = MultiServerChat.viewing();
        for (Tab tab : layout(font)) {
            boolean selected = tab.server() == viewing;
            boolean hovered = mouseX >= tab.x() && mouseX < tab.x() + tab.width() && mouseY >= y && mouseY < y + HEIGHT;
            graphics.fill(tab.x(), y, tab.x() + tab.width(), y + HEIGHT, selected ? SELECTED_BACKGROUND : hovered ? HOVER_BACKGROUND : BACKGROUND);
            if (selected) {
                graphics.fill(tab.x(), y + HEIGHT - 1, tab.x() + tab.width(), y + HEIGHT, ACCENT);
            }
            boolean offline = tab.server() != null && !tab.server().connected();
            graphics.text(font, tab.label(), tab.x() + PAD, y + 2, offline ? MUTED_TEXT : TEXT, false);
            if (!tab.badge().isEmpty()) {
                graphics.text(font, tab.badge(), tab.x() + PAD + font.width(tab.label()), y + 2, UNREAD_TEXT, false);
            }
        }
    }

    public static boolean click(Font font, int screenHeight, double mouseX, double mouseY) {
        int y = screenHeight - BOTTOM_OFFSET;
        if (mouseY < y || mouseY >= y + HEIGHT) {
            return false;
        }
        for (Tab tab : layout(font)) {
            if (mouseX >= tab.x() && mouseX < tab.x() + tab.width()) {
                MultiServerChat.view(tab.server());
                return true;
            }
        }
        return false;
    }
}
