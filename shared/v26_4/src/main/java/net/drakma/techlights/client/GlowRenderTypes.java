package net.drakma.techlights.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * The two passes of the colored glow. Both are vanilla's lightning setup without the per-frame depth sort,
 * which quads lying on block faces do not need; the tint pass multiplies the surface instead of adding to it.
 */
final class GlowRenderTypes {
    private static final RenderPipeline TINT_PIPELINE = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.GLOBALS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withLocation("pipeline/techlights_tint")
            .withVertexShader("core/rendertype_lightning")
            .withFragmentShader("core/rendertype_lightning")
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ONE_MINUS_SRC_ALPHA, BlendFactor.ZERO, BlendFactor.ONE)))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();
    private static final RenderType TINT = RenderType.create("techlights_tint",
            RenderSetup.builder(stage -> stage == null ? TINT_PIPELINE : null).createRenderSetup());
    private static final RenderType GLOW = RenderType.create("techlights_glow",
            RenderSetup.builder(stage -> RenderPipelines.additiveVisualEffect(
                    new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.QUADS, stage))).createRenderSetup());

    private GlowRenderTypes() {
    }

    static RenderType tint() {
        return TINT;
    }

    static RenderType glow() {
        return GLOW;
    }
}
