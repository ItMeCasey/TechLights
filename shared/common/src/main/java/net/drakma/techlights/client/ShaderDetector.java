package net.drakma.techlights.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Reflection-based detection for active Iris / Oculus / OptiFine shader packs.
 */
public final class ShaderDetector {
    private static boolean initialized = false;
    private static Object irisApiInstance;
    private static Method irisIsInUseMethod;
    private static Field optifineShaderPackLoaded;

    private ShaderDetector() {
    }

    private static Boolean shimmerPresent;

    /** True when Shimmer is installed, which colors Tech Lights' block light itself. */
    public static boolean isShimmerPresent() {
        if (shimmerPresent == null) {
            shimmerPresent = ShaderDetector.class.getClassLoader()
                    .getResource("com/lowdragmc/shimmer/client/light/LightManager.class") != null;
        }
        return shimmerPresent;
    }

    public static boolean isShaderPackInUse() {
        if (!initialized) {
            initialized = true;
            // Oculus ships the Iris API under the same name.
            initApi("net.irisshaders.iris.api.v0.IrisApi");
            initOptifine();
        }
        try {
            if (irisApiInstance != null && irisIsInUseMethod != null
                    && Boolean.TRUE.equals(irisIsInUseMethod.invoke(irisApiInstance))) {
                return true;
            }
            return optifineShaderPackLoaded != null && optifineShaderPackLoaded.getBoolean(null);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void initApi(String className) {
        try {
            Class<?> apiClass = Class.forName(className);
            Method getInstance = apiClass.getMethod("getInstance");
            irisApiInstance = getInstance.invoke(null);
            irisIsInUseMethod = apiClass.getMethod("isShaderPackInUse");
        } catch (Throwable ignored) {
            irisApiInstance = null;
            irisIsInUseMethod = null;
        }
    }

    private static void initOptifine() {
        try {
            Field field = Class.forName("net.optifine.shaders.Shaders").getDeclaredField("shaderPackLoaded");
            field.setAccessible(true);
            optifineShaderPackLoaded = field;
        } catch (Throwable ignored) {
            optifineShaderPackLoaded = null;
        }
    }
}
