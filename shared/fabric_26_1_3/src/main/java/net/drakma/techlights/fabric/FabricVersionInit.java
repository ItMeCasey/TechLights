package net.drakma.techlights.fabric;

import net.drakma.techlights.network.BeaconControlData;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.network.BeaconControlHandler;
import net.drakma.techlights.network.BeaconControlPayload;
import net.drakma.techlights.network.PlacementRotationPayload;
import net.drakma.techlights.network.StripControlData;
import net.drakma.techlights.network.StripControlHandler;
import net.drakma.techlights.network.StripControlPayload;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.V26_xVersionBridge;
import net.drakma.techlights.platform.VersionBridge;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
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
    private FabricVersionInit() {
    }

    public static void init() {
        VersionBridge.Holder.init(new V26_xVersionBridge());
    }

    public static void initNetworking() {
        PayloadTypeRegistry.serverboundPlay().register(StripControlPayload.TYPE, StripControlPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(StripControlPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> StripControlHandler.handle(ctx.player(), payload.data())));
        PayloadTypeRegistry.serverboundPlay().register(BeaconControlPayload.TYPE, BeaconControlPayload.STREAM_CODEC);

        PayloadTypeRegistry.serverboundPlay().register(PlacementRotationPayload.TYPE, PlacementRotationPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BeaconControlPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> BeaconControlHandler.handle(ctx.player(), payload.data())));

        ServerPlayNetworking.registerGlobalReceiver(PlacementRotationPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> payload.data().apply(ctx.player())));
    }

    public static void sendToServer(StripControlData payload) {
        ClientPlayNetworking.send(new StripControlPayload(payload));
    }

    public static void sendToServer(BeaconControlData payload) {
        ClientPlayNetworking.send(new BeaconControlPayload(payload));
    }

    public static void sendToServer(PlacementRotationData payload) {
        ClientPlayNetworking.send(new PlacementRotationPayload(payload));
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

    public static SoundEvent registerSound(String path, SoundEvent sound) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, path), sound);
    }

    public static Block registerBlock(String path, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, path), block);
    }

    public static Item registerItem(String path, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, path), item);
    }

    public static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String path, BlockEntityType<T> type) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, path), type);
    }

    public static void registerCreativeTab(String path, Supplier<ItemStack> icon, Consumer<Consumer<ItemLike>> items) {
        CreativeModeTab tab = FabricCreativeModeTab.builder()
                .title(Component.translatable("item_group.techlights." + path))
                .icon(icon)
                .displayItems((params, output) -> items.accept(output::accept))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, path), tab);
    }

    public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BiFunction<BlockPos, BlockState, T> factory,
            Block... blocks) {
        return FabricBlockEntityTypeBuilder.create(factory::apply, blocks).build();
    }
}
