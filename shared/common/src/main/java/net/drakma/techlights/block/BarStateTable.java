package net.drakma.techlights.block;

import com.google.common.collect.ArrayTable;
import com.google.common.collect.ForwardingTable;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What an LED bar state turns into when one property changes, worked out on demand. Used on Minecraft 1.21.1
 * and older.
 *
 * <p>There the game gives every state a table of all the states it can change into. The bar has 479,232
 * states, so filling those tables takes most of the loading time and a lot of memory. The states come in a
 * regular order, though, so the position of the wanted one follows from the position of this one.</p>
 */
public final class BarStateTable extends ForwardingTable<Property<?>, Comparable<?>, Object> {
    /** FerriteCore replaces these tables itself, and expects to find its own. */
    private static final boolean REPLACED_BY_FERRITECORE = replacedByFerriteCore();

    private static WeakReference<Map<?, ?>> lastSource = new WeakReference<>(null);
    private static Layout lastLayout;

    private final Layout layout;
    private final int index;
    private Table<Property<?>, Comparable<?>, Object> full;

    private BarStateTable(Layout layout, int index) {
        this.layout = layout;
        this.index = index;
    }

    /** Returns null when the game should fill the state's table itself. */
    public static BarStateTable forBar(Object holder, Map<?, ?> states) {
        return !REPLACED_BY_FERRITECORE && holder instanceof BlockState state
                && state.getBlock() instanceof AbstractTechBarBlock ? create(state, states) : null;
    }

    static BarStateTable create(StateHolder<?, ?> state, Map<?, ?> states) {
        Layout layout = layout(state, states);
        return layout == null ? null : new BarStateTable(layout, layout.indexOf(state));
    }

    /** The states of one block share a layout. They all arrive with the same map, one after the other. */
    private static synchronized Layout layout(StateHolder<?, ?> state, Map<?, ?> states) {
        if (lastSource.get() != states) {
            Layout layout = new Layout(state, states.values().toArray());
            lastLayout = layout.isRegular() ? layout : null;
            lastSource = new WeakReference<>(states);
        }
        return lastLayout;
    }

    private static boolean replacedByFerriteCore() {
        for (Class<?> type : StateHolder.class.getInterfaces()) {
            if (type.getName().startsWith("malte0811.ferritecore.")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Object get(Object property, Object value) {
        return layout.neighbour(index, property, value);
    }

    /** The game only calls {@link #get}. Anything else gets the table the game would have made. */
    @Override
    protected Table<Property<?>, Comparable<?>, Object> delegate() {
        if (full == null) {
            Table<Property<?>, Comparable<?>, Object> table = HashBasedTable.create();
            for (Property<?> property : layout.properties) {
                for (Comparable<?> value : property.getPossibleValues()) {
                    Object neighbour = get(property, value);
                    if (neighbour != layout.states[index]) {
                        table.put(property, value, neighbour);
                    }
                }
            }
            full = ArrayTable.create(table);
        }
        return full;
    }

    private static final class Layout {
        private final Object[] states;
        private final Property<?>[] properties;
        private final List<Map<Object, Integer>> positions = new ArrayList<>();
        private final int[] strides;
        private final int size;

        private Layout(StateHolder<?, ?> state, Object[] states) {
            this.states = states;
            this.properties = state.getProperties().toArray(new Property<?>[0]);
            this.strides = new int[properties.length];
            for (Property<?> property : properties) {
                Map<Object, Integer> places = new HashMap<>();
                for (Comparable<?> value : property.getPossibleValues()) {
                    places.put(value, places.size());
                }
                positions.add(places);
            }
            // The last property changes fastest.
            int stride = 1;
            for (int i = properties.length - 1; i >= 0; i--) {
                strides[i] = stride;
                stride *= positions.get(i).size();
            }
            this.size = stride;
        }

        private boolean isRegular() {
            if (states.length != size) {
                return false;
            }
            for (int i = 0; i < states.length; i++) {
                if (!(states[i] instanceof StateHolder<?, ?> state) || indexOf(state) != i) {
                    return false;
                }
            }
            return true;
        }

        private int indexOf(StateHolder<?, ?> state) {
            int index = 0;
            for (int i = 0; i < properties.length; i++) {
                index += positions.get(i).get(state.getValue(properties[i])) * strides[i];
            }
            return index;
        }

        private Object neighbour(int index, Object property, Object value) {
            for (int i = 0; i < properties.length; i++) {
                if (properties[i] == property || properties[i].equals(property)) {
                    Map<Object, Integer> places = positions.get(i);
                    Integer wanted = places.get(value);
                    if (wanted == null) {
                        return null;
                    }
                    int current = index / strides[i] % places.size();
                    return states[index + (wanted - current) * strides[i]];
                }
            }
            return null;
        }
    }
}
