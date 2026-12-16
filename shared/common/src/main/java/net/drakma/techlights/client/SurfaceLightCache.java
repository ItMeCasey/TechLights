package net.drakma.techlights.client;

import net.drakma.techlights.core.GlowMath;
import net.drakma.techlights.core.TechLightsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Computes and caches, per light, the solid block faces its block light falls on and how much light reaches each corner.
 */
public final class SurfaceLightCache {

    private static final float EPS = 0.004f;
    private static final Direction[] FACES = Direction.values();

    /** Faces lit by one light. {@code light} holds the light level (0-15) at four corners per face, in {@link #corners} order. */
    static final class LightFaces {
        final int reach;
        final int count;
        final BlockPos[] blocks;
        final Direction[] faces;
        final float[] light;
        /** Same corners as {@code light}: the level the corner should look like, falling off in a circle. */
        final float[] round;

        LightFaces(int reach, int count, BlockPos[] blocks, Direction[] faces, float[] light, float[] round) {
            this.round = round;
            this.reach = reach;
            this.count = count;
            this.blocks = blocks;
            this.faces = faces;
            this.light = light;
        }
    }

    private static final Map<BlockPos, LightFaces> CACHE = new HashMap<>();
    private static int version;

    private SurfaceLightCache() {
    }

    static synchronized LightFaces getOrBuild(Level level, ClientLightRegistry.ActiveLight light) {
        LightFaces faces = CACHE.get(light.pos());
        if (faces == null) {
            faces = build(level, light);
            CACHE.put(light.pos(), faces);
            version++;
        }
        return faces;
    }

    /** Changes whenever any cached light is added, dropped or rebuilt. */
    static synchronized int version() {
        return version;
    }

    /** Drops every cached light whose reach touches the 16-block section with the given minimum corner. */
    static synchronized void invalidateSection(int x0, int y0, int z0) {
        boolean dropped = CACHE.entrySet().removeIf(entry -> {
            BlockPos p = entry.getKey();
            int r = entry.getValue().reach + 1;
            return p.getX() + r >= x0 && p.getX() - r <= x0 + 15
                    && p.getY() + r >= y0 && p.getY() - r <= y0 + 15
                    && p.getZ() + r >= z0 && p.getZ() - r <= z0 + 15;
        });
        if (dropped) {
            version++;
        }
    }

    public static synchronized void invalidate(BlockPos pos) {
        if (CACHE.remove(pos) != null) {
            version++;
        }
    }

    public static synchronized void clear() {
        CACHE.clear();
        version++;
    }

    static boolean blocksLight(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.canOcclude() && state.isCollisionShapeFullBlock(level, pos);
    }

    private static LightFaces build(Level level, ClientLightRegistry.ActiveLight light) {
        int radius = TechLightsConfig.get().getFallbackLightRadius();
        int lum = light.maxLum();
        int reach = 0;
        while (reach < GlowMath.MAX_REACH && GlowMath.levelAt(lum, reach, radius) > 0f) {
            reach++;
        }
        int side = reach * 2 + 1;
        int bx = light.pos().getX(), by = light.pos().getY(), bz = light.pos().getZ();
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        // 0 = not looked at yet, 1 = lets light through, 2 = blocks it
        byte[] known = new byte[side * side * side];
        final int r = reach;
        GlowMath.Solid solid = (x, y, z) -> {
            int i = ((x + r) * side + y + r) * side + z + r;
            if (known[i] == 0) {
                probe.set(bx + x, by + y, bz + z);
                known[i] = (byte) (blocksLight(level, probe) ? 2 : 1);
            }
            return known[i] == 2;
        };
        byte[] steps = GlowMath.flood(solid, reach);

        int capacity = 256;
        BlockPos[] blocks = new BlockPos[capacity];
        Direction[] dirs = new Direction[capacity];
        float[] levels = new float[capacity * 4];
        float[] rounds = new float[capacity * 4];
        int count = 0;
        float[] v = new float[12];
        Direction mount = light.direction().toMcDirection();

        for (int cell = 0; cell < steps.length; cell++) {
            if (steps[cell] < 0 || GlowMath.levelAt(lum, steps[cell], radius) <= 0f) {
                continue;
            }
            int cx = cell / (side * side) - reach, cy = cell / side % side - reach, cz = cell % side - reach;
            for (Direction towardBlock : FACES) {
                int sx = cx + towardBlock.getStepX(), sy = cy + towardBlock.getStepY(), sz = cz + towardBlock.getStepZ();
                if (Math.abs(sx) > reach || Math.abs(sy) > reach || Math.abs(sz) > reach || !solid.at(sx, sy, sz)) {
                    continue;
                }
                Direction face = towardBlock.getOpposite();
                if (count == capacity) {
                    capacity *= 2;
                    blocks = Arrays.copyOf(blocks, capacity);
                    dirs = Arrays.copyOf(dirs, capacity);
                    levels = Arrays.copyOf(levels, capacity * 4);
                    rounds = Arrays.copyOf(rounds, capacity * 4);
                }
                blocks[count] = new BlockPos(bx + sx, by + sy, bz + sz);
                dirs[count] = face;
                corners(bx + sx, by + sy, bz + sz, face, v);
                for (int k = 0; k < 4; k++) {
                    float px = v[k * 3] - bx - 0.5f, py = v[k * 3 + 1] - by - 0.5f, pz = v[k * 3 + 2] - bz - 0.5f;
                    levels[count * 4 + k] = cornerLevel(steps, reach, lum, radius, face, cx, cy, cz, px - cx, py - cy, pz - cz);
                    float round = GlowMath.roundLevel(lum, Math.sqrt(px * px + py * py + pz * pz), radius);
                    rounds[count * 4 + k] = round <= 0f ? 0f : round * visibility(solid, mount, face, sx, sy, sz, px, py, pz);
                }
                count++;
            }
        }
        return new LightFaces(reach, count, blocks, dirs, levels, rounds);
    }

    /**
     * How much of the light a corner can see, 0..1. Tested against a few points across the lamp, so shadow edges
     * are soft. All coordinates are relative to the light block's center.
     */
    private static float visibility(GlowMath.Solid solid, Direction mount, Direction face,
                                    int sx, int sy, int sz, float px, float py, float pz) {
        int nx = face.getStepX(), ny = face.getStepY(), nz = face.getStepZ();
        // Sampled slightly inside the face, so a corner shared with a wall is not counted as in the wall.
        double fromX = 0.5 + px * 0.92 + (sx + nx * 0.5) * 0.08 + nx * 0.02;
        double fromY = 0.5 + py * 0.92 + (sy + ny * 0.5) * 0.08 + ny * 0.02;
        double fromZ = 0.5 + pz * 0.92 + (sz + nz * 0.5) * 0.08 + nz * 0.02;
        int seen = 0;
        for (int i = 0; i < 4; i++) {
            double a = (i & 1) == 0 ? -0.3 : 0.3, b = (i & 2) == 0 ? -0.3 : 0.3;
            double toX = 0.5 - mount.getStepX() * 0.3, toY = 0.5 - mount.getStepY() * 0.3, toZ = 0.5 - mount.getStepZ() * 0.3;
            if (mount.getStepX() != 0) {
                toY += a;
                toZ += b;
            } else if (mount.getStepY() != 0) {
                toX += a;
                toZ += b;
            } else {
                toX += a;
                toY += b;
            }
            if (GlowMath.clearPath(solid, fromX, fromY, fromZ, toX, toY, toZ)) {
                seen++;
            }
        }
        return seen / 4f;
    }

    /** The average light level of the reached cells in front of the face that meet at this corner. */
    private static float cornerLevel(byte[] steps, int reach, int lum, int radius, Direction face,
                                     int cx, int cy, int cz, float ox, float oy, float oz) {
        int side = reach * 2 + 1;
        int sx = face.getStepX() != 0 ? 0 : (ox > 0 ? 1 : -1);
        int sy = face.getStepY() != 0 ? 0 : (oy > 0 ? 1 : -1);
        int sz = face.getStepZ() != 0 ? 0 : (oz > 0 ? 1 : -1);
        float total = 0f;
        int cells = 0;
        for (int a = 0; a <= Math.abs(sx); a++) {
            for (int b = 0; b <= Math.abs(sy); b++) {
                for (int c = 0; c <= Math.abs(sz); c++) {
                    int x = cx + a * sx, y = cy + b * sy, z = cz + c * sz;
                    if (Math.abs(x) > reach || Math.abs(y) > reach || Math.abs(z) > reach) {
                        continue;
                    }
                    int s = steps[((x + reach) * side + y + reach) * side + z + reach];
                    if (s >= 0) {
                        total += GlowMath.levelAt(lum, s, radius);
                        cells++;
                    }
                }
            }
        }
        return cells == 0 ? 0f : total / cells;
    }

    /** Writes the four corners (x, y, z each) of a block face, pushed just off the surface. */
    static void corners(int bx, int by, int bz, Direction face, float[] out) {
        float x0 = bx, y0 = by, z0 = bz;
        float x1 = x0 + 1f, y1 = y0 + 1f, z1 = z0 + 1f;
        switch (face) {
            case UP -> set(out, x0, y1 + EPS, z0, x0, y1 + EPS, z1, x1, y1 + EPS, z1, x1, y1 + EPS, z0);
            case DOWN -> set(out, x0, y0 - EPS, z1, x0, y0 - EPS, z0, x1, y0 - EPS, z0, x1, y0 - EPS, z1);
            case NORTH -> set(out, x1, y1, z0 - EPS, x1, y0, z0 - EPS, x0, y0, z0 - EPS, x0, y1, z0 - EPS);
            case SOUTH -> set(out, x0, y1, z1 + EPS, x0, y0, z1 + EPS, x1, y0, z1 + EPS, x1, y1, z1 + EPS);
            case WEST -> set(out, x0 - EPS, y1, z0, x0 - EPS, y0, z0, x0 - EPS, y0, z1, x0 - EPS, y1, z1);
            case EAST -> set(out, x1 + EPS, y1, z1, x1 + EPS, y0, z1, x1 + EPS, y0, z0, x1 + EPS, y1, z0);
        }
    }

    private static void set(float[] out, float... values) {
        System.arraycopy(values, 0, out, 0, 12);
    }
}
