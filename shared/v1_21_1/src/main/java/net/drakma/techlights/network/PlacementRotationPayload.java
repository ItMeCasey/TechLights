package net.drakma.techlights.network;

import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PlacementRotationPayload(PlacementRotationData data) implements CustomPacketPayload {
    public static final Type<PlacementRotationPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, "placement_rotation"));

    public static final StreamCodec<FriendlyByteBuf, PlacementRotationPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> payload.data().write(buf),
            buf -> new PlacementRotationPayload(PlacementRotationData.read(buf))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
