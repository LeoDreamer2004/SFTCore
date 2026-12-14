package org.leodreamer.sftcore.common.item.mekterminal.config;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.util.Map;
import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class BoundedIntEntry {

    private final Map<String, Integer> values;
    private final String key;
    private final IntSupplier min;
    private final IntSupplier max;
    private final int defaultValue;
    private final Runnable onChanged;

    BoundedIntEntry(
        Map<String, Integer> values,
        String key,
        IntSupplier min,
        IntSupplier max,
        int defaultValue,
        Runnable onChanged
    ) {
        this.values = values;
        this.key = key;
        this.min = min;
        this.max = max;
        this.defaultValue = defaultValue;
        this.onChanged = onChanged;
    }

    public int get() {
        return clamp(values.getOrDefault(key, defaultValue));
    }

    public void set(int value) {
        values.put(key, clamp(value));
        onChanged.run();
    }

    private int clamp(int value) {
        return Math.clamp(value, min.getAsInt(), max.getAsInt());
    }
}
