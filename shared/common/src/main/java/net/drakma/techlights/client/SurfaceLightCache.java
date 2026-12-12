package net.drakma.techlights.client;

import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Computes and caches surface-projected colored light quads on exposed solid block faces around active Tech Lights.
 */
public final class SurfaceLightCache {

    public record LitQuad(
            float x1, float y1, float z1, float a1, int ia1,
            float x2, float y2, float z2, float a2, int ia2,
            float x3, float y3, float z3, float a3, int ia3,
            float x4, float y4, float z4, float a4, int ia4,
            int r, int g, int b
    ) {
    }

    private static final Map<BlockPos, List<LitQuad>> CACHE = new ConcurrentHashMap<>();

    private SurfaceLightCache() {
    }

    public static List<LitQuad> getOrBuildQuads(Level level, ClientLightRegistry.ActiveLight light) {
        return CACHE.computeIfAbsent(light.pos(), pos -> buildQuadsForLight(level, light));
    }

    public static void invalidate(BlockPos pos) {
        CACHE.remove(pos);
    }

    public static void clear() {
        CACHE.clear();
    }

    public static List<LitQuad> buildQuadsForLight(Level level, ClientLightRegistry.ActiveLight light) {
        List<LitQuad> quads = new ArrayList<>();
        TechLightsConfig cfg = TechLightsConfig.get();
        float lumFactor = light.maxLum() / 15.0f;
        float radius = Math.max(2.0f, (cfg.getFallbackLightRadius() / 16.0f) * 3.5f * lumFactor);
        int range = Math.min(3, (int) Math.ceil(radius));

        Direction mountDir = light.direction().toMcDirection();
        double lx = light.pos().getX() + 0.5 - mountDir.getStepX() * 0.35;
        double ly = light.pos().getY() + 0.5 - mountDir.getStepY() * 0.35;
        double lz = light.pos().getZ() + 0.5 - mountDir.getStepZ() * 0.35;

        float baseAlpha = 0.88f * cfg.getFallbackLightIntensity() * lumFactor;
        float falloffBlend = cfg.getFallbackLightFalloff();
        float minFacing = cfg.getFallbackFacingBoost();
        TechLightColor color = light.color();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos adj = new BlockPos.MutableBlockPos();

        int bx = light.pos().getX();
        int by = light.pos().getY();
        int bz = light.pos().getZ();

        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -range; dy <= range; dy++) {
                for (int dz = -range; dz <= range; dz++) {
                    pos.set(bx + dx, by + dy, bz + dz);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isCollisionShapeFullBlock(level, pos)) {
                        continue;
                    }
                    for (Direction face : Direction.values()) {
                        adj.setWithOffset(pos, face);
                        if (level.getBlockState(adj).isCollisionShapeFullBlock(level, adj)) {
                            continue;
                        }
                        double fcx = pos.getX() + 0.5 + face.getStepX() * 0.5;
                        double fcy = pos.getY() + 0.5 + face.getStepY() * 0.5;
                        double fcz = pos.getZ() + 0.5 + face.getStepZ() * 0.5;
                        double toLightX = lx - fcx;
                        double toLightY = ly - fcy;
                        double toLightZ = lz - fcz;
                        double dot = toLightX * face.getStepX() + toLightY * face.getStepY() + toLightZ * face.getStepZ();
                        if (dot <= 0.0) {
                            continue;
                        }

                        LitQuad quad = buildFaceQuad(pos, face, lx, ly, lz, radius, baseAlpha, falloffBlend, minFacing, color);
                        if (quad != null) {
                            quads.add(quad);
                        }
                    }
                }
            }
        }
        return quads;
    }

    private static LitQuad buildFaceQuad(
            BlockPos pos, Direction face,
            double lx, double ly, double lz,
            float radius, float baseAlpha, float falloffBlend, float minFacing, TechLightColor color
    ) {
        float x0 = pos.getX();
        float y0 = pos.getY();
        float z0 = pos.getZ();
        float x1 = x0 + 1f;
        float y1 = y0 + 1f;
        float z1 = z0 + 1f;
        float eps = 0.004f;

        float[][] v = switch (face) {
            case UP -> new float[][]{{x0, y1 + eps, z0}, {x0, y1 + eps, z1}, {x1, y1 + eps, z1}, {x1, y1 + eps, z0}};
            case DOWN -> new float[][]{{x0, y0 - eps, z1}, {x0, y0 - eps, z0}, {x1, y0 - eps, z0}, {x1, y0 - eps, z1}};
            case NORTH -> new float[][]{{x1, y1, z0 - eps}, {x1, y0, z0 - eps}, {x0, y0, z0 - eps}, {x0, y1, z0 - eps}};
            case SOUTH -> new float[][]{{x0, y1, z1 + eps}, {x0, y0, z1 + eps}, {x1, y0, z1 + eps}, {x1, y1, z1 + eps}};
            case WEST -> new float[][]{{x0 - eps, y1, z0}, {x0 - eps, y0, z0}, {x0 - eps, y0, z1}, {x0 - eps, y1, z1}};
            case EAST -> new float[][]{{x1 + eps, y1, z1}, {x1 + eps, y0, z1}, {x1 + eps, y0, z0}, {x1 + eps, y1, z0}};
        };

        float a0 = vertexAlpha(v[0][0], v[0][1], v[0][2], face, lx, ly, lz, radius, baseAlpha, falloffBlend, minFacing);
        float a1 = vertexAlpha(v[1][0], v[1][1], v[1][2], face, lx, ly, lz, radius, baseAlpha, falloffBlend, minFacing);
        float a2 = vertexAlpha(v[2][0], v[2][1], v[2][2], face, lx, ly, lz, radius, baseAlpha, falloffBlend, minFacing);
        float a3 = vertexAlpha(v[3][0], v[3][1], v[3][2], face, lx, ly, lz, radius, baseAlpha, falloffBlend, minFacing);

        if (a0 <= 0.02f && a1 <= 0.02f && a2 <= 0.02f && a3 <= 0.02f) {
            return null;
        }
        return new LitQuad(
                v[0][0], v[0][1], v[0][2], a0, clampAlphaByte(a0),
                v[1][0], v[1][1], v[1][2], a1, clampAlphaByte(a1),
                v[2][0], v[2][1], v[2][2], a2, clampAlphaByte(a2),
                v[3][0], v[3][1], v[3][2], a3, clampAlphaByte(a3),
                color.r(), color.g(), color.b()
        );
    }

    private static int clampAlphaByte(float alpha) {
        return Math.max(0, Math.min(255, Math.round(alpha * 255f)));
    }

    private static float vertexAlpha(
            float vx, float vy, float vz, Direction face,
            double lx, double ly, double lz,
            float radius, float baseAlpha, float falloffBlend, float minFacing
    ) {
        double dx = lx - vx;
        double dy = ly - vy;
        double dz = lz - vz;
        double distSq = dx * dx + dy * dy + dz * dz;
        double dist = Math.sqrt(distSq);
        if (dist >= radius) {
            return 0f;
        }
        double linear = 1.0 - (dist / radius);
        double falloff = (1.0 - falloffBlend) * linear + falloffBlend * (linear * linear);
        double dot = dist > 0.001 ? Math.max(0.0, (dx * face.getStepX() + dy * face.getStepY() + dz * face.getStepZ()) / dist) : 1.0;
        double facingBoost = minFacing + (1.0 - minFacing) * dot;
        return (float) Math.min(1.0, baseAlpha * falloff * facingBoost);
    }
}
