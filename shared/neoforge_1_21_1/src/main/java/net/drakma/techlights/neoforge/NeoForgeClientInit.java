package net.drakma.techlights.neoforge;

import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.FallbackLightRenderer;
import net.drakma.techlights.client.RotateKey;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client setup. Kept apart so a dedicated server never loads a class that names client-only types. */
final class NeoForgeClientInit {
    private NeoForgeClientInit() {
    }

    static void init(IEventBus modEventBus) {
        modEventBus.addListener((RegisterColorHandlersEvent.Block e) ->
                e.register(TechBarColorProvider::getColor, TechLightsRegistries.TECH_BAR.get()));
        modEventBus.addListener((RegisterKeyMappingsEvent e) -> e.register(RotateKey.MAPPING));
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                FallbackLightRenderer.render(e.getPoseStack(), e.getCamera(), Minecraft.getInstance().renderBuffers().bufferSource());
            }
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientLightRegistry.clear());
    }
}
