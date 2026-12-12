package net.drakma.techlights.neoforge;

import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.FallbackLightRenderer;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.item.ScrewdriverItem;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.V1_21_1VersionBridge;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.DeferredSoundType;

import java.util.function.BiFunction;

public final class NeoForgeVersionInit {
    private NeoForgeVersionInit() {
    }

    public static void init() {
        VersionBridge.Holder.init(new V1_21_1VersionBridge());
    }

    public static Item createScrewdriverItem(Item.Properties properties) {
        return new ScrewdriverItem(properties);
    }

    public static void initClient(IEventBus modEventBus) {
        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener((RegisterColorHandlersEvent.Block e) ->
                    e.register(TechBarColorProvider::getColor, TechLightsRegistries.TECH_BAR.get()));
            NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
                if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                    FallbackLightRenderer.render(e.getPoseStack(), e.getCamera(), Minecraft.getInstance().renderBuffers().bufferSource());
                }
            });
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientLightRegistry.clear());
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

    @SuppressWarnings("DataFlowIssue")
    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BiFunction<BlockPos, BlockState, T> factory,
            Block... blocks) {
        return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
    }
}
