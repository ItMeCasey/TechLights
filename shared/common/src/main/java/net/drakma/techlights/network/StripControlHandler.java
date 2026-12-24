package net.drakma.techlights.network;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.TechLightHelper;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.LedEffectProperty;
import net.drakma.techlights.block.TechLightColorProperty;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Applies LED Strip Remote changes on the server (single strip or full connected run).
 */
public final class StripControlHandler {

    private StripControlHandler() {
    }

    public static void handle(ServerPlayer player, StripControlData payload) {
        if (player == null) {
            return;
        }
        BlockPos origin = payload.targetPos();
        if (player.distanceToSqr(origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5) > 64.0 * 64.0) {
            return;
        }
        Level level = VersionBridge.get().getPlayerLevel(player);
        if (!level.isLoaded(origin)) {
            return;
        }
        BlockState originState = level.getBlockState(origin);
        if (!(originState.getBlock() instanceof AbstractTechBarBlock)) {
            return;
        }

        TechLightColorProperty[] colors = TechLightColorProperty.values();
        TechLightColorProperty targetColor = colors[Math.max(0, Math.min(colors.length - 1, payload.colorOrdinal()))];
        LedEffectProperty[] effects = LedEffectProperty.values();
        LedEffectProperty targetEffect = effects[Math.max(0, Math.min(effects.length - 1, payload.effectOrdinal()))];
        int targetLum = Math.max(1, Math.min(15, payload.brightness()));

        List<BlockPos> targets = payload.applyToConnected()
                ? TechLightHelper.collectConnectedBars(level, origin, originState)
                : List.of(origin);

        for (BlockPos pos : targets) {
            BlockState oldState = level.getBlockState(pos);
            if (!(oldState.getBlock() instanceof AbstractTechBarBlock)) {
                continue;
            }
            BlockState nextState = oldState
                    .setValue(AbstractTechLightBlock.ON, payload.powerOn())
                    .setValue(AbstractTechBarBlock.COLOR, targetColor)
                    .setValue(AbstractTechLightBlock.MAX_LUM, targetLum)
                    .setValue(AbstractTechBarBlock.REVERSE, payload.reverseDir());
            level.setBlock(pos, AbstractTechBarBlock.withEffect(nextState, targetEffect), 3);
            if (level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity lightBe) {
                lightBe.setEffect(targetEffect);
                lightBe.applyStripOptions(payload.alarmColor2Ordinal(), payload.reverseDir());
            }
        }
    }
}
