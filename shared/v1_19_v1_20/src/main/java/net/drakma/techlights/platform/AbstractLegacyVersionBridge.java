package net.drakma.techlights.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Shared VersionBridge base for Minecraft 1.19.2 - 1.20.1.
 */
public abstract class AbstractLegacyVersionBridge implements VersionBridge {

    @Override
    public BlockBehaviour.Properties withBlockId(BlockBehaviour.Properties properties, String path) {
        return properties;
    }

    @Override
    public BlockBehaviour.Properties withNoCollision(BlockBehaviour.Properties properties) {
        return properties.noCollission();
    }

    @Override
    public FluidState getWaterSourceState() {
        return Fluids.WATER.getSource(false);
    }

    @Override
    public Item.Properties withItemId(Item.Properties properties, String path) {
        return properties;
    }

    @Override
    public String getCustomString(ItemStack stack, String key) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getString(key) : "";
    }

    @Override
    public void setCustomString(ItemStack stack, String key, String value) {
        stack.getOrCreateTag().putString(key, value == null ? "" : value);
    }

    @Override
    public boolean isClientControlDown() {
        return net.drakma.techlights.client.ClientGuiHelper.isControlDown();
    }

    @Override
    public boolean isClientKeyDown(int key) {
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(net.minecraft.client.Minecraft.getInstance().getWindow().getWindow(), key);
    }

    @Override
    public boolean isClientShiftDown() {
        return net.minecraft.client.gui.screens.Screen.hasShiftDown();
    }

    @Override
    public void playSound(Level level, BlockPos pos, SoundEvent sound) {
        if (!level.isClientSide()) {
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        } else {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, SoundSource.BLOCKS, 1.0f, 1.0f, false);
        }
    }

    protected static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.tryBuild(namespace, path);
    }
}
