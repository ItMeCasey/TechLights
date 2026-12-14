package net.drakma.techlights.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.drakma.techlights.core.LedStripEffect;
import net.drakma.techlights.core.TechLightsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Collection;
import java.util.function.Consumer;

/**
 * Surface-projected additive colored light renderer (disabled when an Iris/Oculus shader pack is active).
 */
public final class FallbackLightRenderer {
    private static final double MAX_RENDER_DIST_SQ = 24.0 * 24.0;

    private FallbackLightRenderer() {
    }

    public static Consumer<PoseStack> legacyRenderHook() {
        return null;
    }

    public static void submit(SubmitNodeCollector collector, Vec3 camPos, long clientTick) {
        submitPlacementPreview(collector, camPos);
        TechLightsConfig cfg = TechLightsConfig.get();
        if (!cfg.isFallbackColoredLighting() || ShaderDetector.isShaderPackInUse()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        var lights = ClientLightRegistry.getActiveLights();
        if (lights.isEmpty()) {
            return;
        }
        PoseStack poseStack = new PoseStack();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vertices) ->
                render(mc, camPos, clientTick, lights, pose.pose(), vertices));
    }

    private static void render(Minecraft mc, Vec3 camPos, long clientTick,
                               Collection<ClientLightRegistry.ActiveLight> lights, Matrix4f mat, VertexConsumer vc) {
        for (ClientLightRegistry.ActiveLight light : lights) {
            double dx = light.pos().getX() + 0.5 - camPos.x;
            double dy = light.pos().getY() + 0.5 - camPos.y;
            double dz = light.pos().getZ() + 0.5 - camPos.z;
            if (dx * dx + dy * dy + dz * dz > MAX_RENDER_DIST_SQ) {
                continue;
            }
            var quads = SurfaceLightCache.getOrBuildQuads(mc.level, light);
            boolean fastStatic = light.effect() == LedStripEffect.SOLID && !light.isBeacon();
            for (int i = 0, n = quads.size(); i < n; i++) {
                SurfaceLightCache.LitQuad q = quads.get(i);
                if (fastStatic) {
                    vc.addVertex(mat, q.x1(), q.y1(), q.z1()).setColor(q.r(), q.g(), q.b(), q.ia1());
                    vc.addVertex(mat, q.x2(), q.y2(), q.z2()).setColor(q.r(), q.g(), q.b(), q.ia2());
                    vc.addVertex(mat, q.x3(), q.y3(), q.z3()).setColor(q.r(), q.g(), q.b(), q.ia3());
                    vc.addVertex(mat, q.x4(), q.y4(), q.z4()).setColor(q.r(), q.g(), q.b(), q.ia4());
                    continue;
                }
                float b1 = 1.0f, b2 = 1.0f, b3 = 1.0f, b4 = 1.0f;
                if (light.isBeacon()) {
                    float mx = (q.x1() + q.x3()) * 0.5f;
                    float my = (q.y1() + q.y3()) * 0.5f;
                    float mz = (q.z1() + q.z3()) * 0.5f;
                    float bc = AnimatedLightColor.computeBeaconBeamFactor(light, mx, my, mz, clientTick);
                    b1 = 0.65f * bc + 0.35f * AnimatedLightColor.computeBeaconBeamFactor(light, q.x1(), q.y1(), q.z1(), clientTick);
                    b2 = 0.65f * bc + 0.35f * AnimatedLightColor.computeBeaconBeamFactor(light, q.x2(), q.y2(), q.z2(), clientTick);
                    b3 = 0.65f * bc + 0.35f * AnimatedLightColor.computeBeaconBeamFactor(light, q.x3(), q.y3(), q.z3(), clientTick);
                    b4 = 0.65f * bc + 0.35f * AnimatedLightColor.computeBeaconBeamFactor(light, q.x4(), q.y4(), q.z4(), clientTick);
                }
                int c1 = AnimatedLightColor.packAnimatedRgba(light.effect(), light.direction(), light.roll(), light.alarmColor2(), light.reverseDir(), q.r(), q.g(), q.b(), q.a1() * b1, q.x1(), q.y1(), q.z1(), clientTick);
                int c2 = AnimatedLightColor.packAnimatedRgba(light.effect(), light.direction(), light.roll(), light.alarmColor2(), light.reverseDir(), q.r(), q.g(), q.b(), q.a2() * b2, q.x2(), q.y2(), q.z2(), clientTick);
                int c3 = AnimatedLightColor.packAnimatedRgba(light.effect(), light.direction(), light.roll(), light.alarmColor2(), light.reverseDir(), q.r(), q.g(), q.b(), q.a3() * b3, q.x3(), q.y3(), q.z3(), clientTick);
                int c4 = AnimatedLightColor.packAnimatedRgba(light.effect(), light.direction(), light.roll(), light.alarmColor2(), light.reverseDir(), q.r(), q.g(), q.b(), q.a4() * b4, q.x4(), q.y4(), q.z4(), clientTick);
                vc.addVertex(mat, q.x1(), q.y1(), q.z1()).setColor((c1 >> 16) & 0xFF, (c1 >> 8) & 0xFF, c1 & 0xFF, (c1 >>> 24) & 0xFF);
                vc.addVertex(mat, q.x2(), q.y2(), q.z2()).setColor((c2 >> 16) & 0xFF, (c2 >> 8) & 0xFF, c2 & 0xFF, (c2 >>> 24) & 0xFF);
                vc.addVertex(mat, q.x3(), q.y3(), q.z3()).setColor((c3 >> 16) & 0xFF, (c3 >> 8) & 0xFF, c3 & 0xFF, (c3 >>> 24) & 0xFF);
                vc.addVertex(mat, q.x4(), q.y4(), q.z4()).setColor((c4 >> 16) & 0xFF, (c4 >> 8) & 0xFF, c4 & 0xFF, (c4 >>> 24) & 0xFF);
            }
        }
    }

    private static void submitPlacementPreview(SubmitNodeCollector collector, Vec3 cameraPos) {
        var ghost = LightPlacementPreview.capture();
        if (ghost == null) {
            return;
        }
        PoseStack poses = new PoseStack();
        poses.translate(ghost.pos().getX() - cameraPos.x, ghost.pos().getY() - cameraPos.y, ghost.pos().getZ() - cameraPos.z);
        collector.submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, vertices) ->
                ghost.draw((x, y, z, red, green, blue, alpha) -> vertices.addVertex(pose.pose(), x, y, z)
                        .setColor(red, green, blue, alpha)));
    }
}
