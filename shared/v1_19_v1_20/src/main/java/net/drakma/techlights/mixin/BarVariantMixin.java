package net.drakma.techlights.mixin;

import net.drakma.techlights.block.BarVariantMatcher;
import net.minecraft.client.resources.model.ModelBakery;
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
@Mixin(ModelBakery.class)
public abstract class BarVariantMixin {
    // m_119273_ is the name Forge uses for this method at run time on these versions.
    @Inject(method = {"predicate", "m_119273_"}, at = @At("RETURN"), cancellable = true)
    private static void techlights$matchBarVariant(StateDefinition<Block, BlockState> definition, String variant,
                                                   CallbackInfoReturnable<Predicate<BlockState>> callback) {
        // RETURN rather than HEAD: the game has checked the variant by then and reports bad ones itself.
        Predicate<BlockState> matcher = BarVariantMatcher.matcher(definition, variant);
        if (matcher != null) {
            callback.setReturnValue(matcher);
        }
    }

    // The method that filters the states for one variant: Fabric (all versions), Forge's development names for
    // 1.19.2 and for 1.19.4 and 1.20.1, and the name Forge uses when the game runs.
    @Redirect(method = {"method_4731", "lambda$loadModel$23", "lambda$loadModel$20", "m_119279_"}, remap = false,
            at = @At(value = "INVOKE", remap = false,
                    target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;"))
    private static Stream<BlockState> techlights$onlyBarStates(Stream<BlockState> states,
                                                             Predicate<BlockState> predicate) {
        return predicate instanceof BarVariantMatcher.Matches matches
                ? matches.states().stream()
                : states.filter(predicate);
    }
}
