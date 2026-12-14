package net.drakma.techlights.forge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.client.FallbackLightRenderer;
import net.drakma.techlights.client.TechBarColorProvider;
import net.drakma.techlights.network.BeaconControlData;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.network.BeaconControlHandler;
import net.drakma.techlights.network.StripControlData;
import net.drakma.techlights.network.StripControlHandler;
import net.drakma.techlights.platform.AbstractLegacyVersionBridge;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.event.CreativeModeTabEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ForgeVersionInit {
    private static SimpleChannel channel;

    private ForgeVersionInit() {
    }

    public static void init() {
        VersionBridge.Holder.init(new AbstractLegacyVersionBridge() {
            @Override
            public BlockBehaviour.Properties createBlockProperties() {
                return BlockBehaviour.Properties.of(Material.METAL);
            }

            @Override
            public SoundEvent createVariableSoundEvent(String namespace, String path) {
                return SoundEvent.createVariableRangeEvent(id(namespace, path));
            }

            @Override
            public TagKey<Block> createBlockTag(String namespace, String path) {
                return TagKey.create(Registries.BLOCK, id(namespace, path));
            }

            @Override
            public Level getPlayerLevel(ServerPlayer player) {
                return player.getLevel();
            }
        });
    }

    public static void initNetworking() {
        channel = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(TechLightsRegistries.MOD_ID, "main"),
                () -> "1",
                "1"::equals,
                "1"::equals
        );
        channel.messageBuilder(StripControlData.class, 0)
                .encoder(StripControlData::write)
                .decoder(StripControlData::read)
                .consumerMainThread((p, ctxSupplier) -> {
                    var ctx = ctxSupplier.get();
                    ctx.enqueueWork(() -> {
                        ServerPlayer sp = ctx.getSender();
                        if (sp != null) {
                            StripControlHandler.handle(sp, p);
                        }
                    });
                    ctx.setPacketHandled(true);
                })
                .add();
        channel.messageBuilder(BeaconControlData.class, 1)
                .encoder(BeaconControlData::write)
                .decoder(BeaconControlData::read)
                .consumerMainThread((p, ctxSupplier) -> {
                    var ctx = ctxSupplier.get();
                    ctx.enqueueWork(() -> {
                        ServerPlayer sp = ctx.getSender();
                        if (sp != null) {
                            BeaconControlHandler.handle(sp, p);
                        }
                    });
                    ctx.setPacketHandled(true);
                })
                .add();

        channel.messageBuilder(PlacementRotationData.class, 2)
                .encoder(PlacementRotationData::write)
                .decoder(PlacementRotationData::read)
                .consumerMainThread((p, ctxSupplier) -> {
                    var ctx = ctxSupplier.get();
                    ctx.enqueueWork(() -> {
                        ServerPlayer sp = ctx.getSender();
                        if (sp != null) {
                            p.apply(sp);
                        }
                    });
                    ctx.setPacketHandled(true);
                })
                .add();
    }

    public static void sendToServer(StripControlData payload) {
        if (channel != null) {
            channel.sendToServer(payload);
        }
    }

    public static void sendToServer(BeaconControlData payload) {
        if (channel != null) {
            channel.sendToServer(payload);
        }
    }

    public static void sendToServer(PlacementRotationData payload) {
        if (channel != null) {
            channel.sendToServer(payload);
        }
    }

    @SuppressWarnings("removal")
    public static void initClient() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterColorHandlersEvent.Block e) ->
                    e.register(TechBarColorProvider::getColor, TechLightsRegistries.TECH_BAR.get()));
            MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
                if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                    FallbackLightRenderer.render(new PoseStack(), e.getCamera(), Minecraft.getInstance().renderBuffers().bufferSource());
                }
            });
            MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientLightRegistry.clear());
        }
    }

    @SuppressWarnings("removal")
    public static void registerCreativeTab(FMLJavaModLoadingContext context, String path, Supplier<ItemStack> icon, Consumer<Consumer<ItemLike>> items) {
        context.getModEventBus().addListener((CreativeModeTabEvent.Register e) ->
                e.registerCreativeModeTab(new ResourceLocation(TechLightsRegistries.MOD_ID, path), builder ->
                        builder.title(Component.translatable("item_group.techlights." + path))
                                .icon(icon)
                                .displayItems((params, output) -> items.accept(output::accept))));
    }

    @SuppressWarnings("removal")
    public static void registerAll(FMLJavaModLoadingContext context, DeferredRegister<?>... registers) {
        var bus = context.getModEventBus();
        for (DeferredRegister<?> register : registers) {
            register.register(bus);
        }
    }

    public static BlockBehaviour.Properties applyTechLightSound(BlockBehaviour.Properties properties) {
        return properties.sound(new ForgeSoundType(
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
