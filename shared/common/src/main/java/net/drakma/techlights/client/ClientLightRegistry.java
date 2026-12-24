package net.drakma.techlights.client;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.LedEffectProperty;
import net.drakma.techlights.block.LightOrientation;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.TechLightDirection;
import net.drakma.techlights.core.LedStripEffect;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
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

    /** Per level, so lights never show up in another dimension and go away with the level they belong to. */
    private static final Map<Level, Map<BlockPos, ActiveLight>> LEVELS = Collections.synchronizedMap(new WeakHashMap<>());

    private static Map<BlockPos, ActiveLight> of(Level level) {
        return LEVELS.computeIfAbsent(level, ignored -> new ConcurrentHashMap<>());
    }

    private ClientLightRegistry() {
    }

    public static void update(Level level, BlockPos pos, BlockState state, TechLightColor alarmColor2, boolean reverseDir, int beamCount, int beaconSpeed, LedEffectProperty blockEntityEffect) {
        if (!(state.getBlock() instanceof AbstractTechLightBlock lightBlock)) {
            of(level).remove(pos);
            return;
        }
        if (!state.hasProperty(AbstractTechLightBlock.ON) || !state.getValue(AbstractTechLightBlock.ON)) {
            of(level).remove(pos);
            return;
        }
        int lum = state.hasProperty(AbstractTechLightBlock.MAX_LUM) ? state.getValue(AbstractTechLightBlock.MAX_LUM) : 15;
        if (lum <= 0) {
            of(level).remove(pos);
            return;
        }
        TechLightDirection dir = state.hasProperty(AbstractTechLightBlock.DIRECTION)
                ? state.getValue(AbstractTechLightBlock.DIRECTION)
                : TechLightDirection.UP;
        LedStripEffect effect = (state.hasProperty(AbstractTechBarBlock.EFFECT)
                ? state.getValue(AbstractTechBarBlock.EFFECT) : blockEntityEffect).toCore();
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
        of(level).put(key, new ActiveLight(key, color, lum, dir, LightOrientation.roll(state), effect, isBeacon, c2, effectiveReverse, beams, speed));
        SurfaceLightCache.invalidate(key);
    }

    public static void remove(Level level, BlockPos pos) {
        of(level).remove(pos);
        SurfaceLightCache.invalidate(pos);
    }

    public static void clear() {
        LEVELS.clear();
        SurfaceLightCache.clear();
    }

    public static Collection<ActiveLight> getActiveLights(Level level) {
        Map<BlockPos, ActiveLight> lights = LEVELS.get(level);
        return lights == null ? Collections.emptyList() : lights.values();
    }
}
