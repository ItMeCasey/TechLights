package net.drakma.techlights.client;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.TechLightDirection;
import net.drakma.techlights.core.LedStripEffect;
import net.drakma.techlights.core.TechLightColor;

/**
 * Computes per-vertex dynamic RGB + alpha multiplier for animated LED Light Bar effects.
 */
public final class AnimatedLightColor {
    private AnimatedLightColor() {
    }

    public static int packAnimatedRgba(
            LedStripEffect effect,
            TechLightDirection direction,
            int roll,
            TechLightColor alarmColor2,
            boolean reverseDir,
            int baseR, int baseG, int baseB,
            float baseAlpha,
            float vx, float vy, float vz,
            long clientTick
    ) {
        int r = baseR;
        int g = baseG;
        int b = baseB;
        float alpha = baseAlpha;
        double dirSign = reverseDir ? -1.0 : 1.0;
        var right = AbstractTechBarBlock.leftDirection(direction, roll).getOpposite();
        double axis = vx * right.getStepX() + vy * right.getStepY() + vz * right.getStepZ();

        switch (effect) {
            case SOLID -> {
            }
            case STROBE -> {
                if ((clientTick / 3L) % 2L != 0L) {
                    alpha = 0f;
                }
            }
            case PULSE -> {
                // Matches 8-frame frametime=3 pulse animation (24-tick cycle, trough at frame 0)
                float wave = 0.15f + 0.85f * (0.5f - 0.5f * (float) Math.cos(clientTick * (Math.PI / 12.0)));
                alpha *= wave;
            }
            case CHASE -> {
                // Traveling wave along +U / getRightDirection (0.25 cycles/block so adjacent blocks are 90deg apart)
                float wave = 0.20f + 0.80f * (0.5f + 0.5f * (float) Math.sin(clientTick * (Math.PI / 8.0) - dirSign * axis * (Math.PI * 0.5)));
                alpha *= wave;
            }
            case ALARM -> {
                if ((clientTick / 4L) % 2L != 0L) {
                    TechLightColor c2 = alarmColor2 != null ? alarmColor2 : TechLightColor.ORANGE;
                    r = c2.r();
                    g = c2.g();
                    b = c2.b();
                }
            }
            case RAINBOW_RUN -> {
                // Smooth spatial rainbow (0.12 cycles/block avoids opposite-hue gray interpolation on 1x1 quads)
                float hue = (float) ((axis * 0.12 - dirSign * (clientTick * 0.025)) % 1.0);
                if (hue < 0f) {
                    hue += 1f;
                }
                int rgb = hsvToRgb(hue, 0.90f, 1.0f);
                r = (rgb >> 16) & 0xFF;
                g = (rgb >> 8) & 0xFF;
                b = rgb & 0xFF;
            }
        }

        int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Computes a 2-opposite-sided rotating beam multiplier (0..1) for rotating beacon lights.
     */
    public static float computeBeaconBeamFactor(
            ClientLightRegistry.ActiveLight light,
            float vx, float vy, float vz,
            long clientTick
    ) {
        if (!light.isBeacon()) {
            return 1.0f;
        }
        double baseAngle = clientTick * (light.beaconSpeed() * 0.04);
        double dx = vx - (light.pos().getX() + 0.5);
        double dy = vy - (light.pos().getY() + 0.5);
        double dz = vz - (light.pos().getZ() + 0.5);

        double u, v;
        switch (light.direction()) {
            case UP, DOWN -> { u = dx; v = dz; }
            case NORTH, SOUTH -> { u = dx; v = dy; }
            default -> { u = dz; v = dy; }
        }
        double planeLenSq = u * u + v * v;
        if (planeLenSq < 0.04) {
            return 0.65f;
        }
        double invLen = 1.0 / Math.sqrt(planeLenSq);
        double nu = u * invLen;
        double nv = v * invLen;

        int beams = light.beamCount();
        double maxDot = 0.0;
        if (beams == 2) {
            double dot = Math.abs(nu * Math.sin(baseAngle) + nv * Math.cos(baseAngle));
            maxDot = dot;
        } else if (beams == 4) {
            double d1 = Math.abs(nu * Math.sin(baseAngle) + nv * Math.cos(baseAngle));
            double d2 = Math.abs(nu * Math.cos(baseAngle) - nv * Math.sin(baseAngle));
            maxDot = Math.max(d1, d2);
        } else {
            double step = (Math.PI * 2.0) / beams;
            for (int k = 0; k < beams; k++) {
                double a = baseAngle + k * step;
                double d = nu * Math.sin(a) + nv * Math.cos(a);
                if (d > maxDot) {
                    maxDot = d;
                }
            }
        }

        float beam = (float) (maxDot * maxDot);
        if (planeLenSq < 0.36) {
            float centerBlend = (float) ((0.36 - planeLenSq) / 0.32);
            centerBlend = Math.max(0f, Math.min(1f, centerBlend));
            beam = beam * (1f - centerBlend) + 0.65f * centerBlend;
        }
        return beam;
    }

    private static int hsvToRgb(float h, float s, float v) {
        float c = v * s;
        float x = c * (1f - Math.abs((h * 6f) % 2f - 1f));
        float m = v - c;
        float r1, g1, b1;
        int sector = (int) Math.floor(h * 6f) % 6;
        switch (sector) {
            case 0 -> { r1 = c; g1 = x; b1 = 0; }
            case 1 -> { r1 = x; g1 = c; b1 = 0; }
            case 2 -> { r1 = 0; g1 = c; b1 = x; }
            case 3 -> { r1 = 0; g1 = x; b1 = c; }
            case 4 -> { r1 = x; g1 = 0; b1 = c; }
            default -> { r1 = c; g1 = 0; b1 = x; }
        }
        int r = Math.round((r1 + m) * 255f);
        int g = Math.round((g1 + m) * 255f);
        int b = Math.round((b1 + m) * 255f);
        return (r << 16) | (g << 8) | b;
    }
}
