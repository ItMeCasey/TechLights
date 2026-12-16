package net.drakma.techlights.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * The two passes of the colored glow. Both are vanilla's lightning setup without the per-frame depth sort,
 * which quads lying on block faces do not need; the tint pass multiplies the surface instead of adding to it.
 */
final class GlowRenderTypes {
    private static final RenderPipeline TINT_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation("pipeline/techlights_tint")
            .withVertexShader("core/rendertype_lightning")
            .withFragmentShader("core/rendertype_lightning")
            .withColorTargetState(new ColorTargetState(new BlendFunction(SourceFactor.DST_COLOR, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE)))
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();
    private static final RenderType TINT = RenderType.create("techlights_tint",
            RenderSetup.builder(TINT_PIPELINE).createRenderSetup());
    private static final RenderType GLOW = RenderType.create("techlights_glow",
            RenderSetup.builder(RenderPipelines.LIGHTNING).setOutputTarget(OutputTarget.WEATHER_TARGET).createRenderSetup());

    private GlowRenderTypes() {
    }

    static RenderType tint() {
        return TINT;
    }

    static RenderType glow() {
        return GLOW;
    }
}
