package net.drakma.techlights.network;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.LedEffectProperty;
import net.drakma.techlights.block.TechLightColorProperty;
import net.drakma.techlights.block.TechLightDirection;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Applies LED Strip Remote changes on the server (single strip or full connected run).
 */
public final class StripControlHandler {
    private static final int MAX_CONNECTED_STRIPS = 128;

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

        List<BlockPos> targets = new ArrayList<>();
        if (payload.applyToConnected()) {
            TechLightDirection dir = originState.getValue(AbstractTechLightBlock.DIRECTION);
            Set<BlockPos> visited = new HashSet<>();
            Queue<BlockPos> queue = new ArrayDeque<>();
            visited.add(origin);
            queue.add(origin);
            while (!queue.isEmpty() && targets.size() < MAX_CONNECTED_STRIPS) {
                BlockPos cur = queue.poll();
                targets.add(cur);
                BlockPos left = cur.relative(AbstractTechBarBlock.getLeftDirection(dir));
                BlockPos right = cur.relative(AbstractTechBarBlock.getRightDirection(dir));
                for (BlockPos next : new BlockPos[]{left, right}) {
                    if (!visited.contains(next) && level.isLoaded(next)) {
                        BlockState ns = level.getBlockState(next);
                        if (ns.getBlock() instanceof AbstractTechBarBlock && ns.getValue(AbstractTechLightBlock.DIRECTION) == dir) {
                            visited.add(next);
                            queue.add(next);
                        }
                    }
                }
            }
        } else {
            targets.add(origin);
        }

        for (BlockPos pos : targets) {
            BlockState oldState = level.getBlockState(pos);
            if (!(oldState.getBlock() instanceof AbstractTechBarBlock)) {
                continue;
            }
            BlockState nextState = oldState
                    .setValue(AbstractTechLightBlock.ON, payload.powerOn())
                    .setValue(AbstractTechBarBlock.COLOR, targetColor)
                    .setValue(AbstractTechBarBlock.EFFECT, targetEffect)
                    .setValue(AbstractTechLightBlock.MAX_LUM, targetLum)
                    .setValue(AbstractTechBarBlock.REVERSE, payload.reverseDir());
            level.setBlock(pos, nextState, 3);
            if (level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity lightBe) {
                lightBe.applyStripOptions(payload.alarmColor2Ordinal(), payload.reverseDir());
            }
        }
    }
}
