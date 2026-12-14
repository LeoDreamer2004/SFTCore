package org.leodreamer.sftcore.common.item.mekterminal.config;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class BuilderBaseConfig {

    protected final Map<String, Integer> values;
    private final String machine;
    private Runnable onChanged = () -> {};

    protected BuilderBaseConfig(MekTerminalData data, String machine) {
        this.values = new HashMap<>(data.settings(machine));
        this.machine = machine;
    }

    public void bind(ItemStack terminal) {
        onChanged = () -> MekTerminalData.saveConfig(terminal, machine, values);
    }

    protected void changed() {
        onChanged.run();
    }

    protected BoundedIntEntry entry(String key, int min, int max, int defaultValue) {
        return entry(key, () -> min, () -> max, defaultValue);
    }

    protected BoundedIntEntry entry(String key, IntSupplier min, IntSupplier max, int defaultValue) {
        return new BoundedIntEntry(values, key, min, max, defaultValue, this::changed);
    }
}
