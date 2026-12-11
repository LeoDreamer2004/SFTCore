package org.leodreamer.sftcore.common.item.mekterminal.config;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class BuilderBaseConfig {

    protected final CompoundTag tag;
    private final String subTagKey;
    private Runnable onChanged = () -> {};

    protected BuilderBaseConfig(CompoundTag terminalTag, String subTagKey) {
        this.tag = terminalTag.getCompound(subTagKey);
        terminalTag.put(subTagKey, this.tag);
        this.subTagKey = subTagKey;
    }

    public void bind(ItemStack terminal) {
        onChanged = () -> MekTerminalData.saveConfig(terminal, subTagKey, tag);
    }

    protected void changed() {
        onChanged.run();
    }

    protected BoundedIntEntry entry(String key, int min, int max, int defaultValue) {
        return new BoundedIntEntry(tag, key, min, max, defaultValue, this::changed);
    }

    protected BoundedIntEntry entry(String key, IntSupplier min, IntSupplier max, int defaultValue) {
        return new BoundedIntEntry(tag, key, min, max, defaultValue, this::changed);
    }
}
