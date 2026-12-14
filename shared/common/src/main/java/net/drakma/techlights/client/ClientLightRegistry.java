package net.drakma.techlights.client;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.LightOrientation;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.TechLightDirection;
import net.drakma.techlights.core.LedStripEffect;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side cache of active (on=true) Tech Lights for the built-in fallback colored lighting pass.
 * Contains no Minecraft client rendering imports so it is safe to reference from BlockEntity lifecycle hooks.
 */
public final class ClientLightRegistry {
    public record ActiveLight(
            BlockPos pos,
            TechLightColor color,
            int maxLum,
            TechLightDirection direction,
            int roll,
            LedStripEffect effect,
            boolean isBeacon,
            TechLightColor alarmColor2,
            boolean reverseDir,
            int beamCount,
            int beaconSpeed
    ) {
    }

    private static final Map<BlockPos, ActiveLight> ACTIVE = new ConcurrentHashMap<>();

    private ClientLightRegistry() {
    }

    public static void update(BlockPos pos, BlockState state) {
        ActiveLight prev = ACTIVE.get(pos);
        TechLightColor alarm2 = prev != null ? prev.alarmColor2() : TechLightColor.ORANGE;
        boolean reverse = prev != null && prev.reverseDir();
        int beams = prev != null ? prev.beamCount() : 2;
        int speed = prev != null ? prev.beaconSpeed() : 4;
        update(pos, state, alarm2, reverse, beams, speed);
    }

    public static void update(BlockPos pos, BlockState state, TechLightColor alarmColor2, boolean reverseDir, int beamCount, int beaconSpeed) {
        if (!(state.getBlock() instanceof AbstractTechLightBlock lightBlock)) {
            ACTIVE.remove(pos);
            return;
        }
        if (!state.hasProperty(AbstractTechLightBlock.ON) || !state.getValue(AbstractTechLightBlock.ON)) {
            ACTIVE.remove(pos);
            return;
        }
        int lum = state.hasProperty(AbstractTechLightBlock.MAX_LUM) ? state.getValue(AbstractTechLightBlock.MAX_LUM) : 15;
        if (lum <= 0) {
            ACTIVE.remove(pos);
            return;
        }
        TechLightDirection dir = state.hasProperty(AbstractTechLightBlock.DIRECTION)
                ? state.getValue(AbstractTechLightBlock.DIRECTION)
                : TechLightDirection.UP;
        LedStripEffect effect = state.hasProperty(AbstractTechBarBlock.EFFECT)
                ? state.getValue(AbstractTechBarBlock.EFFECT).toCore()
                : LedStripEffect.SOLID;
        TechLightColor color = state.hasProperty(AbstractTechBarBlock.COLOR)
                ? state.getValue(AbstractTechBarBlock.COLOR).toCore()
                : lightBlock.getColor();
        boolean isBeacon = lightBlock.getStyle() == TechLightStyle.BEACON;
        boolean effectiveReverse = state.hasProperty(AbstractTechBarBlock.REVERSE)
                ? state.getValue(AbstractTechBarBlock.REVERSE)
                : reverseDir;
        BlockPos key = pos.immutable();
        TechLightColor c2 = alarmColor2 != null ? alarmColor2 : TechLightColor.ORANGE;
        int beams = Math.max(1, Math.min(4, beamCount));
        int speed = Math.max(1, Math.min(10, beaconSpeed));
        ACTIVE.put(key, new ActiveLight(key, color, lum, dir, LightOrientation.roll(state), effect, isBeacon, c2, effectiveReverse, beams, speed));
        SurfaceLightCache.invalidate(key);
    }

    public static void remove(BlockPos pos) {
        ACTIVE.remove(pos);
        SurfaceLightCache.invalidate(pos);
    }

    public static void clear() {
        ACTIVE.clear();
        SurfaceLightCache.clear();
    }

    public static Collection<ActiveLight> getActiveLights() {
        return ACTIVE.values();
    }
}
