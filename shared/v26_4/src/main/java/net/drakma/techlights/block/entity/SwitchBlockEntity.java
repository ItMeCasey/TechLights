package net.drakma.techlights.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public class SwitchBlockEntity extends AbstractV26SwitchBlockEntity {
    public SwitchBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider lookupProvider) {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        return tag;
    }
}
