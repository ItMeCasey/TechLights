package net.drakma.techlights.forge;

import net.drakma.techlights.block.AbstractSwitchBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.SwitchBlock;
import net.drakma.techlights.block.TechLightBarBlock;
import net.drakma.techlights.block.TechLightBlock;
import net.drakma.techlights.block.entity.SwitchBlockEntity;
import net.drakma.techlights.block.entity.TechLightBlockEntity;
import net.drakma.techlights.client.ClientGuiHelper;
import net.drakma.techlights.client.RotateKey;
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
import net.drakma.techlights.network.StripControlData;
import net.drakma.techlights.platform.PlatformBridge;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Forge entrypoint for Tech Lights (1.21.1 - 26.4).
 */
@Mod(TechLightsRegistries.MOD_ID)
public class TechLightsForge {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TechLightsRegistries.MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TechLightsRegistries.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TechLightsRegistries.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TechLightsRegistries.MOD_ID);

    public TechLightsForge(FMLJavaModLoadingContext context) {
        ForgeVersionInit.init();
        PlatformBridge.Holder.init(new ForgePlatformBridge());
        TechLightsConfig.load(PlatformBridge.get().getConfigDir());

        AbstractTechLightBlock.setBlockEntityFactory(TechLightBlockEntity::new);
        AbstractSwitchBlock.setBlockEntityFactory(SwitchBlockEntity::new);

        TechLightsRegistries.SOUND_FLASHLIGHT_ON = SOUNDS.register("flashlight_on", () -> VersionBridge.get().createVariableSoundEvent("techlights", "flashlight_on"));
        TechLightsRegistries.SOUND_FLASHLIGHT_OFF = SOUNDS.register("flashlight_off", () -> VersionBridge.get().createVariableSoundEvent("techlights", "flashlight_off"));
        TechLightsRegistries.SOUND_TECH_LIGHT_PLACE = SOUNDS.register("tech_light_place", () -> VersionBridge.get().createVariableSoundEvent("techlights", "tech_light_place"));
        TechLightsRegistries.SOUND_TECH_LIGHT_BREAK = SOUNDS.register("tech_light_break", () -> VersionBridge.get().createVariableSoundEvent("techlights", "tech_light_break"));
        TechLightsRegistries.SOUND_SWITCH_ON = SOUNDS.register("switch_on", () -> VersionBridge.get().createVariableSoundEvent("techlights", "switch_on"));
        TechLightsRegistries.SOUND_SWITCH_OFF = SOUNDS.register("switch_off", () -> VersionBridge.get().createVariableSoundEvent("techlights", "switch_off"));

        List<RegistryObject<Block>> lightBlocks = new ArrayList<>();
        for (TechLightColor color : TechLightColor.values()) {
            RegistryObject<Block> block = BLOCKS.register(color.blockId(), () -> new TechLightBlock(color, VersionBridge.get().createBlockProperties()));
            TechLightsRegistries.LIGHT_BLOCKS.put(color, block);
            lightBlocks.add(block);
            ITEMS.register(color.blockId(), () -> new BlockItem(block.get(), VersionBridge.get().withItemId(new Item.Properties(), color.blockId())));

            RegistryObject<Item> item = ITEMS.register(color.itemId(), () -> new TechLightPlacementItem(color, new Item.Properties()));
            TechLightsRegistries.LIGHT_ITEMS.put(color, item);
        }

        RegistryObject<Block> techBarBlock = BLOCKS.register("tech_bar", () -> new TechLightBarBlock(VersionBridge.get().createBlockProperties()));
        TechLightsRegistries.TECH_BAR = techBarBlock;
        lightBlocks.add(techBarBlock);
        RegistryObject<Item> techBarItem = ITEMS.register("tech_bar", () -> new TechLightPlacementItem(TechLightStyle.BAR, TechLightColor.WHITE, new Item.Properties()));
        TechLightsRegistries.TECH_BAR_ITEM = techBarItem;

        for (TechLightStyle style : TechLightStyle.values()) {
            if (style == TechLightStyle.COMPACT || style == TechLightStyle.BAR) {
                continue;
            }
            for (TechLightColor color : TechLightColor.values()) {
                String id = style.blockId(color);
                RegistryObject<Block> block = BLOCKS.register(id, () -> new TechLightBlock(style, color, VersionBridge.get().createBlockProperties()));
                TechLightsRegistries.STYLED_LIGHT_BLOCKS.get(style).put(color, block);
                lightBlocks.add(block);

                RegistryObject<Item> item = ITEMS.register(id, () -> new TechLightPlacementItem(style, color, new Item.Properties()));
                TechLightsRegistries.STYLED_LIGHT_ITEMS.get(style).put(color, item);
            }
        }

        RegistryObject<Block> switchBlock = BLOCKS.register("switch_block", () -> new SwitchBlock(VersionBridge.get().createBlockProperties()));
        TechLightsRegistries.SWITCH_BLOCK = switchBlock;
        ITEMS.register("switch_block", () -> new BlockItem(switchBlock.get(), VersionBridge.get().withItemId(new Item.Properties(), "switch_block")));

        RegistryObject<Item> techSwitch = ITEMS.register("tech_switch", () -> new TechSwitchItem(new Item.Properties()));
        TechLightsRegistries.TECH_SWITCH = techSwitch;

        RegistryObject<Item> screwdriver = ITEMS.register("screwdriver", () -> new ScrewdriverItem(new Item.Properties()));
        TechLightsRegistries.SCREWDRIVER = screwdriver;

        RegistryObject<Item> stripRemote = ITEMS.register("strip_remote", () -> new StripRemoteItem(new Item.Properties()));
        TechLightsRegistries.STRIP_REMOTE = stripRemote;

        RegistryObject<Item> lightingGuide = ITEMS.register("lighting_guide", () -> new GuideBookItem(new Item.Properties()));
        TechLightsRegistries.LIGHTING_GUIDE = lightingGuide;

        TechLightsRegistries.TECH_LIGHT_BLOCK_ENTITY = BLOCK_ENTITIES.register("tech_light_white", () -> {
            Block[] blocks = lightBlocks.stream().map(RegistryObject::get).toArray(Block[]::new);
            return PlatformBridge.get().createBlockEntityType(TechLightBlockEntity::new, blocks);
        });

        TechLightsRegistries.SWITCH_BLOCK_ENTITY = BLOCK_ENTITIES.register("switch_block", () ->
                PlatformBridge.get().createBlockEntityType(SwitchBlockEntity::new, switchBlock.get()));

        ForgeVersionInit.registerCreativeTab(
                context,
                "tech_lights_creative",
                () -> new ItemStack(TechLightsRegistries.LIGHT_ITEMS.get(TechLightColor.WHITE).get()),
                output -> {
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
                }
        );

        ForgeVersionInit.registerAll(context, SOUNDS, BLOCKS, ITEMS, BLOCK_ENTITIES);
        ForgeVersionInit.initNetworking();
        ForgeVersionInit.initClient(context);
    }

    private static final class ForgePlatformBridge implements PlatformBridge {
        @Override
        public Path getConfigDir() {
            return FMLPaths.CONFIGDIR.get();
        }

        @Override
        public BlockBehaviour.Properties applyTechLightSound(BlockBehaviour.Properties properties) {
            return ForgeVersionInit.applyTechLightSound(properties);
        }

        @Override
        public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
                BiFunction<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, T> factory,
                Block... blocks) {
            return ForgeVersionInit.createBlockEntityType(factory, blocks);
        }

        @Override
        public void sendStripControl(StripControlData payload) {
            ForgeVersionInit.sendToServer(payload);
        }

        @Override
        public void sendBeaconControl(BeaconControlData payload) {
            ForgeVersionInit.sendToServer(payload);
        }

        @Override
        public void sendPlacementRotation(PlacementRotationData payload) {
            ForgeVersionInit.sendToServer(payload);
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
