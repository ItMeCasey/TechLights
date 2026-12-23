package net.drakma.techlights.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * A much cheaper way to apply the LED bar's blockstate variants, used on Minecraft 1.21.1 and older.
 *
 * <p>The game runs each variant's test against every state of the block. The bar has 2808 variants and
 * 479,232 states, and even walking the states that often takes a long time. This works out each variant's
 * states directly, and the mixin hands those to the game in place of the filtered walk.</p>
 */
public final class BarVariantMatcher {
    private BarVariantMatcher() {
    }

    /** Returns null when the block is not the LED bar, so the game's own test is used. */
    public static Predicate<BlockState> matcher(StateDefinition<Block, BlockState> definition, String variant) {
        if (!(definition.getOwner() instanceof AbstractTechBarBlock)) {
            return null;
        }
        Map<String, String> fixed = new HashMap<>();
        for (String pair : variant.split(",")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                fixed.put(pair.substring(0, equals), pair.substring(equals + 1));
            }
        }
        List<BlockState> states = Collections.singletonList(definition.any());
        for (Property<?> property : definition.getProperties()) {
            states = expand(states, property, fixed.get(property.getName()));
        }
        return new Matches(states);
    }

    /** One variant's states. It still works as the game's test, should the mixin that reads them not apply. */
    public static final class Matches implements Predicate<BlockState> {
        private final List<BlockState> states;
        private Set<BlockState> lookup;

        private Matches(List<BlockState> states) {
            this.states = states;
        }

        public List<BlockState> states() {
            return states;
        }

        @Override
        public boolean test(BlockState state) {
            if (lookup == null) {
                lookup = Collections.newSetFromMap(new IdentityHashMap<>(states.size()));
                lookup.addAll(states);
            }
            return lookup.contains(state);
        }
    }

    private static <T extends Comparable<T>> List<BlockState> expand(List<BlockState> states, Property<T> property,
                                                                    String value) {
        Iterable<T> values = value == null
                ? property.getPossibleValues()
                : Collections.singletonList(property.getValue(value).orElseThrow(IllegalArgumentException::new));
        List<BlockState> expanded = new ArrayList<>();
        for (BlockState state : states) {
            for (T each : values) {
                expanded.add(state.setValue(property, each));
            }
        }
        return expanded;
    }
}
