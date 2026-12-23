package net.drakma.techlights.block;

import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.network.PlacementRotationData;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Shared placement, support-checking, and tooltip helpers.
 */
public final class TechLightHelper {
    public static final TagKey<Block> TECHLIGHTS_TAG = VersionBridge.get().createBlockTag("techlights", "techlights");
    public static final TagKey<Block> SWITCH_TAG = VersionBridge.get().createBlockTag("techlights", "switch");

    private TechLightHelper() {
    }

    public static void sendActionBar(Player player, String message) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal(message), true);
        }
    }

    public static void checkSupportBehind(Level level, BlockPos pos, BlockState state) {
        if (!state.hasProperty(AbstractTechLightBlock.DIRECTION)) {
            return;
        }
        TechLightDirection dir = state.getValue(AbstractTechLightBlock.DIRECTION);
        BlockPos supportPos = pos.relative(dir.toMcDirection().getOpposite());
        if (level.getBlockState(supportPos).isAir()) {
            Block.dropResources(state, level, pos, level.getBlockEntity(pos));
            level.destroyBlock(pos, false);
        }
    }

    public static BlockPos placeOnClickedFace(UseOnContext context, BlockState stateToPlace) {
        Level level = context.getLevel();
        BlockState placed = previewPlacement(level, context.getClickedPos(), context.getClickedFace(), stateToPlace,
                PlacementRotationData.get(context.getPlayer()));
        if (placed == null) {
            return null;
        }
        BlockPos targetPos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.isClientSide()) {
            if (!level.setBlock(targetPos, placed, 3)) {
                return null;
            }
            Player player = context.getPlayer();
            ItemStack stack = context.getItemInHand();
            if (player == null || !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return targetPos;
    }

    /** Turns one placed light around its mounting face. Neighboring bars update their end caps on their own. */
    public static void turnPlaced(ServerPlayer player, BlockPos pos, int turns) {
        ItemStack held = player.getMainHandItem();
        if (held.getItem() != TechLightsRegistries.SCREWDRIVER.get()
                || player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 8.0 * 8.0) {
            return;
        }
        Level level = VersionBridge.get().getPlayerLevel(player);
        if (!level.isLoaded(pos) || !level.mayInteract(player, pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof AbstractTechLightBlock)
                || !player.mayUseItemAt(pos, state.getValue(AbstractTechLightBlock.DIRECTION).toMcDirection(), held)) {
            return;
        }
        BlockState turned = LightOrientation.apply(state, (LightOrientation.turns(state) + turns) % 4);
        level.setBlock(pos, AbstractTechBarBlock.withUpdatedConnections(level, pos, turned), 3);
        if (turned.hasProperty(AbstractTechBarBlock.REVERSE)
                && level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity light) {
            light.setReverseDir(turned.getValue(AbstractTechBarBlock.REVERSE));
        }
    }

    public static BlockState previewPlacement(Level level, BlockPos support, Direction face, BlockState stateToPlace, int turns) {
        BlockPos targetPos = support.relative(face);
        if (!level.getBlockState(targetPos).isAir() && level.getBlockState(targetPos).getFluidState().getType() != Fluids.WATER) {
            return null;
        }
        boolean waterlogged = level.getFluidState(targetPos).getType() == Fluids.WATER;
        BlockState placed = stateToPlace
                .setValue(AbstractTechLightBlock.DIRECTION, TechLightDirection.fromMcDirection(face))
                .setValue(AbstractTechLightBlock.WATERLOGGED, waterlogged);
        return AbstractTechBarBlock.withUpdatedConnections(level, targetPos, LightOrientation.apply(placed, turns));
    }

    public static List<BlockPos> collectConnectedBars(Level level, BlockPos origin, BlockState originState) {
        List<BlockPos> result = new ArrayList<>();
        if (!(originState.getBlock() instanceof AbstractTechBarBlock)) {
            result.add(origin);
            return result;
        }
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && result.size() < 128) {
            BlockPos cur = queue.poll();
            result.add(cur);
            BlockState current = level.getBlockState(cur);
            Direction leftDirection = AbstractTechBarBlock.getLeftDirection(current);
            BlockPos left = cur.relative(leftDirection);
            BlockPos right = cur.relative(leftDirection.getOpposite());
            for (BlockPos next : new BlockPos[]{left, right}) {
                if (!visited.contains(next) && level.isLoaded(next)) {
                    BlockState ns = level.getBlockState(next);
                    if (AbstractTechBarBlock.connects(current, ns)) {
                        visited.add(next);
                        queue.add(next);
                    }
                }
            }
        }
        return result;
    }

    public static void appendScrewdriverTooltips(Consumer<Component> addLine) {
        if (VersionBridge.get().isClientShiftDown()) {
            addLine.accept(Component.literal("§2Shift + Right Click light to change brightness"));
            addLine.accept(Component.literal("§2Right Click switch then light to link/unlink"));
            addLine.accept(Component.literal("§2Shift + Right Click switch to change brightness of all linked lights"));
        } else {
            addLine.accept(Component.literal("§1§o(SHIFT for detailed tooltips)"));
        }
    }

    public static void appendSwitchTooltips(Consumer<Component> addLine) {
        if (VersionBridge.get().isClientShiftDown()) {
            addLine.accept(Component.literal("§2Using a screwdriver you can: "));
            addLine.accept(Component.literal("§2  Right Click switch then light to link/unlink"));
            addLine.accept(Component.literal("§2  Shift + Right Click switch to change brightness of all linked lights"));
        } else {
            addLine.accept(Component.literal("§1§o(SHIFT for detailed tooltips)"));
        }
    }
}
