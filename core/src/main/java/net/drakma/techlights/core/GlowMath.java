package net.drakma.techlights.core;

import java.util.Arrays;

/**
 * Math for the built-in colored light, kept free of Minecraft types.
 */
public final class GlowMath {
    /** How much of the color full daylight takes away. */
    public static final float DAYLIGHT_DIM = 0.85f;
    /** Block light never travels further than this. */
    public static final int MAX_REACH = 15;

    private GlowMath() {
    }

    @FunctionalInterface
    public interface Solid {
        boolean at(int x, int y, int z);
    }

    /**
     * Steps from the origin to every cell within {@code reach}, moving between face-adjacent cells and never into
     * solid ones, which is how Minecraft spreads block light. The result is a cube of side {@code 2 * reach + 1}
     * indexed by {@code ((x + reach) * side + y + reach) * side + z + reach}; unreached cells hold -1.
     */
    public static byte[] flood(Solid solid, int reach) {
        int side = reach * 2 + 1;
        byte[] steps = new byte[side * side * side];
        Arrays.fill(steps, (byte) -1);
        int[] queue = new int[steps.length];
        int head = 0, tail = 0;
        int origin = (reach * side + reach) * side + reach;
        steps[origin] = 0;
        queue[tail++] = origin;
        int[] move = {side * side, -side * side, side, -side, 1, -1};
        int[] dx = {1, -1, 0, 0, 0, 0}, dy = {0, 0, 1, -1, 0, 0}, dz = {0, 0, 0, 0, 1, -1};
        while (head < tail) {
            int cell = queue[head++];
            int next = steps[cell] + 1;
            if (next > reach) {
                continue;
            }
            int x = cell / (side * side) - reach, y = cell / side % side - reach, z = cell % side - reach;
            for (int d = 0; d < 6; d++) {
                int nx = x + dx[d], ny = y + dy[d], nz = z + dz[d];
                if (Math.abs(nx) + Math.abs(ny) + Math.abs(nz) > reach) {
                    continue;
                }
                int n = cell + move[d];
                if (steps[n] < 0 && !solid.at(nx, ny, nz)) {
                    steps[n] = (byte) next;
                    queue[tail++] = n;
                }
            }
        }
        return steps;
    }

    /** Light level that arrives after {@code steps}, with the configured radius (16 = same as block light). */
    public static float levelAt(int luminance, int steps, int configRadius) {
        return Math.max(0f, luminance - steps * (16f / configRadius));
    }

    /**
     * The light level a point the light can see should look like it has: block light spreads in a diamond,
     * so this falls off with straight-line distance instead.
     */
    public static float roundLevel(int luminance, double distance, int configRadius) {
        return (float) Math.max(0.0, luminance - 1.2 * distance * (16.0 / configRadius));
    }

    /** True when no solid cell lies on the segment between the two points. */
    public static boolean clearPath(Solid solid, double x0, double y0, double z0, double x1, double y1, double z1) {
        int x = floor(x0), y = floor(y0), z = floor(z0);
        int endX = floor(x1), endY = floor(y1), endZ = floor(z1);
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
        double tdx = dx == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dx);
        double tdy = dy == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dy);
        double tdz = dz == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dz);
        double tx = dx == 0 ? Double.POSITIVE_INFINITY : (dx > 0 ? x + 1 - x0 : x0 - x) * tdx;
        double ty = dy == 0 ? Double.POSITIVE_INFINITY : (dy > 0 ? y + 1 - y0 : y0 - y) * tdy;
        double tz = dz == 0 ? Double.POSITIVE_INFINITY : (dz > 0 ? z + 1 - z0 : z0 - z) * tdz;
        while (true) {
            if (solid.at(x, y, z)) {
                return false;
            }
            if ((x == endX && y == endY && z == endZ) || Math.min(tx, Math.min(ty, tz)) > 1) {
                return true;
            }
            if (tx <= ty && tx <= tz) {
                x += sx;
                tx += tdx;
            } else if (ty <= tz) {
                y += sy;
                ty += tdy;
            } else {
                z += sz;
                tz += tdz;
            }
        }
    }

    private static int floor(double v) {
        return (int) Math.floor(v);
    }

    /** 0 at or below {@code from}, 1 at or above {@code to}, eased in between. */
    public static float ease(float value, float from, float to) {
        float t = Math.max(0f, Math.min(1f, (value - from) / (to - from)));
        return t * t * (3f - 2f * t);
    }

    public static float daylightFactor(int skyLight, int skyDarken) {
        float sun = Math.max(0f, Math.min(1f, (11 - skyDarken) / 11f));
        return 1f - DAYLIGHT_DIM * (skyLight / 15f) * sun;
    }
}
