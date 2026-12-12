package net.drakma.techlights.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/**
 * MC 1.19.2 - 1.20.1 SwitchBlockEntity.
 */
public class SwitchBlockEntity extends AbstractSwitchBlockEntity {

    public SwitchBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        setSwitchId(tag.getString(TAG_SWITCH_ID));
        setLinkedLightsFromString(tag.getString(TAG_LINKED_LIGHTS));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        tag.putString(TAG_LINKED_LIGHTS, getLinkedLightsAsString());
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        return tag;
    }
}
