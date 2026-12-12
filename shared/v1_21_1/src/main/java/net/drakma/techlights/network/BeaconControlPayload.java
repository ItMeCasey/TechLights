package net.drakma.techlights.network;

import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * MC 1.21.1 CustomPacketPayload wrapper for BeaconControlData.
 */
public record BeaconControlPayload(BeaconControlData data) implements CustomPacketPayload {
    public static final Type<BeaconControlPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, "beacon_control"));

    public static final StreamCodec<FriendlyByteBuf, BeaconControlPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> payload.data().write(buf),
            buf -> new BeaconControlPayload(BeaconControlData.read(buf))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
