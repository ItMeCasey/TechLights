package net.drakma.techlights.client;

import java.lang.reflect.Method;

/**
 * Reflection-based detection for active Iris / Oculus shader packs.
 */
public final class ShaderDetector {
    private static boolean initialized = false;
    private static Object irisApiInstance;
    private static Method irisIsInUseMethod;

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
            initApi("net.irisshaders.iris.api.v0.IrisApi");
            if (irisApiInstance == null) {
                initApi("net.irisshaders.oculus.api.OculusApi");
            }
        }
        if (irisApiInstance != null && irisIsInUseMethod != null) {
            try {
                Object result = irisIsInUseMethod.invoke(irisApiInstance);
                return result instanceof Boolean b && b;
            } catch (Throwable ignored) {
            }
        }
        return false;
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
}
