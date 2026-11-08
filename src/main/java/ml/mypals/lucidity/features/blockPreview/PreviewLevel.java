package ml.mypals.lucidity.features.blockPreview;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class PreviewLevel {
	private static final Map<Method, Boolean> INHERITS_DEFAULT = new ConcurrentHashMap<>();
	static final ScheduledTickAccess NO_TICKS = (ScheduledTickAccess) Proxy.newProxyInstance(PreviewLevel.class.getClassLoader(),
		new Class<?>[]{ScheduledTickAccess.class}, PreviewLevel::nothing);

	private PreviewLevel() {
	}

	// Delegates to the real level, but block and fluid lookups see the overlay. Default methods the level does not
	// override run on the proxy so the overlay reaches them too.
	static <T extends LevelReader & BlockAndTintGetter> T of(Level level, Long2ObjectMap<BlockState> overlay) {
		InvocationHandler handler = (proxy, method, args) -> {
			if (args != null && args.length == 1 && args[0] instanceof BlockPos pos) {
				if (method.getName().equals("getBlockState")) {
					BlockState state = overlay.get(pos.asLong());
					return state != null ? state : level.getBlockState(pos);
				}

				if (method.getName().equals("getFluidState")) {
					BlockState state = overlay.get(pos.asLong());
					return state != null ? state.getFluidState() : level.getFluidState(pos);
				}
			}

			if (method.isDefault() && INHERITS_DEFAULT.computeIfAbsent(method, ignored -> inheritsDefault(level, method))) {
				return InvocationHandler.invokeDefault(proxy, method, args);
			}

			try {
				return method.invoke(level, args);
			}
			catch (InvocationTargetException exception) {
				throw exception.getCause();
			}
		};

		@SuppressWarnings("unchecked")
		T proxy = (T) Proxy.newProxyInstance(PreviewLevel.class.getClassLoader(), new Class<?>[]{LevelReader.class, BlockAndTintGetter.class}, handler);
		return proxy;
	}

	private static boolean inheritsDefault(Level level, Method method) {
		try {
			return level.getClass().getMethod(method.getName(), method.getParameterTypes()).getDeclaringClass().isInterface();
		}
		catch (NoSuchMethodException exception) {
			return true;
		}
	}

	private static Object nothing(Object proxy, Method method, Object[] args) throws Throwable {
		if (method.isDefault()) {
			return InvocationHandler.invokeDefault(proxy, method, args);
		}

		Class<?> type = method.getReturnType();
		if (type == boolean.class) {
			return false;
		}

		if (type == long.class) {
			return 0L;
		}

		if (type == float.class || type == double.class) {
			return type == float.class ? (Object) 0.0F : (Object) 0.0;
		}

		if (type.isPrimitive() && type != void.class) {
			return 0;
		}

		if (type.isInterface()) {
			return Proxy.newProxyInstance(PreviewLevel.class.getClassLoader(), new Class<?>[]{type}, PreviewLevel::nothing);
		}

		return null;
	}
}
