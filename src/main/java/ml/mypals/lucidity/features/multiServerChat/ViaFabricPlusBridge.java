package ml.mypals.lucidity.features.multiServerChat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.Connection;
import org.jetbrains.annotations.Nullable;

final class ViaFabricPlusBridge {
    record Version(Object handle, String name) {
    }

    private static final boolean INSTALLED = FabricLoader.getInstance().isModLoaded("viafabricplus");

    private ViaFabricPlusBridge() {
    }

    static boolean installed() {
        return INSTALLED;
    }

    static @Nullable Version version(int protocol) {
        return INSTALLED ? ViaFabricPlusCompat.version(protocol) : null;
    }

    static void target(Connection connection, @Nullable Version version) {
        if (INSTALLED) {
            ViaFabricPlusCompat.target(connection, version != null ? version.handle() : null);
        }
    }
}
