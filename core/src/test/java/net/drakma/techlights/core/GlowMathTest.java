package net.drakma.techlights.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlowMathTest {
    private static int steps(GlowMath.Solid solid, int x, int y, int z) {
        int reach = GlowMath.MAX_REACH, side = reach * 2 + 1;
        return GlowMath.flood(solid, reach)[((x + reach) * side + y + reach) * side + z + reach];
    }

    @Test
    void openAirSpreadsLikeBlockLight() {
        assertEquals(0, steps((x, y, z) -> false, 0, 0, 0));
        assertEquals(6, steps((x, y, z) -> false, 3, -1, 2));
        assertEquals(-1, steps((x, y, z) -> false, 10, 5, 1));
    }

    @Test
    void wallStopsLight() {
        assertEquals(-1, steps((x, y, z) -> z == 2, 0, 0, 3));
        assertEquals(1, steps((x, y, z) -> z == 2, 0, 0, 1));
    }

    @Test
    void lightGoesAroundAWall() {
        GlowMath.Solid wall = (x, y, z) -> z == 2 && Math.abs(x) <= 1 && Math.abs(y) <= 1;
        assertEquals(8, steps(wall, 0, 0, 4));
    }

    @Test
    void wallCastsAShadow() {
        GlowMath.Solid wall = (x, y, z) -> z == 9 && y < 6;
        assertFalse(GlowMath.clearPath(wall, 0.5, 0.02, 10.5, 0.5, 0.2, 8.5));
        assertFalse(GlowMath.clearPath(wall, 0.5, 4.5, 10.02, 0.5, 0.2, 8.5));
        assertTrue(GlowMath.clearPath(wall, 0.5, 0.02, 6.5, 0.5, 0.2, 8.5));
    }

    @Test
    void radiusSettingShortensReach() {
        assertEquals(10f, GlowMath.levelAt(15, 5, 16));
        assertEquals(0f, GlowMath.levelAt(15, 5, 4));
    }

    @Test
    void falloffIsRound() {
        assertEquals(GlowMath.roundLevel(15, 5, 16), GlowMath.roundLevel(15, Math.hypot(3, 4), 16), 1e-5f);
        assertEquals(0f, GlowMath.roundLevel(15, 20, 16));
        assertEquals(0f, GlowMath.ease(0f, 0f, 8f));
        assertEquals(1f, GlowMath.ease(9f, 0f, 8f));
    }

    @Test
    void colorStrengthIsClamped() {
        TechLightsConfig cfg = new TechLightsConfig();
        assertEquals(TechLightsConfig.DEFAULT_FALLBACK_COLOR_STRENGTH, cfg.getFallbackColorStrength());
        cfg.setFallbackColorStrength(-1f);
        assertEquals(0f, cfg.getFallbackColorStrength());
        cfg.setFallbackColorStrength(99f);
        assertEquals(TechLightsConfig.MAX_FALLBACK_COLOR_STRENGTH, cfg.getFallbackColorStrength());
    }

    @Test
    void daylightDimsOnlyUnderOpenSkyByDay() {
        assertEquals(1f, GlowMath.daylightFactor(0, 0));
        assertEquals(1f, GlowMath.daylightFactor(15, 11));
        assertEquals(1f - GlowMath.DAYLIGHT_DIM, GlowMath.daylightFactor(15, 0), 1e-6f);
    }
}
