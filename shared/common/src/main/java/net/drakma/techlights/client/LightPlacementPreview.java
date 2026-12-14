package net.drakma.techlights.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.TechLightHelper;
import net.drakma.techlights.item.TechLightPlacementItem;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.platform.PlatformBridge;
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

    public record Ghost(BlockPos pos, List<AABB> boxes, AABB tip, int red, int green, int blue) {
        public void draw(Vertex vertex) {
            for (AABB box : boxes) {
                drawBox(vertex, box, red, green, blue, 112);
            }
            if (tip != null) {
                drawBox(vertex, tip, 255, 245, 190, 200);
            }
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
        boolean down = VersionBridge.get().isClientKeyDown(InputConstants.KEY_R);
        boolean rotate = down && !rotationHeld;
        rotationHeld = down;
        if (!mc.mouseHandler.isMouseGrabbed() || !mc.isWindowActive() || mc.player == null || mc.level == null
                || mc.player.isSpectator()) {
            return null;
        }
        ItemStack stack = mc.player.getMainHandItem();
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
            turns = Math.floorMod(turns + (VersionBridge.get().isClientShiftDown() ? -1 : 1), 4);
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
        AABB tip = null;
        if (state.getBlock() instanceof AbstractTechBarBlock) {
            Direction heading = AbstractTechBarBlock.getLeftDirection(state);
            if (!state.getValue(AbstractTechBarBlock.REVERSE)) {
                heading = heading.getOpposite();
            }
            var center = shape.bounds().getCenter();
            double x = center.x + heading.getStepX() * 0.42 + face.getStepX() * 0.075;
            double y = center.y + heading.getStepY() * 0.42 + face.getStepY() * 0.075;
            double z = center.z + heading.getStepZ() * 0.42 + face.getStepZ() * 0.075;
            tip = new AABB(x - 0.035, y - 0.035, z - 0.035, x + 0.035, y + 0.035, z + 0.035);
        }
        return new Ghost(pos, shape.toAabbs(), tip,
                72 + color.r() * 183 / 255, 72 + color.g() * 183 / 255, 72 + color.b() * 183 / 255);
    }
}
