package ml.mypals.lucidity.features.shaderBypass;

import ml.mypals.exit.api.Exit;
import ml.mypals.exit.api.PortalOverrides;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.SubmitNodeCollector;

public final class ShaderBypass {
    public static final boolean CARPET_NEEDS_DEFERRED_RENDER_FIX = FabricLoader.getInstance()
            .getModContainer("carpet").map(mod -> mod.getMetadata().getVersion().getFriendlyString())
            .map(version -> version.equals("26.2+v260616") || version.equals("26.3+v260915"))
            .orElse(false);

    private static final ThreadLocal<BypassTarget> CURRENT = new ThreadLocal<>();

    private ShaderBypass() {
    }

    public static void render(BypassTarget target, Runnable original) {
        render(target, PortalOverrides.DEFAULT, original);
    }

    public static void render(BypassTarget target, PortalOverrides overrides, Runnable original) {
        BypassTarget previous = CURRENT.get();
        CURRENT.set(target);
        try {
            if (target.enabled()) Exit.portal(overrides, original);
            else original.run();
        } finally {
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
    }

    public static SubmitNodeCollector collector(BypassTarget target, SubmitNodeCollector collector) {
        return target.enabled() ? Exit.batch(collector) : collector;
    }

    public static BypassTarget currentOr(BypassTarget fallback) {
        BypassTarget target = CURRENT.get();
        return target == null ? fallback : target;
    }
}
