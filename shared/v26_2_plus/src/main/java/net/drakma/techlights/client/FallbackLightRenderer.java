package net.drakma.techlights.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * Surface-projected additive colored light renderer (disabled when an Iris/Oculus shader pack is active).
 */
public final class FallbackLightRenderer {
    private FallbackLightRenderer() {
    }

    public static Consumer<PoseStack> legacyRenderHook() {
        return null;
    }

    public static void submit(SubmitNodeCollector collector, Vec3 camPos, long clientTick) {
        submitPlacementPreview(collector, camPos);
        Minecraft mc = Minecraft.getInstance();
        var level = mc.level;
        if (!GlowRenderer.hasWork(level)) {
            return;
        }
        var look = mc.gameRenderer.mainCamera().forwardVector();
        float lookX = look.x(), lookY = look.y(), lookZ = look.z();
        PoseStack poseStack = new PoseStack();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        GlowRenderer.prepare(level, camPos.x, camPos.y, camPos.z, lookX, lookY, lookZ, clientTick);
        if (GlowRenderer.tinted()) {
            collector.submitCustomGeometry(poseStack, GlowRenderTypes.tint(), (pose, vertices) ->
                    GlowRenderer.emitTint((x, y, z, red, green, blue, alpha) -> vertices.addVertex(pose.pose(), x, y, z)
                            .setColor(red, green, blue, alpha)));
        }
        collector.submitCustomGeometry(poseStack, GlowRenderTypes.glow(), (pose, vertices) ->
                GlowRenderer.emitGlow((x, y, z, red, green, blue, alpha) -> vertices.addVertex(pose.pose(), x, y, z)
                        .setColor(red, green, blue, alpha)));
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
