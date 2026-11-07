package ml.mypals.lucidity.selectiverendering.render.hiding;

import ml.mypals.lucidity.selectiverendering.util.Log;
import org.joml.Matrix4f;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** 通过 Iris API 判断当前是否正在使用光影包，没装 Iris 时恒为 false。 */
public final class ShaderPackState {
	private static Method inUse;
	private static Object api;
	private static boolean resolved;

	private ShaderPackState() {
	}

	public static boolean active() {
		if (!resolved) {
			resolve();
		}

		if (inUse == null) {
			return false;
		}

		try {
			return (boolean) inUse.invoke(api);
		}
		catch (ReflectiveOperationException | RuntimeException exception) {
			return false;
		}
	}

	public interface ShadowDraw {
		void draw(Matrix4f modelView, double cameraX, double cameraY, double cameraZ);
	}

	public static void assignTranslucentTerrain(Object pipeline) {
		assign(pipeline, "assignPipeline", "net.irisshaders.iris.api.v0.IrisProgram", "TRANSLUCENT");
	}

	public static void assignShadowTranslucent(Object pipeline) {
		assign(pipeline, "assignPipelineShadow", "net.irisshaders.iris.api.v0.IrisShadowProgram", "SHADOW_TRANSLUCENT");
	}

	private static void assign(Object pipeline, String methodName, String programClass, String programName) {
		if (!resolved) {
			resolve();
		}

		if (api == null) {
			return;
		}

		try {
			Class<?> program = Class.forName(programClass);
			Object value = program.getField(programName).get(null);

			for (Method method : api.getClass().getMethods()) {
				if (method.getName().equals(methodName) && method.getParameterCount() == 2 && method.getParameterTypes()[1] == program) {
					method.invoke(api, pipeline, value);
					return;
				}
			}
		}
		catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
			Log.error("[terrain] failed to assign pipeline to Iris", exception);
		}
	}

	public static void registerShadowCallback(ShadowDraw draw) {
		if (!resolved) {
			resolve();
		}

		if (api == null) {
			return;
		}

		try {
			Class<?> callback = Class.forName("net.irisshaders.iris.api.v0.IrisShadowRenderCallback");
			Object proxy = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[]{callback}, (self, method, args) -> switch (method.getName()) {
				case "renderShadow" -> {
					draw.draw((Matrix4f) args[0], (double) args[2], (double) args[3], (double) args[4]);
					yield null;
				}
				case "hashCode" -> System.identityHashCode(self);
				case "equals" -> self == args[0];
				case "toString" -> "selective_rendering shadow callback";
				default -> null;
			});
			api.getClass().getMethod("registerShadowRenderCallback", callback).invoke(api, proxy);
		}
		catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
			Log.error("[terrain] failed to register the Iris shadow callback", exception);
		}
	}

	private static synchronized void resolve() {
		if (resolved) {
			return;
		}

		try {
			Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
			api = type.getMethod("getInstance").invoke(null);
			inUse = type.getMethod("isShaderPackInUse");
		}
		catch (ReflectiveOperationException | LinkageError exception) {
			inUse = null;
		}

		resolved = true;
	}
}
