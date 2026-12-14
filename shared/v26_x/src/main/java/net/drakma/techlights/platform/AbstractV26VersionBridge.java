package net.drakma.techlights.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;

/**
 * Shared VersionBridge base for Minecraft 26.1.2 - 26.4.
 */
public abstract class AbstractV26VersionBridge implements VersionBridge {

    @Override
    public BlockBehaviour.Properties withNoCollision(BlockBehaviour.Properties properties) {
        return properties.noCollision();
    }

    @Override
    public BlockBehaviour.Properties createBlockProperties() {
        return BlockBehaviour.Properties.of();
    }

    @Override
    public BlockBehaviour.Properties withBlockId(BlockBehaviour.Properties properties, String path) {
        return properties.setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, path)));
    }

    @Override
    public Item.Properties withItemId(Item.Properties properties, String path) {
        return properties.setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, path)));
    }

    @Override
    public SoundEvent createVariableSoundEvent(String namespace, String path) {
        return SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(namespace, path));
    }

    @Override
    public TagKey<Block> createBlockTag(String namespace, String path) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, path));
    }

    @Override
    public String getCustomString(ItemStack stack, String key) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(key, "");
    }

    @Override
    public void setCustomString(ItemStack stack, String key, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(key, value));
    }

    @Override
    public boolean isClientControlDown() {
        return Minecraft.getInstance().hasControlDown();
    }

    @Override
    public boolean isClientKeyDown(int key) {
        return ClientKeyState.isDown(key);
    }

    @Override
    public boolean isClientShiftDown() {
        return Minecraft.getInstance().hasShiftDown();
    }

    @Override
    public void playSound(Level level, BlockPos pos, SoundEvent sound) {
        if (!level.isClientSide()) {
            level.playSound(null, pos, sound, SoundSource.NEUTRAL, 1.0f, 1.0f);
        }
    }

    @Override
    public Level getPlayerLevel(ServerPlayer player) {
        return player.level();
    }
}
