package net.drakma.techlights.block.entity;

import net.drakma.techlights.block.LedEffectProperty;
import net.drakma.techlights.client.ClientLightRegistry;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base BlockEntity for all 13 colored Tech Light blocks. Stores the linked switch UUID and strip options.
 */
public abstract class AbstractTechLightBlockEntity extends BlockEntity {
    public static final String TAG_SWITCH_ID = "switch_id";
    public static final String TAG_WAS_POWERED = "was_powered";
    public static final String TAG_ALARM_COLOR_2 = "alarm_color_2";
    public static final String TAG_REVERSE_DIR = "reverse_dir";
    public static final String TAG_BEAM_COUNT = "beam_count";
    public static final String TAG_BEACON_SPEED = "beacon_speed";
    public static final String TAG_EFFECT = "effect";
    private String switchId = "";
    private boolean wasPowered = false;
    private int alarmColor2Ordinal = TechLightColor.ORANGE.ordinal();
    private boolean reverseDir = false;
    private int beamCount = 2;
    private int beaconSpeed = 4;
    /** Used on 26.x only; older versions have it in the block state. */
    private LedEffectProperty effect = LedEffectProperty.SOLID;

    protected AbstractTechLightBlockEntity(BlockPos pos, BlockState state) {
        super(TechLightsRegistries.TECH_LIGHT_BLOCK_ENTITY.get(), pos, state);
    }

    public String getSwitchId() {
        return switchId == null ? "" : switchId;
    }

    public void setSwitchId(String switchId) {
        this.switchId = switchId == null ? "" : switchId;
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    public boolean isWasPowered() {
        return wasPowered;
    }

    public void setWasPowered(boolean wasPowered) {
        if (this.wasPowered != wasPowered) {
            this.wasPowered = wasPowered;
            setChanged();
        }
    }

    public int getAlarmColor2Ordinal() {
        return alarmColor2Ordinal;
    }

    public void setAlarmColor2Ordinal(int ordinal) {
        TechLightColor[] values = TechLightColor.values();
        this.alarmColor2Ordinal = Math.max(0, Math.min(values.length - 1, ordinal));
    }

    public boolean isReverseDir() {
        return reverseDir;
    }

    public void setReverseDir(boolean reverseDir) {
        this.reverseDir = reverseDir;
    }

    public LedEffectProperty getEffect() {
        return effect;
    }

    public void setEffect(LedEffectProperty effect) {
        this.effect = effect;
    }

    public void setEffect(String name) {
        this.effect = LedEffectProperty.SOLID;
        for (LedEffectProperty value : LedEffectProperty.values()) {
            if (value.getSerializedName().equals(name)) {
                this.effect = value;
            }
        }
    }

    public void applyEffect(LedEffectProperty effect) {
        setEffect(effect);
        applyStripOptions(alarmColor2Ordinal, reverseDir);
    }

    public int getBeamCount() {
        return beamCount;
    }

    public void setBeamCount(int beamCount) {
        this.beamCount = Math.max(1, Math.min(4, beamCount));
    }

    public int getBeaconSpeed() {
        return beaconSpeed;
    }

    public void setBeaconSpeed(int beaconSpeed) {
        this.beaconSpeed = Math.max(1, Math.min(10, beaconSpeed));
    }

    public void applyBeaconOptions(int beamCount, int beaconSpeed) {
        setBeamCount(beamCount);
        setBeaconSpeed(beaconSpeed);
        setChanged();
        if (level != null) {
            BlockState state = getBlockState();
            if (!level.isClientSide()) {
                level.sendBlockUpdated(worldPosition, state, state, 3);
            } else {
                ClientLightRegistry.update(level, worldPosition, state, TechLightColor.values()[this.alarmColor2Ordinal], this.reverseDir, this.beamCount, this.beaconSpeed, this.effect);
            }
        }
    }

    public void applyStripOptions(int alarmColor2Ordinal, boolean reverseDir) {
        setAlarmColor2Ordinal(alarmColor2Ordinal);
        setReverseDir(reverseDir);
        setChanged();
        if (level != null) {
            BlockState state = getBlockState();
            if (!level.isClientSide()) {
                level.sendBlockUpdated(worldPosition, state, state, 3);
            } else {
                ClientLightRegistry.update(level, worldPosition, state, TechLightColor.values()[this.alarmColor2Ordinal], this.reverseDir, this.beamCount, this.beaconSpeed, this.effect);
            }
        }
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level != null && level.isClientSide()) {
            ClientLightRegistry.update(level, worldPosition, getBlockState(), TechLightColor.values()[alarmColor2Ordinal], reverseDir, beamCount, beaconSpeed, effect);
        }
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        if (level != null && level.isClientSide()) {
            ClientLightRegistry.update(level, worldPosition, state, TechLightColor.values()[alarmColor2Ordinal], reverseDir, beamCount, beaconSpeed, effect);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && level.isClientSide()) {
            ClientLightRegistry.remove(level, worldPosition);
        }
        super.setRemoved();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
