package net.drakma.techlights.network;

import net.drakma.techlights.block.TechLightHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The rotate key. Without a target it sets the player's placement rotation, kept until their session ends. With a
 * target it turns that placed light by the given quarter turns.
 */
public record PlacementRotationData(int turns, BlockPos target) {
    private static final int HAS_TARGET = 4;
    private static final Map<Player, Integer> ROTATIONS = new WeakHashMap<>();

    public PlacementRotationData(int turns) {
        this(turns, null);
    }

    public static synchronized int get(Player player) {
        return ROTATIONS.getOrDefault(player, 0);
    }

    public void apply(Player player) {
        if (player == null || turns < 0 || turns >= 4) {
            return;
        }
        if (target != null) {
            if (player instanceof ServerPlayer serverPlayer) {
                TechLightHelper.turnPlaced(serverPlayer, target, turns);
            }
            return;
        }
        synchronized (PlacementRotationData.class) {
            ROTATIONS.put(player, turns);
        }
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(target == null ? turns : turns | HAS_TARGET);
        if (target != null) {
            buf.writeBlockPos(target);
        }
    }

    public static PlacementRotationData read(FriendlyByteBuf buf) {
        int value = buf.readUnsignedByte();
        return (value & HAS_TARGET) == 0
                ? new PlacementRotationData(value)
                : new PlacementRotationData(value & ~HAS_TARGET, buf.readBlockPos());
    }
}
