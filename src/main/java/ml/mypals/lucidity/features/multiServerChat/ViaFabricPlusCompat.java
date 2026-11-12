package ml.mypals.lucidity.features.multiServerChat;

import com.viaversion.viafabricplus.injection.access.core.IConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.SharedConstants;
import net.minecraft.network.Connection;
import org.jetbrains.annotations.Nullable;

final class ViaFabricPlusCompat {
    private ViaFabricPlusCompat() {
    }

    static ViaFabricPlusBridge.@Nullable Version version(int protocol) {
        ProtocolVersion version = ProtocolVersion.getProtocol(protocol);
        return version.isKnown() ? new ViaFabricPlusBridge.Version(version, version.getName()) : null;
    }

    static void target(Connection connection, @Nullable Object version) {
        ProtocolVersion target = version != null ? (ProtocolVersion) version : ProtocolVersion.getProtocol(SharedConstants.getProtocolVersion());
        ((IConnection) connection).viaFabricPlus$setTargetVersion(target);
    }
}
