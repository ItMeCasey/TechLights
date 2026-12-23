package net.drakma.techlights.neoforge;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.drakma.techlights.block.AbstractSwitchBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.SwitchBlock;
import net.drakma.techlights.block.TechLightBarBlock;
import net.drakma.techlights.block.TechLightBlock;
import net.drakma.techlights.block.entity.SwitchBlockEntity;
import net.drakma.techlights.block.entity.TechLightBlockEntity;
import net.drakma.techlights.client.ClientGuiHelper;
import net.drakma.techlights.client.RotateKey;
import net.drakma.techlights.client.SurfaceLightCache;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.drakma.techlights.core.TechLightsConfig;
import net.drakma.techlights.item.GuideBookItem;
import net.drakma.techlights.item.ScrewdriverItem;
import net.drakma.techlights.item.StripRemoteItem;
import net.drakma.techlights.item.TechLightPlacementItem;
import net.drakma.techlights.item.TechSwitchItem;
import net.drakma.techlights.network.BeaconControlData;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.network.BeaconControlHandler;
import net.drakma.techlights.network.BeaconControlPayload;
import net.drakma.techlights.network.PlacementRotationPayload;
import net.drakma.techlights.network.StripControlData;
import net.drakma.techlights.network.StripControlHandler;
import net.drakma.techlights.network.StripControlPayload;
import net.drakma.techlights.platform.PlatformBridge;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.drakma.techlights.world.ShowcaseBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * NeoForge entrypoint for Tech Lights (1.21.1 - 26.4).
 */
@Mod(TechLightsRegistries.MOD_ID)
public class TechLightsNeoForge {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TechLightsRegistries.MOD_ID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TechLightsRegistries.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TechLightsRegistries.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TechLightsRegistries.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TechLightsRegistries.MOD_ID);

    public TechLightsNeoForge(IEventBus modEventBus) {
        NeoForgeVersionInit.init();
        PlatformBridge.Holder.init(new NeoForgePlatformBridge());
        TechLightsConfig.load(PlatformBridge.get().getConfigDir());

        AbstractTechLightBlock.setBlockEntityFactory(TechLightBlockEntity::new);
        AbstractSwitchBlock.setBlockEntityFactory(SwitchBlockEntity::new);

        TechLightsRegistries.SOUND_FLASHLIGHT_ON = SOUNDS.register("flashlight_on", () -> VersionBridge.get().createVariableSoundEvent("techlights", "flashlight_on"));
        TechLightsRegistries.SOUND_FLASHLIGHT_OFF = SOUNDS.register("flashlight_off", () -> VersionBridge.get().createVariableSoundEvent("techlights", "flashlight_off"));
        TechLightsRegistries.SOUND_TECH_LIGHT_PLACE = SOUNDS.register("tech_light_place", () -> VersionBridge.get().createVariableSoundEvent("techlights", "tech_light_place"));
        TechLightsRegistries.SOUND_TECH_LIGHT_BREAK = SOUNDS.register("tech_light_break", () -> VersionBridge.get().createVariableSoundEvent("techlights", "tech_light_break"));
        TechLightsRegistries.SOUND_SWITCH_ON = SOUNDS.register("switch_on", () -> VersionBridge.get().createVariableSoundEvent("techlights", "switch_on"));
        TechLightsRegistries.SOUND_SWITCH_OFF = SOUNDS.register("switch_off", () -> VersionBridge.get().createVariableSoundEvent("techlights", "switch_off"));

        List<DeferredBlock<Block>> lightBlocks = new ArrayList<>();
        for (TechLightColor color : TechLightColor.values()) {
            DeferredBlock<Block> block = BLOCKS.register(color.blockId(), () -> new TechLightBlock(color, VersionBridge.get().createBlockProperties()));
            TechLightsRegistries.LIGHT_BLOCKS.put(color, block);
            lightBlocks.add(block);
            ITEMS.register(color.blockId(), () -> new BlockItem(block.get(), VersionBridge.get().withItemId(new Item.Properties(), color.blockId())));

            DeferredItem<Item> item = ITEMS.register(color.itemId(), () -> new TechLightPlacementItem(color, new Item.Properties()));
            TechLightsRegistries.LIGHT_ITEMS.put(color, item);
        }

        DeferredBlock<Block> techBarBlock = BLOCKS.register("tech_bar", () -> new TechLightBarBlock(VersionBridge.get().createBlockProperties()));
        TechLightsRegistries.TECH_BAR = techBarBlock;
        lightBlocks.add(techBarBlock);
        DeferredItem<Item> techBarItem = ITEMS.register("tech_bar", () -> new TechLightPlacementItem(TechLightStyle.BAR, TechLightColor.WHITE, new Item.Properties()));
        TechLightsRegistries.TECH_BAR_ITEM = techBarItem;

        for (TechLightStyle style : TechLightStyle.values()) {
            if (style == TechLightStyle.COMPACT || style == TechLightStyle.BAR) {
                continue;
            }
            for (TechLightColor color : TechLightColor.values()) {
                String id = style.blockId(color);
                DeferredBlock<Block> block = BLOCKS.register(id, () -> new TechLightBlock(style, color, VersionBridge.get().createBlockProperties()));
                TechLightsRegistries.STYLED_LIGHT_BLOCKS.get(style).put(color, block);
                lightBlocks.add(block);

                DeferredItem<Item> item = ITEMS.register(id, () -> new TechLightPlacementItem(style, color, new Item.Properties()));
                TechLightsRegistries.STYLED_LIGHT_ITEMS.get(style).put(color, item);
            }
        }

        DeferredBlock<Block> switchBlock = BLOCKS.register("switch_block", () -> new SwitchBlock(VersionBridge.get().createBlockProperties()));
        TechLightsRegistries.SWITCH_BLOCK = switchBlock;
        ITEMS.register("switch_block", () -> new BlockItem(switchBlock.get(), VersionBridge.get().withItemId(new Item.Properties(), "switch_block")));

        DeferredItem<Item> techSwitch = ITEMS.register("tech_switch", () -> new TechSwitchItem(new Item.Properties()));
        TechLightsRegistries.TECH_SWITCH = techSwitch;

        DeferredItem<Item> screwdriver = ITEMS.register("screwdriver", () -> NeoForgeVersionInit.createScrewdriverItem(new Item.Properties()));
        TechLightsRegistries.SCREWDRIVER = screwdriver;

        DeferredItem<Item> stripRemote = ITEMS.register("strip_remote", () -> new StripRemoteItem(new Item.Properties()));
        TechLightsRegistries.STRIP_REMOTE = stripRemote;

        DeferredItem<Item> lightingGuide = ITEMS.register("lighting_guide", () -> new GuideBookItem(new Item.Properties()));
        TechLightsRegistries.LIGHTING_GUIDE = lightingGuide;

        TechLightsRegistries.TECH_LIGHT_BLOCK_ENTITY = BLOCK_ENTITIES.register("tech_light_white", () -> {
            Block[] blocks = lightBlocks.stream().map(DeferredHolder::get).toArray(Block[]::new);
            return PlatformBridge.get().createBlockEntityType(TechLightBlockEntity::new, blocks);
        });

        TechLightsRegistries.SWITCH_BLOCK_ENTITY = BLOCK_ENTITIES.register("switch_block", () ->
                PlatformBridge.get().createBlockEntityType(SwitchBlockEntity::new, switchBlock.get()));

        TABS.register("tech_lights_creative", () -> CreativeModeTab.builder()
                .title(Component.translatable("item_group.techlights.tech_lights_creative"))
                .icon(() -> new ItemStack(TechLightsRegistries.LIGHT_ITEMS.get(TechLightColor.WHITE).get()))
                .displayItems((params, output) -> {
                    output.accept(TechLightsRegistries.TECH_SWITCH.get());
                    output.accept(TechLightsRegistries.SCREWDRIVER.get());
                    output.accept(TechLightsRegistries.STRIP_REMOTE.get());
                    output.accept(TechLightsRegistries.LIGHTING_GUIDE.get());
                    output.accept(TechLightsRegistries.TECH_BAR_ITEM.get());
                    for (TechLightColor color : TechLightColor.values()) {
                        output.accept(TechLightsRegistries.LIGHT_ITEMS.get(color).get());
                    }
                    for (TechLightStyle style : TechLightStyle.values()) {
                        if (style == TechLightStyle.COMPACT || style == TechLightStyle.BAR) {
                            continue;
                        }
                        for (TechLightColor color : TechLightColor.values()) {
                            output.accept(TechLightsRegistries.getLightItem(style, color));
                        }
                    }
                })
                .withSearchBar()
                .build());

        SOUNDS.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        TABS.register(modEventBus);

        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> {
            var registrar = event.registrar("1");
            registrar.playToServer(
                    StripControlPayload.TYPE,
                    StripControlPayload.STREAM_CODEC,
                    (payload, ctx) -> ctx.enqueueWork(() -> {
                        if (ctx.player() instanceof ServerPlayer sp) {
                            StripControlHandler.handle(sp, payload.data());
                        }
                    })
            );
            registrar.playToServer(
                    BeaconControlPayload.TYPE,
                    BeaconControlPayload.STREAM_CODEC,
                    (payload, ctx) -> ctx.enqueueWork(() -> {
                        if (ctx.player() instanceof ServerPlayer sp) {
                            BeaconControlHandler.handle(sp, payload.data());
                        }
                    })
            );

            registrar.playToServer(
                    PlacementRotationPayload.TYPE,
                    PlacementRotationPayload.STREAM_CODEC,
                    (payload, ctx) -> ctx.enqueueWork(() -> {
                        if (ctx.player() instanceof ServerPlayer sp) {
                            payload.data().apply(sp);
                        }
                    })
            );
        });

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> {
            LiteralArgumentBuilder<CommandSourceStack> cmd = Commands.literal("techlights")
                    .then(Commands.literal("showcase").executes(ctx -> {
                        CommandSourceStack src = ctx.getSource();
                        BlockPos origin = BlockPos.containing(src.getPosition()).offset(-16, -1, -2);
                        ShowcaseBuilder.buildGallery(src.getLevel(), origin);
                        if (src.getPlayer() != null) {
                            src.getPlayer().teleportTo(origin.getX() + 16.5, origin.getY() + 1.0, origin.getZ() + 2.5);
                        }
                        src.sendSuccess(() -> Component.literal("§aBuilt Tech Lights Showcase Gallery!"), true);
                        return 1;
                    }))
                    .then(Commands.literal("reload").executes(ctx -> {
                        TechLightsConfig.load(PlatformBridge.get().getConfigDir());
                        SurfaceLightCache.clear();
                        ctx.getSource().sendSuccess(() -> Component.literal("§aReloaded techlights.json config!"), true);
                        return 1;
                    }));
            e.getDispatcher().register(cmd);
        });

        NeoForgeVersionInit.initClient(modEventBus);
    }

    private static final class NeoForgePlatformBridge implements PlatformBridge {
        @Override
        public Path getConfigDir() {
            return FMLPaths.CONFIGDIR.get();
        }

        @Override
        public BlockBehaviour.Properties applyTechLightSound(BlockBehaviour.Properties properties) {
            return NeoForgeVersionInit.applyTechLightSound(properties);
        }

        @Override
        public <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntityType<T> createBlockEntityType(
                java.util.function.BiFunction<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, T> factory,
                Block... blocks) {
            return NeoForgeVersionInit.createBlockEntityType(factory, blocks);
        }

        @Override
        public void sendStripControl(StripControlData payload) {
            var conn = Minecraft.getInstance().getConnection();
            if (conn != null) {
                conn.send(new ServerboundCustomPayloadPacket(new StripControlPayload(payload)));
            }
        }

        @Override
        public void sendBeaconControl(BeaconControlData payload) {
            var conn = Minecraft.getInstance().getConnection();
            if (conn != null) {
                conn.send(new ServerboundCustomPayloadPacket(new BeaconControlPayload(payload)));
            }
        }

        @Override
        public void sendPlacementRotation(PlacementRotationData payload) {
            var conn = Minecraft.getInstance().getConnection();
            if (conn != null) {
                conn.send(new ServerboundCustomPayloadPacket(new PlacementRotationPayload(payload)));
            }
        }

        @Override
        public void openStripRemoteScreen(BlockPos pos, boolean powerOn, int colorOrdinal, int alarmColor2Ordinal, int effectOrdinal, int brightness, boolean reverseDir) {
            ClientGuiHelper.openStripRemoteScreen(pos, powerOn, colorOrdinal, alarmColor2Ordinal, effectOrdinal, brightness, reverseDir);
        }

        @Override
        public void openBeaconScreen(BlockPos pos, int beamCount, int speed) {
            ClientGuiHelper.openBeaconScreen(pos, beamCount, speed);
        }

        @Override
        public void openGuideBookScreen() {
            ClientGuiHelper.openGuideBookScreen();
        }

        @Override
        public boolean isControlDown() {
            return ClientGuiHelper.isControlDown();
        }

        @Override
        public boolean isRotateKeyDown() {
            return RotateKey.MAPPING.isDown();
        }
    }
}
