package org.leodreamer.sftcore.integration.vanilla;

import net.minecraft.world.item.ItemStack;

import com.google.common.base.Supplier;
import org.jetbrains.annotations.Nullable;

/** One slot in one broadcast. Both vanilla sync paths share this lazy copy. */
public final class SlotSnapshot implements Supplier<ItemStack> {

    private final Supplier<ItemStack> copy;
    @Nullable
    private ItemStack snapshot;
    @Nullable
    private ItemStack matched;
    @Nullable
    private ItemStack current;

    public SlotSnapshot(Supplier<ItemStack> copy) {
        this.copy = copy;
    }

    public void recordMatch(ItemStack previous, ItemStack stack) {
        matched = previous;
        current = stack;
    }

    public boolean alreadyMatched(ItemStack previous, ItemStack stack) {
        // A forced slot change can run listeners even after a successful comparison.
        return snapshot == null && matched == previous && current == stack;
    }

    @Override
    public ItemStack get() {
        if (snapshot == null) {
            snapshot = copy.get();
        }
        return snapshot;
    }
}
