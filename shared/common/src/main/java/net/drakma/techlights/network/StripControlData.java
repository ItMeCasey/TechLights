package net.drakma.techlights.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Version-independent payload data sent by the LED Strip Remote GUI.
 */
public record StripControlData(
        BlockPos targetPos,
        boolean powerOn,
        int colorOrdinal,
        int alarmColor2Ordinal,
        int effectOrdinal,
        int brightness,
        boolean reverseDir,
        boolean applyToConnected
) {
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(targetPos);
        buf.writeBoolean(powerOn);
        buf.writeVarInt(colorOrdinal);
        buf.writeVarInt(alarmColor2Ordinal);
        buf.writeVarInt(effectOrdinal);
        buf.writeVarInt(brightness);
        buf.writeBoolean(reverseDir);
        buf.writeBoolean(applyToConnected);
    }

    public static StripControlData read(FriendlyByteBuf buf) {
        return new StripControlData(
                buf.readBlockPos(),
                buf.readBoolean(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }
}
