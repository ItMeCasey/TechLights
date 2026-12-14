package net.drakma.techlights.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/** Current placement rotation, scoped to a player and cleared with their session. */
public record PlacementRotationData(int turns) {
    private static final Map<Player, Integer> ROTATIONS = new WeakHashMap<>();

    public static synchronized int get(Player player) {
        return ROTATIONS.getOrDefault(player, 0);
    }

    public void apply(Player player) {
        if (player != null && turns >= 0 && turns < 4) {
            synchronized (PlacementRotationData.class) {
                ROTATIONS.put(player, turns);
            }
        }
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(turns);
    }

    public static PlacementRotationData read(FriendlyByteBuf buf) {
        return new PlacementRotationData(buf.readUnsignedByte());
    }
}
