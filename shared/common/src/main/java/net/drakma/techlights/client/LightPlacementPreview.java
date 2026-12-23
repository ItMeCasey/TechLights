package net.drakma.techlights.client;

import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.LightOrientation;
import net.drakma.techlights.block.TechLightHelper;
import net.drakma.techlights.item.TechLightPlacementItem;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.platform.PlatformBridge;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.List;

public final class LightPlacementPreview {
    private static boolean rotationHeld;

    private LightPlacementPreview() {
    }

    public record Ghost(BlockPos pos, List<AABB> boxes, Direction face, Direction forward, float height,
                        int red, int green, int blue) {
        public void draw(Vertex vertex) {
            for (AABB box : boxes) {
                drawBox(vertex, box, red, green, blue, 112);
            }
            FaceVertex arrow = (x, y, z) -> vertex.add(x, y, z, 255, 245, 190, 230);
            arrowQuad(arrow, -0.3f, 0.05f, 0.05f, 0.05f);
            arrowQuad(arrow, 0.05f, 0.17f, 0.32f, 0);
        }

        /** A flat piece of the arrow, from one half width to another, drawn so it shows from both sides. */
        private void arrowQuad(FaceVertex vertex, float from, float fromHalf, float to, float toHalf) {
            float[][] corners = {{from, -fromHalf}, {to, -toHalf}, {to, toHalf}, {from, fromHalf}};
            for (float[] corner : corners) {
                arrowPoint(vertex, corner[0], corner[1]);
            }
            for (int i = corners.length - 1; i >= 0; i--) {
                arrowPoint(vertex, corners[i][0], corners[i][1]);
            }
        }

        private void arrowPoint(FaceVertex vertex, float along, float across) {
            Direction side = LightOrientation.turn(forward, face, 1);
            vertex.add(0.5f + forward.getStepX() * along + side.getStepX() * across + face.getStepX() * height,
                    0.5f + forward.getStepY() * along + side.getStepY() * across + face.getStepY() * height,
                    0.5f + forward.getStepZ() * along + side.getStepZ() * across + face.getStepZ() * height);
        }

        private static void drawBox(Vertex vertex, AABB box, int red, int green, int blue, int alpha) {
            FaceVertex colored = (x, y, z) -> vertex.add(x, y, z, red, green, blue, alpha);
            float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
            float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;
            face(colored, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
            face(colored, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
            face(colored, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
            face(colored, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
            face(colored, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
            face(colored, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        }

        private static void face(FaceVertex vertex, float x0, float y0, float z0, float x1, float y1, float z1,
                                 float x2, float y2, float z2, float x3, float y3, float z3) {
            vertex.add(x0, y0, z0);
            vertex.add(x1, y1, z1);
            vertex.add(x2, y2, z2);
            vertex.add(x3, y3, z3);
        }
    }

    @FunctionalInterface
    private interface FaceVertex {
        void add(float x, float y, float z);
    }

    @FunctionalInterface
    public interface Vertex {
        void add(float x, float y, float z, int red, int green, int blue, int alpha);
    }

    public static Ghost capture() {
        Minecraft mc = Minecraft.getInstance();
        boolean down = PlatformBridge.get().isRotateKeyDown();
        boolean rotate = down && !rotationHeld;
        rotationHeld = down;
        if (!mc.mouseHandler.isMouseGrabbed() || !mc.isWindowActive() || mc.player == null || mc.level == null
                || mc.player.isSpectator()) {
            return null;
        }
        ItemStack stack = mc.player.getMainHandItem();
        int step = VersionBridge.get().isClientShiftDown() ? 3 : 1;
        if (stack.getItem() == TechLightsRegistries.SCREWDRIVER.get()) {
            if (rotate && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                    && mc.level.getBlockState(hit.getBlockPos()).getBlock() instanceof AbstractTechLightBlock) {
                PlatformBridge.get().sendPlacementRotation(new PlacementRotationData(step, hit.getBlockPos()));
            }
            return null;
        }
        if (!(stack.getItem() instanceof TechLightPlacementItem)) {
            stack = mc.player.getOffhandItem();
            if (!mc.player.getMainHandItem().isEmpty()) {
                return null;
            }
        }
        if (!(stack.getItem() instanceof TechLightPlacementItem light)) {
            return null;
        }
        int turns = PlacementRotationData.get(mc.player);
        if (rotate) {
            turns = (turns + step) % 4;
            var data = new PlacementRotationData(turns);
            data.apply(mc.player);
            PlatformBridge.get().sendPlacementRotation(data);
        }
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        Direction face = hit.getDirection();
        BlockPos pos = hit.getBlockPos().relative(face);
        if (!mc.player.mayUseItemAt(pos, face, stack)) {
            return null;
        }
        var state = TechLightHelper.previewPlacement(mc.level, hit.getBlockPos(), face, light.placementState(), turns);
        if (state == null) {
            return null;
        }
        var color = light.getColor();
        var shape = state.getShape(mc.level, pos, CollisionContext.of(mc.player));
        AABB bounds = shape.bounds();
        double top = switch (face) {
            case UP -> bounds.maxY - 0.5;
            case DOWN -> 0.5 - bounds.minY;
            case SOUTH -> bounds.maxZ - 0.5;
            case NORTH -> 0.5 - bounds.minZ;
            case EAST -> bounds.maxX - 0.5;
            case WEST -> 0.5 - bounds.minX;
        };
        return new Ghost(pos, shape.toAabbs(), face, LightOrientation.forward(state), (float) top + 0.02f,
                72 + color.r() * 183 / 255, 72 + color.g() * 183 / 255, 72 + color.b() * 183 / 255);
    }
}
