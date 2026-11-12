package ml.mypals.lucidity.features.multiServerChat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.Nullable;

public final class SideViewBridge {
    private static final String ENTRY = "ml.mypals.lucidity.sideview.SideView";
    private static @Nullable Host host;

    public interface Host {
        void open(SideServer server);

        void draw(GuiGraphicsExtractor graphics, SideServer server, int x0, int y0, int x1, int y1);
    }

    private SideViewBridge() {
    }

    public static void init() {
        try {
            Class.forName(ENTRY, true, SideViewBridge.class.getClassLoader());
        } catch (ClassNotFoundException ignored) {
        }
    }

    public static void register(Host host) {
        SideViewBridge.host = host;
    }

    public static boolean available() {
        return host != null;
    }

    public static void open(SideServer server) {
        if (host != null) {
            host.open(server);
        }
    }

    public static void draw(GuiGraphicsExtractor graphics, SideServer server, int x0, int y0, int x1, int y1) {
        if (host != null) {
            host.draw(graphics, server, x0, y0, x1, y1);
        }
    }
}
