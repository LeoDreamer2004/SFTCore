package org.leodreamer.sftcore.common.item.mekterminal.config;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class BoundedIntEntry {

    private final CompoundTag tag;
    private final String key;
    private final IntSupplier minFn;
    private final IntSupplier maxFn;
    private final int defaultValue;
    private final Runnable onChanged;

    public BoundedIntEntry(CompoundTag tag, String key, int min, int max, int defaultValue, Runnable onChanged) {
        this(tag, key, () -> min, () -> max, defaultValue, onChanged);
    }

    public BoundedIntEntry(
        CompoundTag tag,
        String key,
        IntSupplier minFn,
        IntSupplier maxFn,
        int defaultValue,
        Runnable onChanged
    ) {
        this.tag = tag;
        this.key = key;
        this.minFn = minFn;
        this.maxFn = maxFn;
        this.defaultValue = defaultValue;
        this.onChanged = onChanged;
        ensureDefault();
    }

    public int get() {
        return clamp(tag.getInt(key));
    }

    public void set(int value) {
        tag.putInt(key, clamp(value));
        onChanged.run();
    }

    private int clamp(int value) {
        return Math.max(minFn.getAsInt(), Math.min(maxFn.getAsInt(), value));
    }

    void ensureDefault() {
        if (!tag.contains(key)) {
            tag.putInt(key, defaultValue);
        }
    }
}
