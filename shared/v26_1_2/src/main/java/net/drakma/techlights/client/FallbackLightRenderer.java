package net.drakma.techlights.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.function.Consumer;

/**
 * MC 26.1.2 surface-projected additive colored light renderer (disabled when an Iris/Oculus shader pack is active).
 */
public final class FallbackLightRenderer {
    private FallbackLightRenderer() {
    }

    public static Consumer<PoseStack> legacyRenderHook() {
        return FallbackLightRenderer::render;
    }

    private static void render(PoseStack poseStack) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        renderPlacementPreview(poseStack, camera, bufferSource);
        if (!GlowRenderer.hasWork(mc.level)) {
            return;
        }
        Vec3 camPos = camera.position();
        var look = camera.forwardVector();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = poseStack.last().pose();
        GlowRenderer.prepare(mc.level, camPos.x, camPos.y, camPos.z, look.x(), look.y(), look.z(), mc.gui.getGuiTicks());
        if (GlowRenderer.tinted()) {
            VertexConsumer tint = bufferSource.getBuffer(GlowRenderTypes.tint());
            GlowRenderer.emitTint((x, y, z, red, green, blue, alpha) -> tint.addVertex(mat, x, y, z).setColor(red, green, blue, alpha));
            bufferSource.endBatch(GlowRenderTypes.tint());
        }
        VertexConsumer glow = bufferSource.getBuffer(GlowRenderTypes.glow());
        GlowRenderer.emitGlow((x, y, z, red, green, blue, alpha) -> glow.addVertex(mat, x, y, z).setColor(red, green, blue, alpha));
        bufferSource.endBatch(GlowRenderTypes.glow());
        poseStack.popPose();
    }

    private static void renderPlacementPreview(PoseStack poses, Camera camera, MultiBufferSource buffers) {
        var ghost = LightPlacementPreview.capture();
        if (ghost == null) {
            return;
        }
        Vec3 cameraPos = camera.position();
        poses.pushPose();
        poses.translate(ghost.pos().getX() - cameraPos.x, ghost.pos().getY() - cameraPos.y, ghost.pos().getZ() - cameraPos.z);
        var matrix = poses.last().pose();
        var vertices = buffers.getBuffer(RenderTypes.lightning());
        ghost.draw((x, y, z, red, green, blue, alpha) -> vertices.addVertex(matrix, x, y, z).setColor(red, green, blue, alpha));
        poses.popPose();
    }
}
