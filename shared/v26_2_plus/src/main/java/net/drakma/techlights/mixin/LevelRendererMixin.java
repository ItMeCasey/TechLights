package net.drakma.techlights.mixin;

import net.drakma.techlights.client.FallbackLightRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Inject(method = "submitFeatures", at = @At("TAIL"))
    private void techlights$submitColoredLights(LevelRenderState state, SubmitNodeCollector collector,
                                               boolean translucentOnly, CallbackInfo ci) {
        FallbackLightRenderer.submit(collector, state.cameraRenderState.pos, state.gameTime);
    }
}
