package net.drakma.techlights.block;

import net.drakma.techlights.block.entity.AbstractSwitchBlockEntity;
import net.drakma.techlights.block.entity.AbstractTechLightBlockEntity;
import net.drakma.techlights.core.TechLightsConfig;
import net.drakma.techlights.platform.PlatformBridge;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.drakma.techlights.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Shared implementation for the Tech Switch block.
 */
public abstract class AbstractSwitchBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty ON = BooleanProperty.create("on");
    public static final EnumProperty<TechLightDirection> DIRECTION = EnumProperty.create("direction", TechLightDirection.class);

    private static BiFunction<BlockPos, BlockState, BlockEntity> blockEntityFactory;
    private static final Map<TechLightDirection, VoxelShape> SHAPES = buildShapes();

    protected AbstractSwitchBlock(BlockBehaviour.Properties properties) {
        super(VersionBridge.get().withNoCollision(
                PlatformBridge.get().applyTechLightSound(
                        VersionBridge.get().withBlockId(properties, "switch_block")))
                .strength(1f, 10f)
                .isRedstoneConductor((bs, br, bp) -> false));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ON, true)
                .setValue(DIRECTION, TechLightDirection.UP)
                .setValue(WATERLOGGED, false));
    }

    public static void setBlockEntityFactory(BiFunction<BlockPos, BlockState, BlockEntity> factory) {
        blockEntityFactory = factory;
    }

    private static Map<TechLightDirection, VoxelShape> buildShapes() {
        Map<TechLightDirection, VoxelShape> map = new EnumMap<>(TechLightDirection.class);
        map.put(TechLightDirection.UP, box(5, 0, 4, 11, 1.5, 12));
        map.put(TechLightDirection.DOWN, box(5, 14.5, 4, 11, 16, 12));
        map.put(TechLightDirection.NORTH, box(5, 4, 14.5, 11, 12, 16));
        map.put(TechLightDirection.EAST, box(0, 4, 5, 1.5, 12, 11));
        map.put(TechLightDirection.SOUTH, box(5, 4, 0, 11, 12, 1.5));
        map.put(TechLightDirection.WEST, box(14.5, 4, 5, 16, 12, 11));
        return map;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPES.getOrDefault(state.getValue(DIRECTION), Shapes.empty());
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ON, DIRECTION, WATERLOGGED);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(DIRECTION, TechLightDirection.fromMcDirection(
                rotation.rotate(state.getValue(DIRECTION).toMcDirection())));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(DIRECTION, TechLightDirection.fromMcDirection(
                mirror.mirror(state.getValue(DIRECTION).toMcDirection())));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        boolean waterlogged = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return state.setValue(ON, true)
                .setValue(DIRECTION, TechLightDirection.UP)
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
            TechLightHelper.checkSupportBehind(level, pos, state);
        }
    }

    protected InteractionResult handleUse(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().getItem() == TechLightsRegistries.SCREWDRIVER.get()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        boolean newOn = !state.getValue(ON);
        level.setBlock(pos, state.setValue(ON, newOn), 3);
        VersionBridge.get().playSound(level, pos, newOn
                ? TechLightsRegistries.SOUND_SWITCH_ON.get()
                : TechLightsRegistries.SOUND_SWITCH_OFF.get());

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof AbstractSwitchBlockEntity switchBe) {
            String switchId = switchBe.getSwitchId();
            if (!switchId.isEmpty() && !switchBe.getLinkedLights().isEmpty()) {
                double radius = TechLightsConfig.get().getSwitchRadius();
                TagKey<Block> lightsTag = TechLightHelper.TECHLIGHTS_TAG;
                List<BlockPos> valid = new ArrayList<>();
                boolean pruned = false;
                for (BlockPos targetPos : switchBe.getLinkedLights()) {
                    if (!level.isLoaded(targetPos)) {
                        valid.add(targetPos);
                        continue;
                    }
                    BlockState targetState = level.getBlockState(targetPos);
                    if (targetState.is(lightsTag)
                            && level.getBlockEntity(targetPos) instanceof AbstractTechLightBlockEntity lightBe
                            && switchId.equals(lightBe.getSwitchId())) {
                        valid.add(targetPos);
                        if (pos.closerThan(targetPos, radius)) {
                            for (BlockPos barPos : TechLightHelper.collectConnectedBars(level, targetPos, targetState)) {
                                BlockState bs = level.getBlockState(barPos);
                                if (bs.hasProperty(AbstractTechLightBlock.ON)) {
                                    level.setBlock(barPos, bs.setValue(AbstractTechLightBlock.ON, newOn), 3);
                                }
                            }
                        }
                    } else {
                        pruned = true;
                    }
                }
                if (pruned) {
                    switchBe.replaceLinkedLights(valid);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    public static void copySwitchIdToScrewdriver(Level level, BlockPos pos, Player player, ItemStack screwdriver) {
        if (level.isClientSide()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof AbstractSwitchBlockEntity switchBe) {
            VersionBridge.get().setCustomString(screwdriver, AbstractSwitchBlockEntity.TAG_SWITCH_ID, switchBe.getSwitchId());
            VersionBridge.get().setCustomString(screwdriver, AbstractSwitchBlockEntity.TAG_SWITCH_POS, Long.toString(pos.asLong()));
            TechLightHelper.sendActionBar(player, "§aSwitch selected — Right Click lights to link");
        }
    }
}
