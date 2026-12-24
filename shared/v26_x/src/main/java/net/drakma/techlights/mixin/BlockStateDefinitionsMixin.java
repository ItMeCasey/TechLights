package net.drakma.techlights.mixin;

import net.drakma.techlights.client.BarLooks;
import net.minecraft.client.resources.model.BlockStateDefinitions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

@Mixin(BlockStateDefinitions.class)
abstract class BlockStateDefinitionsMixin {
    @Inject(method = "definitionLocationToBlockStateMapper", at = @At("RETURN"), cancellable = true)
    private static void techlights$readBarAsLooks(CallbackInfoReturnable<Function<Identifier, StateDefinition<Block, BlockState>>> cir) {
        Function<Identifier, StateDefinition<Block, BlockState>> definitions = cir.getReturnValue();
        cir.setReturnValue(id -> BarLooks.ID.equals(id) ? BarLooks.LOOKS : definitions.apply(id));
    }
}
