package net.drakma.techlights.client;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** An LED bar's model: looks at the block entity and the neighbors, then draws the model of that look. */
final class BarModel implements BlockStateModel {
    private final Map<BlockState, BlockStateModel> looks;
    private final BlockStateModel plain;
    private final int flags;

    BarModel(Map<BlockState, BlockStateModel> looks, BlockStateModel plain, int flags) {
        this.looks = looks;
        this.plain = plain;
        this.flags = flags;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        plain.collectParts(random, parts);
    }

    @Override
    public Material.Baked particleMaterial() {
        return plain.particleMaterial();
    }

    /** Of all looks together, because this is asked without a position. */
    @Override
    public int materialFlags() {
        return flags;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
                          Predicate<Direction> cullTest) {
        looks.get(BarLooks.at(state, level, pos)).emitQuads(emitter, level, pos, state, random, cullTest);
    }
}
