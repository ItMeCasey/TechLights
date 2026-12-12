package net.drakma.techlights.network;

import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightStyle;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Applies Beacon beam count (1..4) and rotation speed (1..10) on the server.
 */
public final class BeaconControlHandler {
    private BeaconControlHandler() {
    }

    public static void handle(ServerPlayer player, BeaconControlData payload) {
        if (player == null) {
            return;
        }
        BlockPos pos = payload.targetPos();
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0 * 64.0) {
            return;
        }
        Level level = VersionBridge.get().getPlayerLevel(player);
        if (!level.isLoaded(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof AbstractTechLightBlock lightBlock) || lightBlock.getStyle() != TechLightStyle.BEACON) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity lightBe) {
            lightBe.applyBeaconOptions(payload.beamCount(), payload.speed());
        }
    }
}
