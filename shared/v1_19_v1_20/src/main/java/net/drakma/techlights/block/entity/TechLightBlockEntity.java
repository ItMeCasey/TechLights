package net.drakma.techlights.block.entity;

import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.core.TechLightColor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/**
 * MC 1.19.2 - 1.20.1 TechLightBlockEntity.
 */
public class TechLightBlockEntity extends AbstractTechLightBlockEntity {

    public TechLightBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        setSwitchId(tag.getString(TAG_SWITCH_ID));
        setWasPowered(tag.getBoolean(TAG_WAS_POWERED));
        if (tag.contains(TAG_ALARM_COLOR_2)) {
            setAlarmColor2Ordinal(tag.getInt(TAG_ALARM_COLOR_2));
        }
        setReverseDir(tag.getBoolean(TAG_REVERSE_DIR));
        if (tag.contains(TAG_BEAM_COUNT)) {
            setBeamCount(tag.getInt(TAG_BEAM_COUNT));
        }
        if (tag.contains(TAG_BEACON_SPEED)) {
            setBeaconSpeed(tag.getInt(TAG_BEACON_SPEED));
        }
        if (level != null && level.isClientSide()) {
            BlockState bs = getBlockState();
            ClientLightRegistry.update(level, worldPosition, bs, TechLightColor.values()[getAlarmColor2Ordinal()], isReverseDir(), getBeamCount(), getBeaconSpeed(), getEffect());
            level.sendBlockUpdated(worldPosition, bs, bs, 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        tag.putBoolean(TAG_WAS_POWERED, isWasPowered());
        tag.putInt(TAG_ALARM_COLOR_2, getAlarmColor2Ordinal());
        tag.putBoolean(TAG_REVERSE_DIR, isReverseDir());
        tag.putInt(TAG_BEAM_COUNT, getBeamCount());
        tag.putInt(TAG_BEACON_SPEED, getBeaconSpeed());
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_SWITCH_ID, getSwitchId());
        tag.putInt(TAG_ALARM_COLOR_2, getAlarmColor2Ordinal());
        tag.putBoolean(TAG_REVERSE_DIR, isReverseDir());
        tag.putInt(TAG_BEAM_COUNT, getBeamCount());
        tag.putInt(TAG_BEACON_SPEED, getBeaconSpeed());
        return tag;
    }
}
