package net.drakma.techlights.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.drakma.techlights.core.TechLightsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * MC 26.2 - 26.4 built-in fallback colored light glow renderer using vanilla Gizmos.
 */
public final class FallbackLightRenderer {
    private static final double MAX_RENDER_DIST_SQ = 48.0 * 48.0;

    private FallbackLightRenderer() {
    }

    public static void render(PoseStack poseStack) {
        TechLightsConfig cfg = TechLightsConfig.get();
        if (!cfg.isFallbackColoredLighting() || ShaderDetector.isShaderPackInUse()) {
            return;
        }
        var lights = ClientLightRegistry.getActiveLights();
        if (lights.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Vec3 camPos = mc.gameRenderer.mainCamera().position();

        float intensity = cfg.getFallbackLightIntensity();
        float radiusScale = cfg.getFallbackLightRadius() / 16.0f;

        long clientTick = mc.level.getGameTime();
        for (ClientLightRegistry.ActiveLight light : lights) {
            Direction dir = light.direction().toMcDirection();
            double lx = light.pos().getX() + 0.5 - dir.getStepX() * 0.25;
            double ly = light.pos().getY() + 0.5 - dir.getStepY() * 0.25;
            double lz = light.pos().getZ() + 0.5 - dir.getStepZ() * 0.25;

            double dx = lx - camPos.x;
            double dy = ly - camPos.y;
            double dz = lz - camPos.z;
            if (dx * dx + dy * dy + dz * dz > MAX_RENDER_DIST_SQ) {
                continue;
            }

            float lumFactor = light.maxLum() / 15.0f;
            double half = (0.75 + 0.85 * lumFactor) * radiusScale;
            float baseAlpha = 0.18f * intensity * lumFactor;
            if (baseAlpha <= 0.005f) {
                continue;
            }

            var c = light.color();
            int argb = AnimatedLightColor.packAnimatedRgba(light.effect(), light.direction(), light.alarmColor2(), light.reverseDir(), c.r(), c.g(), c.b(), baseAlpha, (float) lx, (float) ly, (float) lz, clientTick);
            if (((argb >>> 24) & 0xFF) <= 1) {
                continue;
            }
            Gizmos.cuboid(new AABB(lx - half, ly - half, lz - half, lx + half, ly + half, lz + half), GizmoStyle.fill(argb));
        }
    }
}
