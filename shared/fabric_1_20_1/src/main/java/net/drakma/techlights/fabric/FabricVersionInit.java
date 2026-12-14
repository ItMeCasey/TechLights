package net.drakma.techlights.fabric;

import net.drakma.techlights.network.BeaconControlData;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.network.BeaconControlHandler;
import net.drakma.techlights.network.StripControlData;
import net.drakma.techlights.network.StripControlHandler;
import net.drakma.techlights.platform.AbstractLegacyVersionBridge;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FabricVersionInit {
    private static final ResourceLocation STRIP_CHANNEL = new ResourceLocation(TechLightsRegistries.MOD_ID, "strip_control");
    private static final ResourceLocation BEACON_CHANNEL = new ResourceLocation(TechLightsRegistries.MOD_ID, "beacon_control");
    private static final ResourceLocation PLACEMENT_ROTATION_CHANNEL = new ResourceLocation(TechLightsRegistries.MOD_ID, "placement_rotation");


    private FabricVersionInit() {
    }

    public static void init() {
        VersionBridge.Holder.init(new AbstractLegacyVersionBridge() {
            @Override
            public BlockBehaviour.Properties createBlockProperties() {
                return BlockBehaviour.Properties.of();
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
                return player.level();
            }
        });
    }

    public static void initNetworking() {
        ServerPlayNetworking.registerGlobalReceiver(STRIP_CHANNEL, (server, player, handler, buf, responseSender) -> {
            StripControlData data = StripControlData.read(buf);
            server.execute(() -> StripControlHandler.handle(player, data));
        });
        ServerPlayNetworking.registerGlobalReceiver(BEACON_CHANNEL, (server, player, handler, buf, responseSender) -> {
            BeaconControlData data = BeaconControlData.read(buf);
            server.execute(() -> BeaconControlHandler.handle(player, data));
        });

        ServerPlayNetworking.registerGlobalReceiver(PLACEMENT_ROTATION_CHANNEL, (server, player, handler, buf, responseSender) -> {
            PlacementRotationData data = PlacementRotationData.read(buf);
            server.execute(() -> data.apply(player));
        });
    }

    public static void sendToServer(StripControlData payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ClientPlayNetworking.send(STRIP_CHANNEL, buf);
    }

    public static void sendToServer(BeaconControlData payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ClientPlayNetworking.send(BEACON_CHANNEL, buf);
    }

    public static void sendToServer(PlacementRotationData payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ClientPlayNetworking.send(PLACEMENT_ROTATION_CHANNEL, buf);
    }

    public static SoundEvent registerSound(String path, SoundEvent sound) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, new ResourceLocation(TechLightsRegistries.MOD_ID, path), sound);
    }

    public static Block registerBlock(String path, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(TechLightsRegistries.MOD_ID, path), block);
    }

    public static Item registerItem(String path, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(TechLightsRegistries.MOD_ID, path), item);
    }

    public static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String path, BlockEntityType<T> type) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation(TechLightsRegistries.MOD_ID, path), type);
    }

    public static void registerCreativeTab(String path, Supplier<ItemStack> icon, Consumer<Consumer<ItemLike>> items) {
        CreativeModeTab tab = FabricItemGroup.builder()
                .title(Component.translatable("item_group.techlights." + path))
                .icon(icon)
                .displayItems((params, output) -> items.accept(output::accept))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, new ResourceLocation(TechLightsRegistries.MOD_ID, path), tab);
    }

    public static BlockBehaviour.Properties applyTechLightSound(BlockBehaviour.Properties properties) {
        return properties.sound(new SoundType(
                1.0f, 1.0f,
                TechLightsRegistries.SOUND_TECH_LIGHT_BREAK.get(),
                SoundEvents.METAL_STEP,
                TechLightsRegistries.SOUND_TECH_LIGHT_PLACE.get(),
                SoundEvents.METAL_HIT,
                SoundEvents.METAL_FALL
        ));
    }

    @SuppressWarnings("DataFlowIssue")
    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BiFunction<BlockPos, BlockState, T> factory,
            Block... blocks) {
        return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
    }
}
