package net.drakma.techlights.block.entity;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.core.TechLightColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * MC 26.x TechLightBlockEntity base.
 */
public abstract class AbstractV26TechLightBlockEntity extends AbstractTechLightBlockEntity {

    protected AbstractV26TechLightBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        setSwitchId(input.getStringOr(TAG_SWITCH_ID, ""));
        setWasPowered(input.getBooleanOr(TAG_WAS_POWERED, false));
        setAlarmColor2Ordinal(input.getIntOr(TAG_ALARM_COLOR_2, TechLightColor.ORANGE.ordinal()));
        setReverseDir(input.getBooleanOr(TAG_REVERSE_DIR, false));
        setBeamCount(input.getIntOr(TAG_BEAM_COUNT, 2));
        setBeaconSpeed(input.getIntOr(TAG_BEACON_SPEED, 4));
        setEffect(input.getStringOr(TAG_EFFECT, ""));
        if (level != null && level.isClientSide()) {
            BlockState bs = getBlockState();
            ClientLightRegistry.update(level, worldPosition, bs, TechLightColor.values()[getAlarmColor2Ordinal()], isReverseDir(), getBeamCount(), getBeaconSpeed(), getEffect());
            level.sendBlockUpdated(worldPosition, bs, bs, 3);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString(TAG_SWITCH_ID, getSwitchId());
        output.putBoolean(TAG_WAS_POWERED, isWasPowered());
        output.putInt(TAG_ALARM_COLOR_2, getAlarmColor2Ordinal());
        output.putBoolean(TAG_REVERSE_DIR, isReverseDir());
        output.putInt(TAG_BEAM_COUNT, getBeamCount());
        output.putInt(TAG_BEACON_SPEED, getBeaconSpeed());
        if (getBlockState().getBlock() instanceof AbstractTechBarBlock) {
            output.putString(TAG_EFFECT, getEffect().getSerializedName());
        }
    }
}
