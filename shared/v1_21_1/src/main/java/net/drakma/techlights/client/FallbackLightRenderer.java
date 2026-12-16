package net.drakma.techlights.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;

/**
 * MC 1.21.1 surface-projected additive colored light renderer (disabled when an Iris/Oculus shader pack is active).
 */
public final class FallbackLightRenderer {
    /** Vanilla's lightning state without the per-frame depth sort, which additive quads on block faces do not need. */
    private static final RenderType GLOW = new RenderType("techlights_glow", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 1536, false, false,
            () -> RenderType.lightning().setupRenderState(), () -> RenderType.lightning().clearRenderState()) {
    };

    /** Multiplies the surface toward the light's color. Drawn to the main target, which is what it multiplies. */
    private static final RenderType TINT = new RenderType("techlights_tint", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 1536, false, false, () -> {
                RenderType.lightning().setupRenderState();
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
                // A shader sets its own blend the first time it is applied; get that over with so ours stays.
                var shader = RenderSystem.getShader();
                if (shader != null) {
                    shader.apply();
                    shader.clear();
                }
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                        GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
            }, () -> RenderType.lightning().clearRenderState()) {
    };

    private FallbackLightRenderer() {
    }

    public static void render(PoseStack poseStack, Camera camera, MultiBufferSource bufferSource) {
        renderPlacementPreview(poseStack, camera, bufferSource);
        Minecraft mc = Minecraft.getInstance();
        if (!GlowRenderer.hasWork(mc.level)) {
            return;
        }
        if (bufferSource == null) {
            bufferSource = mc.renderBuffers().bufferSource();
        }

        Vec3 camPos = camera.getPosition();
        var look = camera.getLookVector();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        var mat = poseStack.last().pose();
        GlowRenderer.prepare(mc.level, camPos.x, camPos.y, camPos.z, look.x, look.y, look.z, mc.gui.getGuiTicks());
        if (GlowRenderer.tinted()) {
            draw(bufferSource, TINT, mat, true);
        }
        draw(bufferSource, GLOW, mat, false);
        poseStack.popPose();
    }

    private static void draw(MultiBufferSource bufferSource, RenderType type, org.joml.Matrix4f mat, boolean tint) {
        VertexConsumer vertices = bufferSource.getBuffer(type);
        LightPlacementPreview.Vertex out = (x, y, z, red, green, blue, alpha) -> vertices.addVertex(mat, x, y, z).setColor(red, green, blue, alpha);
        if (tint) {
            GlowRenderer.emitTint(out);
        } else {
            GlowRenderer.emitGlow(out);
        }
        if (bufferSource instanceof MultiBufferSource.BufferSource buffers) {
            buffers.endBatch(type);
        }
    }

    private static void renderPlacementPreview(PoseStack poses, Camera camera, MultiBufferSource buffers) {
        var ghost = LightPlacementPreview.capture();
        if (ghost == null) {
            return;
        }
        Vec3 cameraPos = camera.getPosition();
        poses.pushPose();
        poses.translate(ghost.pos().getX() - cameraPos.x, ghost.pos().getY() - cameraPos.y, ghost.pos().getZ() - cameraPos.z);
        var matrix = poses.last().pose();
        var vertices = buffers.getBuffer(RenderType.lightning());
        ghost.draw((x, y, z, red, green, blue, alpha) -> vertices.addVertex(matrix, x, y, z).setColor(red, green, blue, alpha));
        poses.popPose();
    }
}
