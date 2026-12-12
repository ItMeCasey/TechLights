package net.drakma.techlights.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/**
 * MC 1.21.1 SwitchBlockEntity.
 */
public class SwitchBlockEntity extends AbstractSwitchBlockEntity {

    public SwitchBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        setSwitchId(tag.getString(TAG_SWITCH_ID));
        setLinkedLightsFromString(tag.getString(TAG_LINKED_LIGHTS));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        tag.putString(TAG_LINKED_LIGHTS, getLinkedLightsAsString());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookupProvider) {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        return tag;
    }
}
