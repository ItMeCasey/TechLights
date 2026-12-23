package net.drakma.techlights.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.UnaryOperator;

/** Quarter turns about the outward normal of the mounting face. */
public final class LightOrientation {
    public static final IntegerProperty ROLL = IntegerProperty.create("roll", 0, 3);

    public static final IntegerProperty BAR_ROLL = IntegerProperty.create("roll", 0, 1);

    private LightOrientation() {
    }

    public static int roll(BlockState state) {
        return state.hasProperty(BAR_ROLL) ? state.getValue(BAR_ROLL) : state.getValue(ROLL);
    }

    public static BlockState apply(BlockState state, int turns) {
        if (state.hasProperty(BAR_ROLL)) {
            return state.setValue(BAR_ROLL, turns % 2).setValue(AbstractTechBarBlock.REVERSE, turns >= 2);
        }
        return state.hasProperty(ROLL) ? state.setValue(ROLL, turns) : state;
    }

    /** The rotation that {@link #apply} would need to give this state. */
    public static int turns(BlockState state) {
        if (state.hasProperty(BAR_ROLL)) {
            return state.getValue(BAR_ROLL) + (state.getValue(AbstractTechBarBlock.REVERSE) ? 2 : 0);
        }
        return state.hasProperty(ROLL) ? state.getValue(ROLL) : 0;
    }

    /** Where the light points along its mounting face: the effect's travel on a bar, the lens side on the others. */
    public static Direction forward(BlockState state) {
        if (state.getBlock() instanceof AbstractTechBarBlock) {
            Direction left = AbstractTechBarBlock.getLeftDirection(state);
            return state.getValue(AbstractTechBarBlock.REVERSE) ? left : left.getOpposite();
        }
        TechLightDirection direction = state.getValue(AbstractTechLightBlock.DIRECTION);
        Direction base = switch (direction) {
            case UP -> Direction.SOUTH;
            case DOWN -> Direction.NORTH;
            default -> Direction.UP;
        };
        return turn(base, direction.toMcDirection(), roll(state));
    }

    /** Moves the mounting face and the forward direction together, for rotated and mirrored structures. */
    static BlockState transform(BlockState state, UnaryOperator<Direction> map) {
        Direction face = map.apply(state.getValue(AbstractTechLightBlock.DIRECTION).toMcDirection());
        Direction forward = map.apply(forward(state));
        BlockState moved = state.setValue(AbstractTechLightBlock.DIRECTION, TechLightDirection.fromMcDirection(face));
        for (int turns = 0; turns < 4; turns++) {
            BlockState turned = apply(moved, turns);
            if (forward(turned) == forward) {
                return state.getBlock() instanceof AbstractTechBarBlock
                        ? AbstractTechBarBlock.withMovedConnections(state, turned, map) : turned;
            }
        }
        return moved;
    }

    public static Direction turn(Direction direction, Direction face, int turns) {
        Direction rotated = direction;
        for (int i = 0; i < turns; i++) {
            // Clockwise as seen looking at the mounting surface.
            int x = rotated.getStepY() * face.getStepZ() - rotated.getStepZ() * face.getStepY();
            int y = rotated.getStepZ() * face.getStepX() - rotated.getStepX() * face.getStepZ();
            int z = rotated.getStepX() * face.getStepY() - rotated.getStepY() * face.getStepX();
            if (x != 0) {
                rotated = x > 0 ? Direction.EAST : Direction.WEST;
            } else if (y != 0) {
                rotated = y > 0 ? Direction.UP : Direction.DOWN;
            } else {
                rotated = z > 0 ? Direction.SOUTH : Direction.NORTH;
            }
        }
        return rotated;
    }

    static VoxelShape rotateShape(VoxelShape shape, Direction face, int turns) {
        if (turns == 0) {
            return shape;
        }
        Direction x = face.getAxis() == Direction.Axis.X ? Direction.EAST : turn(Direction.EAST, face, turns);
        Direction y = face.getAxis() == Direction.Axis.Y ? Direction.UP : turn(Direction.UP, face, turns);
        Direction z = face.getAxis() == Direction.Axis.Z ? Direction.SOUTH : turn(Direction.SOUTH, face, turns);
        VoxelShape rotated = Shapes.empty();
        for (AABB box : shape.toAabbs()) {
            double[] first = rotatePoint(box.minX, box.minY, box.minZ, x, y, z);
            double[] second = rotatePoint(box.maxX, box.maxY, box.maxZ, x, y, z);
            rotated = Shapes.or(rotated, Shapes.box(Math.min(first[0], second[0]), Math.min(first[1], second[1]),
                    Math.min(first[2], second[2]), Math.max(first[0], second[0]), Math.max(first[1], second[1]),
                    Math.max(first[2], second[2])));
        }
        return rotated;
    }

    private static double[] rotatePoint(double x, double y, double z, Direction localX, Direction localY, Direction localZ) {
        return new double[] {
                0.5 + (x - 0.5) * localX.getStepX() + (y - 0.5) * localY.getStepX() + (z - 0.5) * localZ.getStepX(),
                0.5 + (x - 0.5) * localX.getStepY() + (y - 0.5) * localY.getStepY() + (z - 0.5) * localZ.getStepY(),
                0.5 + (x - 0.5) * localX.getStepZ() + (y - 0.5) * localY.getStepZ() + (z - 0.5) * localZ.getStepZ()
        };
    }
}
