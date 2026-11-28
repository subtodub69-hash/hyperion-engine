package dev.hyperion.client.fps;

import dev.hyperion.config.HyperionConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class DynamicFpsController {
    private static long lastUserActivityNs = System.nanoTime();
    private static boolean onBattery = false;

    private DynamicFpsController() {}

    public static void init() { lastUserActivityNs = System.nanoTime(); }
    public static void markUserActivity() { lastUserActivityNs = System.nanoTime(); }
    public static void setOnBattery(boolean battery) { onBattery = battery; }

    public static int computeTargetFps(long windowHandle, int userFpsLimit) {
        HyperionConfig cfg = HyperionConfig.get();
        if (!cfg.enableDynamicFps || windowHandle == 0L) return userFpsLimit;

        boolean iconified = GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_ICONIFIED) == GLFW.GLFW_TRUE;
        boolean visible = GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE;
        if (iconified || !visible) return Math.min(userFpsLimit, cfg.hiddenFpsLimit);

        boolean focused = GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        boolean hovered = GLFW.glfwGetWindowAttrib(windowHandle, GLFW.GLFW_HOVERED) == GLFW.GLFW_TRUE;
        if (!focused && !hovered) return Math.min(userFpsLimit, cfg.unfocusedFpsLimit);

        long idleSeconds = (System.nanoTime() - lastUserActivityNs) / 1_000_000_000L;
        if (idleSeconds >= cfg.idleTimeoutSeconds) return Math.min(userFpsLimit, cfg.idleFpsLimit);
        if (onBattery) return Math.min(userFpsLimit, cfg.batteryFpsLimit);
        return userFpsLimit;
    }
}