package net.drakma.techlights.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TechLightsCoreTest {

    @Test
    void allThirteenColorsHaveUniqueIdsAndValidRgb() {
        TechLightColor[] colors = TechLightColor.values();
        assertEquals(13, colors.length);

        Set<String> blockIds = new HashSet<>();
        Set<String> itemIds = new HashSet<>();
        for (TechLightColor color : colors) {
            assertTrue(blockIds.add(color.blockId()), "Duplicate blockId: " + color.blockId());
            assertTrue(itemIds.add(color.itemId()), "Duplicate itemId: " + color.itemId());
            assertTrue(color.r() >= 0 && color.r() <= 255);
            assertTrue(color.g() >= 0 && color.g() <= 255);
            assertTrue(color.b() >= 0 && color.b() <= 255);
        }
    }

    @Test
    void configClampsAndPersists(@TempDir Path tempDir) {
        assertEquals(TechLightsConfig.DEFAULT_SWITCH_RADIUS, TechLightsConfig.clampRadius(Double.NaN));
        assertEquals(TechLightsConfig.MIN_SWITCH_RADIUS, TechLightsConfig.clampRadius(-5.0));
        assertEquals(TechLightsConfig.MAX_SWITCH_RADIUS, TechLightsConfig.clampRadius(999.0));

        assertEquals(TechLightsConfig.MIN_FALLBACK_RADIUS, TechLightsConfig.clampFallbackRadius(1));
        assertEquals(TechLightsConfig.MAX_FALLBACK_RADIUS, TechLightsConfig.clampFallbackRadius(100));
        assertEquals(TechLightsConfig.DEFAULT_FALLBACK_INTENSITY, TechLightsConfig.clampFallbackIntensity(Float.NaN));
        assertEquals(TechLightsConfig.MIN_FALLBACK_INTENSITY, TechLightsConfig.clampFallbackIntensity(0f));
        assertEquals(TechLightsConfig.MAX_FALLBACK_INTENSITY, TechLightsConfig.clampFallbackIntensity(5f));

        TechLightsConfig.get().setSwitchRadius(48.0);
        TechLightsConfig.get().setFallbackColoredLighting(false);
        TechLightsConfig.get().setFallbackLightRadius(24);
        TechLightsConfig.get().setFallbackLightIntensity(0.75f);
        TechLightsConfig.get().setFallbackLightFalloff(0.8f);
        TechLightsConfig.get().setFallbackFacingBoost(0.4f);
        TechLightsConfig.save(tempDir);
        assertTrue(Files.exists(tempDir.resolve("techlights.json")));

        TechLightsConfig.get().setSwitchRadius(10.0);
        TechLightsConfig.get().setFallbackColoredLighting(true);
        TechLightsConfig.load(tempDir);
        assertEquals(48.0, TechLightsConfig.get().getSwitchRadius());
        assertFalse(TechLightsConfig.get().isFallbackColoredLighting());
        assertEquals(24, TechLightsConfig.get().getFallbackLightRadius());
        assertEquals(0.75f, TechLightsConfig.get().getFallbackLightIntensity(), 0.0001f);
        assertEquals(0.8f, TechLightsConfig.get().getFallbackLightFalloff(), 0.0001f);
        assertEquals(0.4f, TechLightsConfig.get().getFallbackFacingBoost(), 0.0001f);
    }
}
