package net.drakma.techlights.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;

/**
 * Abstraction over Minecraft version differences (1.21.1 vs 26.1.2-26.3 vs 26.4).
 */
public interface VersionBridge {

    BlockBehaviour.Properties createBlockProperties();

    BlockBehaviour.Properties withBlockId(BlockBehaviour.Properties properties, String path);

    BlockBehaviour.Properties withNoCollision(BlockBehaviour.Properties properties);

    FluidState getWaterSourceState();

    Item.Properties withItemId(Item.Properties properties, String path);

    SoundEvent createVariableSoundEvent(String namespace, String path);

    TagKey<Block> createBlockTag(String namespace, String path);

    String getCustomString(ItemStack stack, String key);

    void setCustomString(ItemStack stack, String key, String value);

    boolean isClientControlDown();

    boolean isClientShiftDown();

    boolean isClientKeyDown(int key);

    void playSound(Level level, BlockPos pos, SoundEvent sound);

    Level getPlayerLevel(ServerPlayer player);

    static VersionBridge get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static VersionBridge INSTANCE;

        public static void init(VersionBridge bridge) {
            INSTANCE = bridge;
        }
    }
}
