package net.drakma.techlights.neoforge;

import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.FallbackLightRenderer;
import net.drakma.techlights.client.RotateKey;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.client.NeoForgeShowcaseHook;
import net.drakma.techlights.item.ScrewdriverItem;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.V26_xVersionBridge;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.DeferredSoundType;

import java.util.function.BiFunction;

public final class NeoForgeVersionInit {
    private NeoForgeVersionInit() {
    }

    public static void init() {
        VersionBridge.Holder.init(new V26_xVersionBridge());
    }

    public static Item createScrewdriverItem(Item.Properties properties) {
        return new ScrewdriverItem(properties) {
            @Override
            public ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
                return new ItemStackTemplate(this);
            }
        };
    }

    public static void initClient(IEventBus modEventBus) {
        if (FMLEnvironment.getDist().isClient()) {
            modEventBus.addListener((RegisterColorHandlersEvent.BlockTintSources e) ->
                    e.register(TechBarColorProvider.createSources(), TechLightsRegistries.TECH_BAR.get()));
            modEventBus.addListener((RegisterKeyMappingsEvent e) -> {
                e.registerCategory(RotateKey.CATEGORY);
                e.register(RotateKey.MAPPING);
            });
            var renderHook = FallbackLightRenderer.legacyRenderHook();
            if (renderHook != null) {
                NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterTranslucentBlocks e) ->
                        renderHook.accept(e.getPoseStack()));
            }
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientLightRegistry.clear());
            NeoForgeShowcaseHook.init();
        }
    }

    public static BlockBehaviour.Properties applyTechLightSound(BlockBehaviour.Properties properties) {
        return properties.sound(new DeferredSoundType(
                1.0f, 1.0f,
                () -> TechLightsRegistries.SOUND_TECH_LIGHT_BREAK.get(),
                () -> SoundEvents.METAL_STEP,
                () -> TechLightsRegistries.SOUND_TECH_LIGHT_PLACE.get(),
                () -> SoundEvents.METAL_HIT,
                () -> SoundEvents.METAL_FALL
        ));
    }

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BiFunction<BlockPos, BlockState, T> factory,
            Block... blocks) {
        return new BlockEntityType<>(factory::apply, blocks);
    }
}
