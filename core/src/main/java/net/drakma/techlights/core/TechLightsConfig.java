package net.drakma.techlights.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Cross-loader configuration for Tech Lights (stored in config/techlights.json).
 */
public final class TechLightsConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("techlights");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final double DEFAULT_SWITCH_RADIUS = 32.0;
    public static final double MIN_SWITCH_RADIUS = 1.0;
    public static final double MAX_SWITCH_RADIUS = 128.0;

    public static final int DEFAULT_FALLBACK_RADIUS = 16;
    public static final int MIN_FALLBACK_RADIUS = 4;
    public static final int MAX_FALLBACK_RADIUS = 32;

    public static final float DEFAULT_FALLBACK_INTENSITY = 0.60f;
    public static final float MIN_FALLBACK_INTENSITY = 0.05f;
    public static final float MAX_FALLBACK_INTENSITY = 1.50f;

    public static final float DEFAULT_FALLBACK_FALLOFF = 0.50f;
    public static final float DEFAULT_FALLBACK_FACING_BOOST = 0.50f;

    /** How strongly the glow tints surfaces with the light's color: 0 is a pale additive glow, higher is deeper color. */
    public static final float DEFAULT_FALLBACK_COLOR_STRENGTH = 1.8f;
    public static final float MAX_FALLBACK_COLOR_STRENGTH = 3.0f;

    /** How far from the camera, in blocks, lights are still colored. */
    public static final int DEFAULT_FALLBACK_COLOR_DISTANCE = 160;
    public static final int MIN_FALLBACK_COLOR_DISTANCE = 16;
    public static final int MAX_FALLBACK_COLOR_DISTANCE = 512;

    private int fallbackColorDistance = DEFAULT_FALLBACK_COLOR_DISTANCE;
    private float fallbackColorStrength = DEFAULT_FALLBACK_COLOR_STRENGTH;
    private double switchRadius = DEFAULT_SWITCH_RADIUS;
    private boolean fallbackColoredLighting = true;
    private int fallbackLightRadius = DEFAULT_FALLBACK_RADIUS;
    private float fallbackLightIntensity = DEFAULT_FALLBACK_INTENSITY;
    private float fallbackLightFalloff = DEFAULT_FALLBACK_FALLOFF;
    private float fallbackFacingBoost = DEFAULT_FALLBACK_FACING_BOOST;

    private static volatile TechLightsConfig instance = new TechLightsConfig();

    public static TechLightsConfig get() {
        return instance;
    }

    public double getSwitchRadius() {
        return switchRadius;
    }

    public void setSwitchRadius(double switchRadius) {
        this.switchRadius = clampRadius(switchRadius);
    }

    public boolean isFallbackColoredLighting() {
        return fallbackColoredLighting;
    }

    public void setFallbackColoredLighting(boolean fallbackColoredLighting) {
        this.fallbackColoredLighting = fallbackColoredLighting;
    }

    public int getFallbackLightRadius() {
        return fallbackLightRadius;
    }

    public void setFallbackLightRadius(int fallbackLightRadius) {
        this.fallbackLightRadius = clampFallbackRadius(fallbackLightRadius);
    }

    public float getFallbackLightIntensity() {
        return fallbackLightIntensity;
    }

    public void setFallbackLightIntensity(float fallbackLightIntensity) {
        this.fallbackLightIntensity = clampFallbackIntensity(fallbackLightIntensity);
    }

    public float getFallbackLightFalloff() {
        return fallbackLightFalloff;
    }

    public void setFallbackLightFalloff(float fallbackLightFalloff) {
        this.fallbackLightFalloff = clampUnit(fallbackLightFalloff, DEFAULT_FALLBACK_FALLOFF);
    }

    public float getFallbackFacingBoost() {
        return fallbackFacingBoost;
    }

    public void setFallbackFacingBoost(float fallbackFacingBoost) {
        this.fallbackFacingBoost = clampUnit(fallbackFacingBoost, DEFAULT_FALLBACK_FACING_BOOST);
    }

    public float getFallbackColorStrength() {
        return fallbackColorStrength;
    }

    public void setFallbackColorStrength(float strength) {
        this.fallbackColorStrength = Float.isFinite(strength)
                ? Math.max(0.0f, Math.min(MAX_FALLBACK_COLOR_STRENGTH, strength))
                : DEFAULT_FALLBACK_COLOR_STRENGTH;
    }

    public int getFallbackColorDistance() {
        return fallbackColorDistance;
    }

    public void setFallbackColorDistance(int blocks) {
        this.fallbackColorDistance = Math.max(MIN_FALLBACK_COLOR_DISTANCE, Math.min(MAX_FALLBACK_COLOR_DISTANCE, blocks));
    }

    public static double clampRadius(double radius) {
        if (Double.isNaN(radius) || Double.isInfinite(radius)) {
            return DEFAULT_SWITCH_RADIUS;
        }
        return Math.max(MIN_SWITCH_RADIUS, Math.min(MAX_SWITCH_RADIUS, radius));
    }

    public static int clampFallbackRadius(int radius) {
        return Math.max(MIN_FALLBACK_RADIUS, Math.min(MAX_FALLBACK_RADIUS, radius));
    }

    public static float clampFallbackIntensity(float intensity) {
        if (Float.isNaN(intensity) || Float.isInfinite(intensity)) {
            return DEFAULT_FALLBACK_INTENSITY;
        }
        return Math.max(MIN_FALLBACK_INTENSITY, Math.min(MAX_FALLBACK_INTENSITY, intensity));
    }

    public static float clampUnit(float value, float fallback) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return fallback;
        }
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    public static void load(Path configDir) {
        Path configFile = configDir.resolve("techlights.json");
        TechLightsConfig loaded = new TechLightsConfig();
        if (Files.exists(configFile)) {
            try (Reader reader = Files.newBufferedReader(configFile)) {
                TechLightsConfig parsed = GSON.fromJson(reader, TechLightsConfig.class);
                if (parsed != null) {
                    loaded.setSwitchRadius(parsed.switchRadius);
                    loaded.setFallbackColoredLighting(parsed.fallbackColoredLighting);
                    loaded.setFallbackLightRadius(parsed.fallbackLightRadius);
                    loaded.setFallbackLightIntensity(parsed.fallbackLightIntensity);
                    loaded.setFallbackLightFalloff(parsed.fallbackLightFalloff);
                    loaded.setFallbackFacingBoost(parsed.fallbackFacingBoost);
                    loaded.setFallbackColorStrength(parsed.fallbackColorStrength);
                    loaded.setFallbackColorDistance(parsed.fallbackColorDistance);
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to read techlights.json, using defaults", e);
            }
        }
        instance = loaded;
        save(configDir);
    }

    public static void save(Path configDir) {
        Path configFile = configDir.resolve("techlights.json");
        try {
            Files.createDirectories(configDir);
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to write techlights.json", e);
        }
    }
}
