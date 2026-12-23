package net.drakma.techlights.mixin;

import com.google.common.collect.Table;
import net.drakma.techlights.block.BarStateTable;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Keeps the game from filling a table for each of the LED bar's states. See {@link BarStateTable}. */
// FerriteCore overwrites this method. Mixin only lets a higher priority inject into it.
@Mixin(value = StateHolder.class, priority = 1100)
public abstract class BarStateMixin<O, S> {
    @Shadow
    private Table<Property<?>, Comparable<?>, S> neighbours;

    @SuppressWarnings("unchecked")
    @Inject(method = "populateNeighbours", at = @At("HEAD"), cancellable = true)
    private void techlights$useBarStateTable(Map<Map<Property<?>, Comparable<?>>, S> states, CallbackInfo callback) {
        BarStateTable table = neighbours == null ? BarStateTable.forBar(this, states) : null;
        if (table != null) {
            neighbours = (Table<Property<?>, Comparable<?>, S>) (Table<?, ?, ?>) table;
            callback.cancel();
        }
    }
}
