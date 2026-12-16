package net.drakma.techlights.client;

import net.drakma.techlights.core.GlowMath;
import net.drakma.techlights.core.LedStripEffect;
import net.drakma.techlights.core.TechLightsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loader and version independent part of the colored light. A Tech Light gives off ordinary (colorless) block light,
 * so this tints every block face that light falls on. All lights touching a face are combined into one quad.
 * Each version's FallbackLightRenderer calls {@link #prepare} once per frame, then draws {@link #emitTint}
 * with a multiplying blend (surface * (1 - alpha + rgb)) and {@link #emitGlow} with an additive one.
 */
public final class GlowRenderer {
    /** Block lookups per tick spent on noticing that walls around lights changed. */
    private static final int WATCH_BUDGET = 40_000;
    /** Ticks between refreshes of how much of the block light on a face comes from Tech Lights. */
    private static final int REFRESH_TICKS = 20;

    private static WeakReference<Level> sceneLevel = new WeakReference<>(null);
    private static final List<ClientLightRegistry.ActiveLight> inRange = new ArrayList<>();
    private static final List<ClientLightRegistry.ActiveLight> sceneLights = new ArrayList<>();
    private static int sceneVersion = -1;
    private static int sceneSkyDarken = -1;
    private static long sceneTick = Long.MIN_VALUE;
    private static long builtTick = Long.MIN_VALUE;
    private static long animatedTick = Long.MIN_VALUE;

    private static final Map<BlockPos, Long> sectionHashes = new HashMap<>();
    private static final List<BlockPos> sections = new ArrayList<>();
    private static int sectionCursor;

    private static int faceCount;
    private static float[] positions = new float[0];
    private static float[] normals = new float[0];
    private static float[] centers = new float[0];
    /** Per corner: how strongly the surface takes on color, 0..1. */
    private static float[] cover = new float[0];
    /** Per corner: what to multiply the surface's brightness by to turn the diamond of block light into a circle. */
    private static float[] shape = new float[0];
    /** Per corner: the strongest round light level reaching it. */
    private static float[] roundPeak = new float[0];
    /** Per corner: the strongest Tech Light level reaching it. */
    private static float[] peak = new float[0];
    /** Per corner: the sum of the weights of the lights reaching it. */
    private static float[] weight = new float[0];
    /** Red, green and blue per corner, weighted: static lights only, then including animated ones. */
    private static float[] staticSum = new float[0];
    private static float[] frameSum = new float[0];
    private static float[] frame = new float[0];
    private static final List<Animated> animated = new ArrayList<>();

    private static double eyeX, eyeY, eyeZ;
    private static float aheadX, aheadY, aheadZ;
    private static float strength;

    private record Animated(ClientLightRegistry.ActiveLight light, SurfaceLightCache.LightFaces faces, int[] slots) {
    }

    private record FaceId(BlockPos block, Direction face) {
    }

    private GlowRenderer() {
    }

    /** Cheap check for whether {@link #prepare} would have anything to draw, so callers can skip taking a buffer. */
    public static boolean hasWork(Level level) {
        return level != null
                && TechLightsConfig.get().isFallbackColoredLighting()
                && !ClientLightRegistry.getActiveLights(level).isEmpty()
                && !ShaderDetector.isShimmerPresent()
                && !ShaderDetector.isShaderPackInUse();
    }

    /**
     * Works out this frame's colors.
     *
     * @param lookX camera forward vector, used to skip what is behind the camera
     */
    public static void prepare(Level level, double camX, double camY, double camZ,
                               float lookX, float lookY, float lookZ, long tick) {
        eyeX = camX;
        eyeY = camY;
        eyeZ = camZ;
        aheadX = lookX;
        aheadY = lookY;
        aheadZ = lookZ;
        strength = TechLightsConfig.get().getFallbackColorStrength();
        if (sceneLevel.get() != level) {
            sceneLevel = new WeakReference<>(level);
            SurfaceLightCache.clear();
            sectionHashes.clear();
            sections.clear();
            sceneTick = Long.MIN_VALUE;
        }
        double maxDist = TechLightsConfig.get().getFallbackColorDistance();
        inRange.clear();
        for (ClientLightRegistry.ActiveLight light : ClientLightRegistry.getActiveLights(level)) {
            double dx = light.pos().getX() + 0.5 - camX;
            double dy = light.pos().getY() + 0.5 - camY;
            double dz = light.pos().getZ() + 0.5 - camZ;
            if (dx * dx + dy * dy + dz * dz <= maxDist * maxDist) {
                inRange.add(light);
            }
        }
        if (tick != sceneTick) {
            sceneTick = tick;
            // Older clients only compute this when the level is created.
            level.updateSkyBrightness();
            watchBlocks(level);
        }
        int skyDarken = level.getSkyDarken();
        if (sceneVersion != SurfaceLightCache.version() || skyDarken != sceneSkyDarken || !sameLights()
                || tick - builtTick >= REFRESH_TICKS || tick < builtTick) {
            rebuild(level, skyDarken, tick);
            animatedTick = Long.MIN_VALUE;
        }
        frame = staticSum;
        if (!animated.isEmpty()) {
            if (animatedTick != tick) {
                animatedTick = tick;
                System.arraycopy(staticSum, 0, frameSum, 0, faceCount * 12);
                for (Animated entry : animated) {
                    addAnimated(entry, tick);
                }
            }
            frame = frameSum;
        }
    }

    /** Hashes a few of the 16-block sections around the lights each tick, and drops cached lights where one changed. */
    private static void watchBlocks(Level level) {
        if (sectionCursor >= sections.size()) {
            sectionCursor = 0;
            sections.clear();
            Set<BlockPos> seen = new HashSet<>();
            int reach = GlowMath.MAX_REACH;
            for (ClientLightRegistry.ActiveLight light : inRange) {
                BlockPos p = light.pos();
                for (int x = (p.getX() - reach) >> 4; x <= (p.getX() + reach) >> 4; x++) {
                    for (int y = (p.getY() - reach) >> 4; y <= (p.getY() + reach) >> 4; y++) {
                        for (int z = (p.getZ() - reach) >> 4; z <= (p.getZ() + reach) >> 4; z++) {
                            BlockPos corner = new BlockPos(x << 4, y << 4, z << 4);
                            if (seen.add(corner)) {
                                sections.add(corner);
                            }
                        }
                    }
                }
            }
            sectionHashes.keySet().retainAll(seen);
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int spent = 0; spent < WATCH_BUDGET && sectionCursor < sections.size(); spent += 4096) {
            BlockPos corner = sections.get(sectionCursor++);
            long hash = 0xcbf29ce484222325L;
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        pos.set(corner.getX() + x, corner.getY() + y, corner.getZ() + z);
                        hash = (hash ^ (SurfaceLightCache.blocksLight(level, pos) ? 2 : 1)) * 0x100000001b3L;
                    }
                }
            }
            Long before = sectionHashes.put(corner, hash);
            if (before != null && before != hash) {
                SurfaceLightCache.invalidateSection(corner.getX(), corner.getY(), corner.getZ());
            }
        }
    }

    private static boolean sameLights() {
        int n = inRange.size();
        if (n != sceneLights.size()) {
            return false;
        }
        for (int i = 0; i < n; i++) {
            if (inRange.get(i) != sceneLights.get(i)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isStatic(ClientLightRegistry.ActiveLight light) {
        return light.effect() == LedStripEffect.SOLID && !light.isBeacon();
    }

    private static void rebuild(Level level, int skyDarken, long tick) {
        sceneLights.clear();
        sceneLights.addAll(inRange);
        sceneSkyDarken = skyDarken;
        builtTick = tick;
        animated.clear();
        Map<FaceId, Integer> slots = new HashMap<>();
        List<FaceId> ids = new ArrayList<>();
        List<SurfaceLightCache.LightFaces> built = new ArrayList<>(sceneLights.size());
        List<int[]> builtSlots = new ArrayList<>(sceneLights.size());
        for (ClientLightRegistry.ActiveLight light : sceneLights) {
            SurfaceLightCache.LightFaces faces = SurfaceLightCache.getOrBuild(level, light);
            int[] mine = new int[faces.count];
            for (int i = 0; i < faces.count; i++) {
                FaceId id = new FaceId(faces.blocks[i], faces.faces[i]);
                Integer slot = slots.get(id);
                if (slot == null) {
                    slot = ids.size();
                    slots.put(id, slot);
                    ids.add(id);
                }
                mine[i] = slot;
            }
            built.add(faces);
            builtSlots.add(mine);
        }
        sceneVersion = SurfaceLightCache.version();
        faceCount = ids.size();
        if (staticSum.length < faceCount * 12) {
            int size = Math.max(faceCount, 512) * 2;
            positions = new float[size * 12];
            normals = new float[size * 3];
            centers = new float[size * 3];
            cover = new float[size * 4];
            shape = new float[size * 4];
            roundPeak = new float[size * 4];
            peak = new float[size * 4];
            weight = new float[size * 4];
            staticSum = new float[size * 12];
            frameSum = new float[size * 12];
        }
        Arrays.fill(staticSum, 0, faceCount * 12, 0f);
        Arrays.fill(peak, 0, faceCount * 4, 0f);
        Arrays.fill(roundPeak, 0, faceCount * 4, 0f);
        Arrays.fill(weight, 0, faceCount * 4, 0f);
        for (int l = 0; l < sceneLights.size(); l++) {
            ClientLightRegistry.ActiveLight light = sceneLights.get(l);
            SurfaceLightCache.LightFaces faces = built.get(l);
            int[] mine = builtSlots.get(l);
            boolean fixed = isStatic(light);
            if (!fixed) {
                animated.add(new Animated(light, faces, mine));
            }
            float r = light.color().r(), g = light.color().g(), b = light.color().b();
            float max = Math.max(1f, Math.max(r, Math.max(g, b)));
            r /= max;
            g /= max;
            b /= max;
            for (int i = 0; i < faces.count; i++) {
                for (int k = 0; k < 4; k++) {
                    float lv = faces.light[i * 4 + k];
                    int corner = mine[i] * 4 + k;
                    peak[corner] = Math.max(peak[corner], lv);
                    float round = faces.round[i * 4 + k];
                    roundPeak[corner] = Math.max(roundPeak[corner], round);
                    float w = lightWeight(Math.max(round, 0.5f));
                    weight[corner] += w;
                    if (fixed) {
                        staticSum[corner * 3] += r * w;
                        staticSum[corner * 3 + 1] += g * w;
                        staticSum[corner * 3 + 2] += b * w;
                    }
                }
            }
        }
        float[] v = new float[12];
        for (int s = 0; s < faceCount; s++) {
            FaceId id = ids.get(s);
            BlockPos b = id.block;
            Direction f = id.face;
            SurfaceLightCache.corners(b.getX(), b.getY(), b.getZ(), f, v);
            System.arraycopy(v, 0, positions, s * 12, 12);
            normals[s * 3] = f.getStepX();
            normals[s * 3 + 1] = f.getStepY();
            normals[s * 3 + 2] = f.getStepZ();
            centers[s * 3] = b.getX() + 0.5f + f.getStepX() * 0.5f;
            centers[s * 3 + 1] = b.getY() + 0.5f + f.getStepY() * 0.5f;
            centers[s * 3 + 2] = b.getZ() + 0.5f + f.getStepZ() * 0.5f;
            BlockPos front = b.relative(f);
            float day = GlowMath.daylightFactor(level.getBrightness(LightLayer.SKY, front), skyDarken);
            float vanilla = Math.max(1, level.getBrightness(LightLayer.BLOCK, front));
            for (int k = 0; k < 4; k++) {
                float top = peak[s * 4 + k];
                // The share of this surface's block light that is ours: a torch nearby stays white.
                float share = Math.min(1f, (top + 1f) / vanilla);
                float round = roundPeak[s * 4 + k];
                float ours = share * share * day;
                cover[s * 4 + k] = ours * GlowMath.ease(round, 0f, 5f) * GlowMath.ease(top, 0f, 2f);
                float bend = brightness(round) / brightness(top);
                shape[s * 4 + k] = 1f + (Math.max(0.3f, Math.min(1.7f, bend)) - 1f) * ours * GlowMath.ease(top, 0f, 3f);
            }
        }
    }

    /** Roughly how bright Minecraft draws a surface at night for a block light level, ambient included. */
    private static float brightness(float level) {
        float l = level / 15f;
        return 0.3f + 0.7f * l / (4f - 3f * l);
    }

    private static float lightWeight(float level) {
        float w = level / 15f;
        return w * w * w;
    }

    private static void addAnimated(Animated entry, long tick) {
        ClientLightRegistry.ActiveLight light = entry.light;
        SurfaceLightCache.LightFaces faces = entry.faces;
        AnimatedLightColor.Frame anim = AnimatedLightColor.frame(light, faces.reach, tick);
        for (int i = 0; i < faces.count; i++) {
            int slot = entry.slots[i];
            int c = slot * 3;
            float centerBeam = light.isBeacon() ? anim.beam(centers[c], centers[c + 1], centers[c + 2]) : 1f;
            for (int k = 0; k < 4; k++) {
                float w = lightWeight(Math.max(faces.round[i * 4 + k], 0.5f));
                if (w <= 0f) {
                    continue;
                }
                int at = slot * 12 + k * 3;
                anim.add(frameSum, at, w, centerBeam, positions[at], positions[at + 1], positions[at + 2]);
            }
        }
    }

    public static boolean tinted() {
        return strength > 0f;
    }

    /** Emits, in world coordinates, the quads that tint surfaces toward the light's color. */
    public static void emitTint(LightPlacementPreview.Vertex out) {
        emit(true, out);
    }

    /** Emits, in world coordinates, the quads that add a little colored brightness close to the lights. */
    public static void emitGlow(LightPlacementPreview.Vertex out) {
        emit(false, out);
    }

    private static void emit(boolean tint, LightPlacementPreview.Vertex out) {
        float[] sum = frame;
        float full = Math.min(1f, strength * 0.52f);
        float add = 0.45f / (1f + 1.9f * strength);
        for (int s = 0; s < faceCount; s++) {
            double rx = centers[s * 3] - eyeX, ry = centers[s * 3 + 1] - eyeY, rz = centers[s * 3 + 2] - eyeZ;
            if (rx * aheadX + ry * aheadY + rz * aheadZ < -0.9
                    || rx * normals[s * 3] + ry * normals[s * 3 + 1] + rz * normals[s * 3 + 2] > 0) {
                continue;
            }
            float most = 0f;
            for (int k = 0; k < 4; k++) {
                int corner = s * 4 + k;
                most = Math.max(most, tint ? cover[corner] + Math.abs(shape[corner] - 1f) : cover[corner] * glowFalloff(roundPeak[corner]));
            }
            if (most < 1f / 255f) {
                continue;
            }
            for (int k = 0; k < 4; k++) {
                int corner = s * 4 + k;
                float total = weight[corner];
                float scale = total > 0f ? 1f / total : 0f;
                float r = Math.min(1f, sum[corner * 3] * scale);
                float g = Math.min(1f, sum[corner * 3 + 1] * scale);
                float b = Math.min(1f, sum[corner * 3 + 2] * scale);
                float x = positions[corner * 3], y = positions[corner * 3 + 1], z = positions[corner * 3 + 2];
                if (tint) {
                    // The blend is surface * (1 - alpha + rgb), so a multiplier above 1 brightens.
                    float t = cover[corner] * full;
                    float k2 = shape[corner];
                    float mr = k2 * (1f - t + t * r), mg = k2 * (1f - t + t * g), mb = k2 * (1f - t + t * b);
                    float alpha = 1f - Math.min(1f, Math.min(mr, Math.min(mg, mb)));
                    out.add(x, y, z, byteOf(mr - 1f + alpha), byteOf(mg - 1f + alpha), byteOf(mb - 1f + alpha), byteOf(alpha));
                } else {
                    float a = cover[corner] * glowFalloff(roundPeak[corner]) * add;
                    out.add(x, y, z, Math.round(r * 255f), Math.round(g * 255f), Math.round(b * 255f), Math.round(a * 255f));
                }
            }
        }
    }

    private static int byteOf(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255f)));
    }

    private static float glowFalloff(float level) {
        float t = Math.max(0f, (level - 9f) / 6f);
        return t * t;
    }
}
