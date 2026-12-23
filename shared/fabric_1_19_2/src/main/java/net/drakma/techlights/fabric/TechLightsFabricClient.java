package net.drakma.techlights.fabric;

import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.FallbackLightRenderer;
import net.drakma.techlights.client.RotateKey;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public class TechLightsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(RotateKey.MAPPING);
        ColorProviderRegistry.BLOCK.register(TechBarColorProvider::getColor, TechLightsRegistries.TECH_BAR.get());
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
                FallbackLightRenderer.render(context.matrixStack(), context.camera(), context.consumers()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientLightRegistry.clear());
    }
}
