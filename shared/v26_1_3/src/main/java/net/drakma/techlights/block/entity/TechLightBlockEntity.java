package net.drakma.techlights.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public class TechLightBlockEntity extends AbstractV26TechLightBlockEntity {
    public TechLightBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookupProvider) {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        tag.putInt(TAG_ALARM_COLOR_2, getAlarmColor2Ordinal());
        tag.putBoolean(TAG_REVERSE_DIR, isReverseDir());
        tag.putInt(TAG_BEAM_COUNT, getBeamCount());
        tag.putInt(TAG_BEACON_SPEED, getBeaconSpeed());
        tag.putString(TAG_EFFECT, getEffect().getSerializedName());
        return tag;
    }
}
