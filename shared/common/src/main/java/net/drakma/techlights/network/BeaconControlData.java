package net.drakma.techlights.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Version-independent payload data sent by the Beacon Settings GUI.
 */
public record BeaconControlData(
        BlockPos targetPos,
        int beamCount,
        int speed
) {
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(targetPos);
        buf.writeVarInt(beamCount);
        buf.writeVarInt(speed);
    }

    public static BeaconControlData read(FriendlyByteBuf buf) {
        return new BeaconControlData(
                buf.readBlockPos(),
                buf.readVarInt(),
                buf.readVarInt()
        );
    }
}
