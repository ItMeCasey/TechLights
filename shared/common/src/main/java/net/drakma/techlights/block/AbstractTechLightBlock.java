package net.drakma.techlights.block;

import net.drakma.techlights.block.entity.AbstractSwitchBlockEntity;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightColor;
import net.drakma.techlights.core.TechLightStyle;
import net.drakma.techlights.platform.PlatformBridge;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Shared implementation for all 13 colored Tech Light blocks.
 * Version-specific subclasses implement neighborChanged / updateShape / removal hooks.
 */
public abstract class AbstractTechLightBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty ON = BooleanProperty.create("on");
    public static final EnumProperty<TechLightDirection> DIRECTION = EnumProperty.create("direction", TechLightDirection.class);
    public static final IntegerProperty MAX_LUM = IntegerProperty.create("max_lum", 0, 15);

    private static BiFunction<BlockPos, BlockState, BlockEntity> blockEntityFactory;
    private static final Map<TechLightStyle, Map<TechLightDirection, VoxelShape>> STYLE_SHAPES = buildAllStyleShapes();

    private static final Map<TechLightStyle, Map<TechLightDirection, List<VoxelShape>>> ORIENTED_SHAPES =
            buildOrientedShapes();

    private final TechLightStyle style;
    private final TechLightColor color;

    protected AbstractTechLightBlock(TechLightColor color, BlockBehaviour.Properties properties) {
        this(TechLightStyle.COMPACT, color, properties);
    }

    protected AbstractTechLightBlock(TechLightStyle style, TechLightColor color, BlockBehaviour.Properties properties) {
        super(VersionBridge.get().withNoCollision(
                PlatformBridge.get().applyTechLightSound(
                        initBlockIdStatic(properties, style, color)))
                .strength(1f, 10f)
                .lightLevel(state -> state.getValue(ON) ? state.getValue(MAX_LUM) : 0)
                .isRedstoneConductor((bs, br, bp) -> false));
        this.style = style;
        this.color = color;
        registerDefaultBlockState();
        registerDefaultState(defaultBlockState().setValue(rotationProperty(), 0));
    }

    private static BlockBehaviour.Properties initBlockIdStatic(BlockBehaviour.Properties properties, TechLightStyle style, TechLightColor color) {
        String id = style == TechLightStyle.BAR ? "tech_bar" : style.blockId(color);
        return VersionBridge.get().withBlockId(properties, id);
    }

    protected BlockBehaviour.Properties initBlockId(BlockBehaviour.Properties properties, TechLightStyle style, TechLightColor color) {
        return VersionBridge.get().withBlockId(properties, style.blockId(color));
    }

    protected void registerDefaultBlockState() {
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ON, false)
                .setValue(DIRECTION, TechLightDirection.UP)
                .setValue(MAX_LUM, 15)
                .setValue(WATERLOGGED, false));
    }

    public static void setBlockEntityFactory(BiFunction<BlockPos, BlockState, BlockEntity> factory) {
        blockEntityFactory = factory;
    }

    public TechLightStyle getStyle() {
        return style;
    }

    public TechLightColor getColor() {
        return color;
    }

    private static Map<TechLightStyle, Map<TechLightDirection, VoxelShape>> buildAllStyleShapes() {
        Map<TechLightStyle, Map<TechLightDirection, VoxelShape>> all = new EnumMap<>(TechLightStyle.class);

        all.put(TechLightStyle.COMPACT, buildDirectionalShapes(6, 0, 6, 10, 1.5, 10));

        all.put(TechLightStyle.BAR, buildDirectionalShapes(0, 0, 6.8, 16, 2, 9.2));
        all.put(TechLightStyle.BULKHEAD, buildDirectionalShapes(4, 0, 4, 12, 3.2, 12));
        all.put(TechLightStyle.PANEL, buildDirectionalShapes(0, 0, 0, 16, 1.1, 16));
        all.put(TechLightStyle.PENDANT, buildDirectionalShapes(1, 0, 6, 15, 9.5, 10));
        all.put(TechLightStyle.FLOODLIGHT, buildDirectionalShapes(5, 0, 5, 11, 6.5, 10.6));
        all.put(TechLightStyle.CORNER, buildDirectionalShapes(0, 0, 0, 16, 3, 3));
        all.put(TechLightStyle.BEACON, buildDirectionalShapes(5, 0, 5, 11, 4.6, 11));
        return all;
    }

    private static Map<TechLightDirection, VoxelShape> buildDirectionalShapes(double x1, double y1, double z1, double x2, double y2, double z2) {
        Map<TechLightDirection, VoxelShape> map = new EnumMap<>(TechLightDirection.class);
        map.put(TechLightDirection.UP, box(x1, y1, z1, x2, y2, z2));
        map.put(TechLightDirection.DOWN, box(x1, 16 - y2, 16 - z2, x2, 16 - y1, 16 - z1));
        map.put(TechLightDirection.NORTH, box(x1, z1, 16 - y2, x2, z2, 16 - y1));
        map.put(TechLightDirection.SOUTH, box(x1, z1, y1, x2, z2, y2));
        map.put(TechLightDirection.EAST, box(y1, z1, x1, y2, z2, x2));
        map.put(TechLightDirection.WEST, box(16 - y2, z1, x1, 16 - y1, z2, x2));
        return map;
    }

    private static Map<TechLightStyle, Map<TechLightDirection, List<VoxelShape>>> buildOrientedShapes() {
        Map<TechLightStyle, Map<TechLightDirection, List<VoxelShape>>> styles = new EnumMap<>(TechLightStyle.class);
        STYLE_SHAPES.forEach((style, directions) -> {
            Map<TechLightDirection, List<VoxelShape>> rotations = new EnumMap<>(TechLightDirection.class);
            directions.forEach((direction, shape) -> {
                Direction face = direction.toMcDirection();
                rotations.put(direction, List.of(shape, LightOrientation.rotateShape(shape, face, 1),
                        LightOrientation.rotateShape(shape, face, 2), LightOrientation.rotateShape(shape, face, 3)));
            });
            styles.put(style, rotations);
        });
        return styles;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return ORIENTED_SHAPES.get(style).get(state.getValue(DIRECTION)).get(LightOrientation.roll(state));
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ON, DIRECTION, MAX_LUM, WATERLOGGED, rotationProperty());
    }

    protected IntegerProperty rotationProperty() {
        return LightOrientation.ROLL;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation rotation) {
        return LightOrientation.transform(state, rotation::rotate);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return LightOrientation.transform(state, mirror::mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        boolean waterlogged = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return state.setValue(ON, false)
                .setValue(DIRECTION, TechLightDirection.UP)
                .setValue(MAX_LUM, 15)
                .setValue(WATERLOGGED, waterlogged);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? VersionBridge.get().getWaterSourceState() : super.getFluidState(state);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return blockEntityFactory != null ? blockEntityFactory.apply(pos, state) : null;
    }

    protected void handleNeighborChanged(BlockState state, Level level, BlockPos pos) {
        if (!level.isClientSide()) {
            boolean powered = level.getBestNeighborSignal(pos) > 0;
            if (level.getBlockEntity(pos) instanceof AbstractTechLightBlockEntity lightBe) {
                if (powered != lightBe.isWasPowered()) {
                    lightBe.setWasPowered(powered);
                    if (state.getValue(ON) != powered) {
                        level.setBlock(pos, state.setValue(ON, powered), 3);
                        state = level.getBlockState(pos);
                    }
                }
            }
            TechLightHelper.checkSupportBehind(level, pos, state);
        }
    }

    protected InteractionResult handleUse(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        ItemStack held = player.getMainHandItem();
        if (held.getItem() == TechLightsRegistries.SCREWDRIVER.get()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(ON, !state.getValue(ON)), 3);
        }
        return InteractionResult.SUCCESS;
    }

    public static void linkOrUnlink(Level level, BlockPos pos, Player player, ItemStack screwdriver) {
        if (level.isClientSide()) {
            return;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof AbstractTechLightBlockEntity lightBe)) {
            return;
        }
        String heldSwitchId = VersionBridge.get().getCustomString(screwdriver, AbstractSwitchBlockEntity.TAG_SWITCH_ID);
        if (heldSwitchId.isEmpty()) {
            TechLightHelper.sendActionBar(player, "§eRight Click a Switch first to select it");
            return;
        }
        String heldSwitchPosStr = VersionBridge.get().getCustomString(screwdriver, AbstractSwitchBlockEntity.TAG_SWITCH_POS);
        AbstractSwitchBlockEntity switchBe = null;
        if (!heldSwitchPosStr.isEmpty()) {
            try {
                BlockPos switchPos = BlockPos.of(Long.parseLong(heldSwitchPosStr));
                if (level.isLoaded(switchPos) && level.getBlockEntity(switchPos) instanceof AbstractSwitchBlockEntity found
                        && heldSwitchId.equals(found.getSwitchId())) {
                    switchBe = found;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (lightBe.getSwitchId().equals(heldSwitchId)) {
            lightBe.setSwitchId("");
            if (switchBe != null) {
                switchBe.removeLinkedLight(pos);
            }
            TechLightHelper.sendActionBar(player, "§cUnlinked from switch");
        } else {
            lightBe.setSwitchId(heldSwitchId);
            if (switchBe != null) {
                switchBe.addLinkedLight(pos);
            }
            TechLightHelper.sendActionBar(player, "§aLinked to switch");
        }
    }
}
