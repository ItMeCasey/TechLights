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

    /** One animated light's color for one tick. Everything that is the same for all of its corners is computed once. */
    static Frame frame(ClientLightRegistry.ActiveLight light, int range, long clientTick) {
        return new Frame(light, range, clientTick);
    }

    static final class Frame {
        private final float r, g, b;
        private final boolean beacon;
        private final int axisX, axisY, axisZ, axisMin;
        /** Per position along the bar's axis: brightness for CHASE, packed RGB for RAINBOW_RUN. */
        private final float[] wave;
        private final int[] hues;
        private final double cx, cy, cz;
        private final int plane, beams;
        private final double[] sin, cos;

        Frame(ClientLightRegistry.ActiveLight light, int range, long clientTick) {
            LedStripEffect effect = light.effect();
            TechLightColor color = light.color();
            float level = 1f;
            switch (effect) {
                case STROBE -> level = (clientTick / 3L) % 2L != 0L ? 0f : 1f;
                // Matches 8-frame frametime=3 pulse animation (24-tick cycle, trough at frame 0)
                case PULSE -> level = 0.15f + 0.85f * (0.5f - 0.5f * (float) Math.cos(clientTick * (Math.PI / 12.0)));
                case ALARM -> {
                    if ((clientTick / 4L) % 2L != 0L) {
                        color = light.alarmColor2() != null ? light.alarmColor2() : TechLightColor.ORANGE;
                    }
                }
                default -> {
                }
            }
            // Full-strength hue, dimmed toward a dark (not white) surface when the effect is off.
            float max = Math.max(1f, Math.max(color.r(), Math.max(color.g(), color.b())));
            float shown = 0.15f + 0.85f * level;
            r = color.r() / max * shown;
            g = color.g() / max * shown;
            b = color.b() / max * shown;

            var right = AbstractTechBarBlock.leftDirection(light.direction(), light.roll()).getOpposite();
            axisX = right.getStepX();
            axisY = right.getStepY();
            axisZ = right.getStepZ();
            int origin = light.pos().getX() * axisX + light.pos().getY() * axisY + light.pos().getZ() * axisZ;
            axisMin = origin - range - 2;
            int steps = range * 2 + 6;
            double dirSign = light.reverseDir() ? -1.0 : 1.0;
            wave = effect == LedStripEffect.CHASE ? new float[steps] : null;
            hues = effect == LedStripEffect.RAINBOW_RUN ? new int[steps] : null;
            for (int i = 0; i < steps; i++) {
                int axis = axisMin + i;
                if (wave != null) {
                    // Traveling wave along +U / getRightDirection (0.25 cycles/block so adjacent blocks are 90deg apart)
                    wave[i] = 0.20f + 0.80f * (0.5f + 0.5f * (float) Math.sin(clientTick * (Math.PI / 8.0) - dirSign * axis * (Math.PI * 0.5)));
                }
                if (hues != null) {
                    // Smooth spatial rainbow (0.12 cycles/block avoids opposite-hue gray interpolation on 1x1 quads)
                    float hue = (float) ((axis * 0.12 - dirSign * (clientTick * 0.025)) % 1.0);
                    if (hue < 0f) {
                        hue += 1f;
                    }
                    hues[i] = hsvToRgb(hue, 0.90f, 1.0f);
                }
            }

            beacon = light.isBeacon();
            cx = light.pos().getX() + 0.5;
            cy = light.pos().getY() + 0.5;
            cz = light.pos().getZ() + 0.5;
            plane = switch (light.direction()) {
                case UP, DOWN -> 0;
                case NORTH, SOUTH -> 1;
                default -> 2;
            };
            beams = light.beamCount();
            sin = new double[beams];
            cos = new double[beams];
            double baseAngle = clientTick * (light.beaconSpeed() * 0.04);
            for (int k = 0; k < beams; k++) {
                double angle = baseAngle + k * (Math.PI * 2.0) / beams;
                sin[k] = Math.sin(angle);
                cos[k] = Math.cos(angle);
            }
        }

        /** Rotating beam multiplier (0..1) at a point; only meaningful for beacons. */
        float beam(float vx, float vy, float vz) {
            double dx = vx - cx, dy = vy - cy, dz = vz - cz;
            double u = plane == 2 ? dz : dx;
            double v = plane == 0 ? dz : dy;
            double planeLenSq = u * u + v * v;
            if (planeLenSq < 0.04) {
                return 0.65f;
            }
            double invLen = 1.0 / Math.sqrt(planeLenSq);
            double maxDot = 0.0;
            for (int k = 0; k < beams; k++) {
                double d = (u * sin[k] + v * cos[k]) * invLen;
                if (beams == 2) {
                    d = Math.abs(d);
                }
                if (d > maxDot) {
                    maxDot = d;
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

        /** Adds this light's contribution for one corner to {@code sum[at..at+2]}. */
        void add(float[] sum, int at, float alpha, float centerBeam, float vx, float vy, float vz) {
            float cr = r, cg = g, cb = b;
            if (beacon) {
                alpha *= 0.2f + 0.8f * (0.65f * centerBeam + 0.35f * beam(vx, vy, vz));
            }
            if (wave != null || hues != null) {
                int i = Math.round(vx * axisX + vy * axisY + vz * axisZ) - axisMin;
                if (wave != null) {
                    alpha *= wave[Math.max(0, Math.min(wave.length - 1, i))];
                } else {
                    int rgb = hues[Math.max(0, Math.min(hues.length - 1, i))];
                    cr = ((rgb >> 16) & 0xFF) / 255f;
                    cg = ((rgb >> 8) & 0xFF) / 255f;
                    cb = (rgb & 0xFF) / 255f;
                }
            }
            sum[at] += cr * alpha;
            sum[at + 1] += cg * alpha;
            sum[at + 2] += cb * alpha;
        }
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
