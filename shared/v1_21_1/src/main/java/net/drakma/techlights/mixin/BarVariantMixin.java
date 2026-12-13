package net.drakma.techlights.mixin;

import net.drakma.techlights.block.BarVariantMatcher;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;
import java.util.stream.Stream;

/** Speeds up loading the LED bar's blockstate. See {@link BarVariantMatcher}. */
@Mixin(BlockStateModelLoader.class)
public abstract class BarVariantMixin {
    @Inject(method = "predicate", at = @At("RETURN"), cancellable = true)
    private static void techlights$matchBarVariant(StateDefinition<Block, BlockState> definition, String variant,
                                                   CallbackInfoReturnable<Predicate<BlockState>> callback) {
        // RETURN rather than HEAD: the game has checked the variant by then and reports bad ones itself.
        Predicate<BlockState> matcher = BarVariantMatcher.matcher(definition, variant);
        if (matcher != null) {
            callback.setReturnValue(matcher);
        }
    }

    // The method that filters the states for one variant, as Fabric and then Forge and NeoForge name it.
    @Redirect(method = {"method_61064", "lambda$loadBlockStateDefinitions$8"}, remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;"))
    private Stream<BlockState> techlights$onlyBarStates(Stream<BlockState> states,
                                                             Predicate<BlockState> predicate) {
        return predicate instanceof BarVariantMatcher.Matches matches
                ? matches.states().stream()
                : states.filter(predicate);
    }
}
