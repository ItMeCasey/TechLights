package net.drakma.techlights.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

import java.util.List;
import java.util.Map;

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

    private static final ModelProperty<BlockState> LOOK = new ModelProperty<>();

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return data.derive().with(LOOK, BarLooks.at(state, level, pos)).build();
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts, ModelData data) {
        BlockState look = data.get(LOOK);
        (look == null ? plain : looks.get(look)).collectParts(random, parts);
    }
}
