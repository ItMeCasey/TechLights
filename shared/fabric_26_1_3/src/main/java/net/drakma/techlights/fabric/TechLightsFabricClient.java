package net.drakma.techlights.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.FallbackLightRenderer;
import net.drakma.techlights.client.RotateKey;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;

public class TechLightsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category.register(RotateKey.CATEGORY_ID);
        KeyMappingHelper.registerKeyMapping(RotateKey.MAPPING);
        BlockColorRegistry.register(TechBarColorProvider.createSources(), TechLightsRegistries.TECH_BAR.get());
        var renderHook = FallbackLightRenderer.legacyRenderHook();
        if (renderHook != null) {
            LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(context ->
                    renderHook.accept(new PoseStack()));
        }
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientLightRegistry.clear());
    }
}
