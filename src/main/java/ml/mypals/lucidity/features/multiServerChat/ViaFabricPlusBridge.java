package ml.mypals.lucidity.features.multiServerChat;

import ml.mypals.lucidity.Lucidity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.network.Connection;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

final class ViaFabricPlusBridge {
    record Version(Object handle, String name) {
    }

    private static final @Nullable ViaFabricPlusBridge INSTANCE = load();

    private final Method getProtocol;
    private final Method isKnown;
    private final Method getName;
    private final Method setTargetVersion;
    private final Object nativeVersion;

    private ViaFabricPlusBridge(Method getProtocol, Method isKnown, Method getName, Method setTargetVersion, Object nativeVersion) {
        this.getProtocol = getProtocol;
        this.isKnown = isKnown;
        this.getName = getName;
        this.setTargetVersion = setTargetVersion;
        this.nativeVersion = nativeVersion;
    }

    private static @Nullable ViaFabricPlusBridge load() {
        if (!FabricLoader.getInstance().isModLoaded("viafabricplus")) {
            return null;
        }
        try {
            Class<?> protocolVersion = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion", false,
                    ViaFabricPlusBridge.class.getClassLoader());
            Method getProtocol = protocolVersion.getMethod("getProtocol", int.class);
            Method isKnown = protocolVersion.getMethod("isKnown");
            Method getName = protocolVersion.getMethod("getName");
            Method setTargetVersion = Connection.class.getMethod("viaFabricPlus$setTargetVersion", protocolVersion);
            Object nativeVersion = getProtocol.invoke(null, SharedConstants.getProtocolVersion());
            if (!(boolean) isKnown.invoke(nativeVersion)) {
                Lucidity.LOGGER.warn("ViaFabricPlus doesn't know this client's protocol; side chats won't use it");
                return null;
            }
            return new ViaFabricPlusBridge(getProtocol, isKnown, getName, setTargetVersion, nativeVersion);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            Lucidity.LOGGER.warn("ViaFabricPlus is installed but its connection hooks couldn't be found; side chats won't use it", e);
            return null;
        }
    }

    static boolean installed() {
        return INSTANCE != null;
    }

    static @Nullable Version version(int protocol) {
        ViaFabricPlusBridge bridge = INSTANCE;
        if (bridge == null) {
            return null;
        }
        Object handle = bridge.call(bridge.getProtocol, null, protocol);
        if (!(boolean) bridge.call(bridge.isKnown, handle)) {
            return null;
        }
        return new Version(handle, (String) bridge.call(bridge.getName, handle));
    }

    static void target(Connection connection, @Nullable Version version) {
        ViaFabricPlusBridge bridge = INSTANCE;
        if (bridge != null) {
            bridge.call(bridge.setTargetVersion, connection, version != null ? version.handle() : bridge.nativeVersion);
        }
    }

    private Object call(Method method, @Nullable Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("ViaFabricPlus failed in " + method.getName(), e.getCause());
        }
    }
}
