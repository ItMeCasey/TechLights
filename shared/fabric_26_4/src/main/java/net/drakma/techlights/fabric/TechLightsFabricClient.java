package net.drakma.techlights.fabric;

import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.RotateKey;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.KeyMapping;

public class TechLightsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category.register(RotateKey.CATEGORY_ID);
        KeyMappingHelper.registerKeyMapping(RotateKey.MAPPING);
        BlockColorRegistry.register(TechBarColorProvider.createSources(), TechLightsRegistries.TECH_BAR.get());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientLightRegistry.clear());
    }
}
