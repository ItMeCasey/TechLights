package net.drakma.techlights.fabric;

import net.drakma.techlights.block.AbstractSwitchBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.SwitchBlock;
import net.drakma.techlights.block.TechLightBarBlock;
import net.drakma.techlights.block.TechLightBlock;
import net.drakma.techlights.block.entity.SwitchBlockEntity;
import net.drakma.techlights.block.entity.TechLightBlockEntity;
import net.drakma.techlights.client.BoundKey;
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
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Fabric entrypoint for Tech Lights (1.21.1 - 26.4).
 */
public class TechLightsFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricVersionInit.init();

        SoundEvent flashlightOn = FabricVersionInit.registerSound("flashlight_on", VersionBridge.get().createVariableSoundEvent("techlights", "flashlight_on"));
        SoundEvent flashlightOff = FabricVersionInit.registerSound("flashlight_off", VersionBridge.get().createVariableSoundEvent("techlights", "flashlight_off"));
        SoundEvent lightPlace = FabricVersionInit.registerSound("tech_light_place", VersionBridge.get().createVariableSoundEvent("techlights", "tech_light_place"));
        SoundEvent lightBreak = FabricVersionInit.registerSound("tech_light_break", VersionBridge.get().createVariableSoundEvent("techlights", "tech_light_break"));
        SoundEvent switchOn = FabricVersionInit.registerSound("switch_on", VersionBridge.get().createVariableSoundEvent("techlights", "switch_on"));
        SoundEvent switchOff = FabricVersionInit.registerSound("switch_off", VersionBridge.get().createVariableSoundEvent("techlights", "switch_off"));

        TechLightsRegistries.SOUND_FLASHLIGHT_ON = () -> flashlightOn;
        TechLightsRegistries.SOUND_FLASHLIGHT_OFF = () -> flashlightOff;
        TechLightsRegistries.SOUND_TECH_LIGHT_PLACE = () -> lightPlace;
        TechLightsRegistries.SOUND_TECH_LIGHT_BREAK = () -> lightBreak;
        TechLightsRegistries.SOUND_SWITCH_ON = () -> switchOn;
        TechLightsRegistries.SOUND_SWITCH_OFF = () -> switchOff;

        PlatformBridge.Holder.init(new FabricPlatformBridge());
        TechLightsConfig.load(PlatformBridge.get().getConfigDir());

        AbstractTechLightBlock.setBlockEntityFactory(TechLightBlockEntity::new);
        AbstractSwitchBlock.setBlockEntityFactory(SwitchBlockEntity::new);

        List<Block> lightBlocks = new ArrayList<>();
        for (TechLightColor color : TechLightColor.values()) {
            Block block = FabricVersionInit.registerBlock(color.blockId(), new TechLightBlock(color, VersionBridge.get().createBlockProperties()));
            TechLightsRegistries.LIGHT_BLOCKS.put(color, () -> block);
            lightBlocks.add(block);

            FabricVersionInit.registerItem(color.blockId(), new BlockItem(block, VersionBridge.get().withItemId(new Item.Properties(), color.blockId())));
            Item item = FabricVersionInit.registerItem(color.itemId(), new TechLightPlacementItem(color, new Item.Properties()));
            TechLightsRegistries.LIGHT_ITEMS.put(color, () -> item);
        }

        Block techBarBlock = FabricVersionInit.registerBlock("tech_bar", new TechLightBarBlock(VersionBridge.get().createBlockProperties()));
        TechLightsRegistries.TECH_BAR = () -> techBarBlock;
        lightBlocks.add(techBarBlock);
        Item techBarItem = FabricVersionInit.registerItem("tech_bar", new TechLightPlacementItem(TechLightStyle.BAR, TechLightColor.WHITE, new Item.Properties()));
        TechLightsRegistries.TECH_BAR_ITEM = () -> techBarItem;

        for (TechLightStyle style : TechLightStyle.values()) {
            if (style == TechLightStyle.COMPACT || style == TechLightStyle.BAR) {
                continue;
            }
            for (TechLightColor color : TechLightColor.values()) {
                String id = style.blockId(color);
                Block block = FabricVersionInit.registerBlock(id, new TechLightBlock(style, color, VersionBridge.get().createBlockProperties()));
                TechLightsRegistries.STYLED_LIGHT_BLOCKS.get(style).put(color, () -> block);
                lightBlocks.add(block);

                Item item = FabricVersionInit.registerItem(id, new TechLightPlacementItem(style, color, new Item.Properties()));
                TechLightsRegistries.STYLED_LIGHT_ITEMS.get(style).put(color, () -> item);
            }
        }

        Block switchBlock = FabricVersionInit.registerBlock("switch_block", new SwitchBlock(VersionBridge.get().createBlockProperties()));
        TechLightsRegistries.SWITCH_BLOCK = () -> switchBlock;
        FabricVersionInit.registerItem("switch_block", new BlockItem(switchBlock, VersionBridge.get().withItemId(new Item.Properties(), "switch_block")));

        Item techSwitch = FabricVersionInit.registerItem("tech_switch", new TechSwitchItem(new Item.Properties()));
        TechLightsRegistries.TECH_SWITCH = () -> techSwitch;

        Item screwdriver = FabricVersionInit.registerItem("screwdriver", new ScrewdriverItem(new Item.Properties()));
        TechLightsRegistries.SCREWDRIVER = () -> screwdriver;

        Item stripRemote = FabricVersionInit.registerItem("strip_remote", new StripRemoteItem(new Item.Properties()));
        TechLightsRegistries.STRIP_REMOTE = () -> stripRemote;

        Item lightingGuide = FabricVersionInit.registerItem("lighting_guide", new GuideBookItem(new Item.Properties()));
        TechLightsRegistries.LIGHTING_GUIDE = () -> lightingGuide;

        BlockEntityType<TechLightBlockEntity> lightBeType = FabricVersionInit.registerBlockEntity(
                "tech_light_white",
                PlatformBridge.get().createBlockEntityType(TechLightBlockEntity::new, lightBlocks.toArray(Block[]::new))
        );
        TechLightsRegistries.TECH_LIGHT_BLOCK_ENTITY = () -> lightBeType;

        BlockEntityType<SwitchBlockEntity> switchBeType = FabricVersionInit.registerBlockEntity(
                "switch_block",
                PlatformBridge.get().createBlockEntityType(SwitchBlockEntity::new, switchBlock)
        );
        TechLightsRegistries.SWITCH_BLOCK_ENTITY = () -> switchBeType;

        FabricVersionInit.registerCreativeTab(
                "tech_lights_creative",
                () -> new ItemStack(TechLightsRegistries.LIGHT_ITEMS.get(TechLightColor.WHITE).get()),
                output -> {
                    output.accept(techSwitch);
                    output.accept(screwdriver);
                    output.accept(stripRemote);
                    output.accept(lightingGuide);
                    output.accept(techBarItem);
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
        FabricVersionInit.initNetworking();
    }

    private static final class FabricPlatformBridge implements PlatformBridge {
        @Override
        public Path getConfigDir() {
            return FabricLoader.getInstance().getConfigDir();
        }

        @Override
        public BlockBehaviour.Properties applyTechLightSound(BlockBehaviour.Properties properties) {
            return FabricVersionInit.applyTechLightSound(properties);
        }

        @Override
        public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
                BiFunction<BlockPos, BlockState, T> factory,
                Block... blocks) {
            return FabricVersionInit.createBlockEntityType(factory, blocks);
        }

        @Override
        public void sendStripControl(StripControlData payload) {
            FabricVersionInit.sendToServer(payload);
        }

        @Override
        public void sendBeaconControl(BeaconControlData payload) {
            FabricVersionInit.sendToServer(payload);
        }

        @Override
        public void sendPlacementRotation(PlacementRotationData payload) {
            FabricVersionInit.sendToServer(payload);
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
            return BoundKey.isDown(RotateKey.MAPPING);
        }
    }
}
