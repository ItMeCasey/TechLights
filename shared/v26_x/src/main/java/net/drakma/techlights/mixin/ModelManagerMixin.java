package net.drakma.techlights.mixin;

import net.drakma.techlights.client.BarLooks;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Map;

@Mixin(ModelManager.class)
abstract class ModelManagerMixin {
    @ModifyVariable(method = "createBlockStateToModelDispatch", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static Map<BlockState, BlockStateModel> techlights$addBars(Map<BlockState, BlockStateModel> models, Map<BlockState, BlockStateModel> same, BlockStateModel missing) {
        return BarLooks.withBars(models, missing);
    }
}
