package net.drakma.techlights.block;

import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.UnaryOperator;

/**
 * LED Light Bar block with connected end-caps and animated visual effects.
 */
public abstract class AbstractTechBarBlock extends AbstractTechLightBlock {
    public static final EnumProperty<TechLightColorProperty> COLOR = EnumProperty.create("color", TechLightColorProperty.class);
    public static final EnumProperty<LedEffectProperty> EFFECT = EnumProperty.create("effect", LedEffectProperty.class);
    public static final BooleanProperty CONN_LEFT = BooleanProperty.create("conn_left");
    public static final BooleanProperty CONN_RIGHT = BooleanProperty.create("conn_right");
    public static final BooleanProperty REVERSE = BooleanProperty.create("reverse");

    protected AbstractTechBarBlock(BlockBehaviour.Properties properties) {
        super(TechLightStyle.BAR, TechLightColor.WHITE, properties);
    }

    @Override
    protected BlockBehaviour.Properties initBlockId(BlockBehaviour.Properties properties, TechLightStyle style, TechLightColor color) {
        return VersionBridge.get().withBlockId(properties, "tech_bar");
    }

    @Override
    protected void registerDefaultBlockState() {
        BlockState state = this.stateDefinition.any()
                .setValue(ON, false)
                .setValue(DIRECTION, TechLightDirection.UP)
                .setValue(MAX_LUM, 15)
                .setValue(WATERLOGGED, false)
                .setValue(COLOR, TechLightColorProperty.WHITE)
                .setValue(REVERSE, false);
        this.registerDefaultState(withEffect(withConnections(state, false, false), LedEffectProperty.SOLID));
    }

    /** 26.x keeps the effect in the block entity and works the connections out when it draws; both are left alone there. */
    private static BlockState withConnections(BlockState state, boolean left, boolean right) {
        return state.hasProperty(CONN_LEFT) ? state.setValue(CONN_LEFT, left).setValue(CONN_RIGHT, right) : state;
    }

    public static BlockState withEffect(BlockState state, LedEffectProperty effect) {
        return state.hasProperty(EFFECT) ? state.setValue(EFFECT, effect) : state;
    }

    public static LedEffectProperty effect(BlockState state, BlockEntity blockEntity) {
        if (state.hasProperty(EFFECT)) {
            return state.getValue(EFFECT);
        }
        return blockEntity instanceof AbstractTechLightBlockEntity light ? light.getEffect() : LedEffectProperty.SOLID;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLOR, REVERSE);
        addLookProperties(builder);
    }

    /** Only for drawing. Together they make 24 times as many states. */
    protected void addLookProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EFFECT, CONN_LEFT, CONN_RIGHT);
    }

    @Override
    protected IntegerProperty rotationProperty() {
        return LightOrientation.BAR_ROLL;
    }

    public static Direction getLeftDirection(BlockState state) {
        return leftDirection(state.getValue(DIRECTION), LightOrientation.roll(state));
    }

    public static Direction leftDirection(TechLightDirection dir, int roll) {
        Direction left = switch (dir) {
            case UP, DOWN, NORTH -> Direction.WEST;
            case SOUTH -> Direction.EAST;
            case EAST -> Direction.NORTH;
            case WEST -> Direction.SOUTH;
        };
        return LightOrientation.turn(left, dir.toMcDirection(), roll);
    }

    public static boolean connects(BlockState state, BlockState neighbor) {
        return neighbor.getBlock() instanceof AbstractTechBarBlock
                && neighbor.getValue(DIRECTION) == state.getValue(DIRECTION)
                && getLeftDirection(neighbor).getAxis() == getLeftDirection(state).getAxis();
    }

    public static BlockState withUpdatedConnections(LevelReader level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof AbstractTechBarBlock) || !state.hasProperty(CONN_LEFT)) {
            return state;
        }
        Direction left = getLeftDirection(state);
        return withConnections(state, connects(state, level.getBlockState(pos.relative(left))),
                connects(state, level.getBlockState(pos.relative(left.getOpposite()))));
    }

    /** A bar's left end can become its right end when the bar is moved, so the end caps swap with it. */
    static BlockState withMovedConnections(BlockState before, BlockState after, UnaryOperator<Direction> map) {
        if (!after.hasProperty(CONN_LEFT) || getLeftDirection(after) == map.apply(getLeftDirection(before))) {
            return after;
        }
        return after.setValue(CONN_LEFT, before.getValue(CONN_RIGHT)).setValue(CONN_RIGHT, before.getValue(CONN_LEFT));
    }

    @Override
    protected InteractionResult handleUse(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        ItemStack held = player.getMainHandItem();
        if (held.getItem() == TechLightsRegistries.SCREWDRIVER.get()
                || held.getItem() == TechLightsRegistries.STRIP_REMOTE.get()) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                LedEffectProperty next = effect(state, blockEntity).next();
                if (state.hasProperty(EFFECT)) {
                    level.setBlock(pos, withEffect(state, next), 3);
                } else if (blockEntity instanceof AbstractTechLightBlockEntity light) {
                    light.applyEffect(next);
                }
                TechLightHelper.sendActionBar(player, "§7Effect: §b" + next.displayName());
            }
            return InteractionResult.SUCCESS;
        }
        return super.handleUse(state, level, pos, player, hit);
    }
}
