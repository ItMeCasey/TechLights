package net.drakma.techlights.client;

import net.drakma.techlights.block.AbstractTechBarBlock;
import net.drakma.techlights.block.AbstractTechLightBlock;
import net.drakma.techlights.block.LedEffectProperty;
import net.drakma.techlights.block.LightOrientation;
import net.drakma.techlights.platform.TechLightsRegistries;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.HashMap;
import java.util.Map;

/**
 * Everything an LED bar can look like. blockstates/tech_bar.json is read against these states, which exist only on the client
 * and belong to no block, the same way the game reads the models of item frames.
 */
public final class BarLooks {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(TechLightsRegistries.MOD_ID, "tech_bar");
    public static final StateDefinition<Block, BlockState> LOOKS = new StateDefinition.Builder<Block, BlockState>(Blocks.AIR)
            .add(AbstractTechLightBlock.ON, AbstractTechLightBlock.DIRECTION, LightOrientation.BAR_ROLL,
                    AbstractTechBarBlock.COLOR, AbstractTechBarBlock.EFFECT, AbstractTechBarBlock.REVERSE,
                    AbstractTechBarBlock.CONN_LEFT, AbstractTechBarBlock.CONN_RIGHT)
            .create(Block::defaultBlockState, BlockState::new);

    private BarLooks() {
    }

    /** What the bar looks like on its own, without a level. */
    private static BlockState plain(BlockState bar) {
        return LOOKS.any()
                .setValue(AbstractTechLightBlock.ON, bar.getValue(AbstractTechLightBlock.ON))
                .setValue(AbstractTechLightBlock.DIRECTION, bar.getValue(AbstractTechLightBlock.DIRECTION))
                .setValue(LightOrientation.BAR_ROLL, bar.getValue(LightOrientation.BAR_ROLL))
                .setValue(AbstractTechBarBlock.COLOR, bar.getValue(AbstractTechBarBlock.COLOR))
                .setValue(AbstractTechBarBlock.REVERSE, bar.getValue(AbstractTechBarBlock.REVERSE))
                .setValue(AbstractTechBarBlock.EFFECT, LedEffectProperty.SOLID)
                .setValue(AbstractTechBarBlock.CONN_LEFT, false)
                .setValue(AbstractTechBarBlock.CONN_RIGHT, false);
    }

    /** Runs on the threads that build chunk meshes. */
    static BlockState at(BlockState bar, BlockGetter level, BlockPos pos) {
        Direction left = AbstractTechBarBlock.getLeftDirection(bar);
        return plain(bar)
                .setValue(AbstractTechBarBlock.EFFECT, AbstractTechBarBlock.effect(bar, level.getBlockEntity(pos)))
                .setValue(AbstractTechBarBlock.CONN_LEFT, AbstractTechBarBlock.connects(bar, level.getBlockState(pos.relative(left))))
                .setValue(AbstractTechBarBlock.CONN_RIGHT,
                        AbstractTechBarBlock.connects(bar, level.getBlockState(pos.relative(left.getOpposite()))));
    }

    /** Gives the block's own states models that pick the look when they are drawn. */
    public static Map<BlockState, BlockStateModel> withBars(Map<BlockState, BlockStateModel> models, BlockStateModel missing) {
        Map<BlockState, BlockStateModel> looks = new HashMap<>();
        int flags = 0;
        for (BlockState look : LOOKS.getPossibleStates()) {
            BlockStateModel model = models.getOrDefault(look, missing);
            looks.put(look, model);
            flags |= model.materialFlags();
        }
        Map<BlockState, BlockStateModel> all = new HashMap<>(models);
        for (BlockState bar : TechLightsRegistries.TECH_BAR.get().getStateDefinition().getPossibleStates()) {
            all.put(bar, new BarModel(looks, looks.get(plain(bar)), flags));
        }
        return all;
    }
}
