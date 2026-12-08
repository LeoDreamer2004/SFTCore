package org.leodreamer.sftcore.integration.worldedit;

import com.google.common.collect.ForwardingTable;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;

/** A shared mixed-radix index for a complete Cartesian product of property values. */
public final class PropertyStateIndex<P, S> {

    private final List<P> properties;
    private final List<List<?>> choices;
    private final int[] strides;
    private final Object[] states;

    private PropertyStateIndex(List<P> properties, List<List<?>> choices, int[] strides, int stateCount) {
        this.properties = properties;
        this.choices = choices;
        this.strides = strides;
        this.states = new Object[stateCount];
    }

    public static <P, S> @Nullable PropertyStateIndex<P, S> create(
        List<P> properties, List<List<?>> choices, Map<Map<P, Object>, S> states
    ) {
        var strides = new int[properties.size()];
        long product = 1;
        for (int i = 0; i < properties.size(); i++) {
            strides[i] = (int) product;
            product *= choices.get(i).size();
            if (product > states.size() || product == 0) {
                return null;
            }
        }
        if (product != states.size()) {
            return null;
        }

        var index = new PropertyStateIndex<P, S>(properties, choices, strides, states.size());
        for (var entry : states.entrySet()) {
            int ordinal = index.ordinal(entry.getKey());
            if (ordinal < 0 || index.states[ordinal] != null || entry.getValue() == null) {
                return null;
            }
            index.states[ordinal] = entry.getValue();
        }
        return index;
    }

    private int ordinal(Map<P, Object> values) {
        int ordinal = 0;
        for (int i = 0; i < properties.size(); i++) {
            int choice = choices.get(i).indexOf(values.get(properties.get(i)));
            if (choice < 0) {
                return -1;
            }
            ordinal += choice * strides[i];
        }
        return ordinal;
    }

    public Table<P, Object, S> transitions(Map<P, Object> values) {
        return new TransitionTable(values, ordinal(values));
    }

    @SuppressWarnings("unchecked")
    private Table<P, Object, S> materialize(Map<P, Object> values, int ordinal) {
        var table = ImmutableTable.<P, Object, S>builder();
        for (int i = 0; i < properties.size(); i++) {
            var property = properties.get(i);
            var current = values.get(property);
            var alternatives = choices.get(i);
            int currentIndex = alternatives.indexOf(current);
            for (int replacement = 0; replacement < alternatives.size(); replacement++) {
                var value = alternatives.get(replacement);
                // Match WorldEdit's identity check, including equal but nonidentical values.
                if (value != current) {
                    int target = ordinal + (replacement - currentIndex) * strides[i];
                    table.put(property, value, (S) states[target]);
                }
            }
        }
        return table.build();
    }

    private final class TransitionTable extends ForwardingTable<P, Object, S> {

        private final Map<P, Object> values;
        private final int ordinal;
        private volatile @Nullable Table<P, Object, S> materialized;

        private TransitionTable(Map<P, Object> values, int ordinal) {
            this.values = values;
            this.ordinal = ordinal;
        }

        @Override
        @SuppressWarnings("unchecked")
        public @Nullable S get(@Nullable Object property, @Nullable Object value) {
            if (property == null || value == null) {
                return null;
            }
            int row = properties.indexOf(property);
            if (row < 0) {
                return null;
            }
            var alternatives = choices.get(row);
            int replacement = alternatives.indexOf(value);
            if (replacement < 0 || alternatives.get(replacement) == values.get(properties.get(row))) {
                return null;
            }
            int current = ordinal / strides[row] % alternatives.size();
            return (S) states[ordinal + (replacement - current) * strides[row]];
        }

        @Override
        @NonNull
        protected Table<P, Object, S> delegate() {
            var result = materialized;
            if (result == null) {
                // WorldEdit only uses get(); preserve immutable table views for other callers.
                materialized = result = materialize(values, ordinal);
            }
            return result;
        }
    }
}
