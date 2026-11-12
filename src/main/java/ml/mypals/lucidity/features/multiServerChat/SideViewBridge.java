package ml.mypals.lucidity.features.multiServerChat;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public final class SideViewBridge {
    private static final String ENTRY = "ml.mypals.lucidity.sideview.SideView";
    private static @Nullable Consumer<SideServer> opener;

    private SideViewBridge() {
    }

    public static void init() {
        try {
            Class.forName(ENTRY, true, SideViewBridge.class.getClassLoader());
        } catch (ClassNotFoundException ignored) {
        }
    }

    public static void register(Consumer<SideServer> opener) {
        SideViewBridge.opener = opener;
    }

    public static boolean available() {
        return opener != null;
    }

    public static void open(SideServer server) {
        if (opener != null) {
            opener.accept(server);
        }
    }
}
