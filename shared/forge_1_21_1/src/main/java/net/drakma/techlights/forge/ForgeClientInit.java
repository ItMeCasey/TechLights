package net.drakma.techlights.forge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.FallbackLightRenderer;
import net.drakma.techlights.client.RotateKey;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Client setup. Kept apart so a dedicated server never loads a class that names client-only types. */
final class ForgeClientInit {
    private ForgeClientInit() {
    }

    static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterColorHandlersEvent.Block e) ->
                e.register(TechBarColorProvider::getColor, TechLightsRegistries.TECH_BAR.get()));
        FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterKeyMappingsEvent e) ->
                e.register(RotateKey.MAPPING));
        MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                FallbackLightRenderer.render(new PoseStack(), e.getCamera(), Minecraft.getInstance().renderBuffers().bufferSource());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientLightRegistry.clear());
    }
}
