package org.leodreamer.sftcore.integration.ftbultimine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.objects.Object2LongOpenCustomHashMap;
import org.jetbrains.annotations.Nullable;

public final class MiningBatch {

    private static final ThreadLocal<MiningBatch> ACTIVE = new ThreadLocal<>();

    private final Object2LongOpenCustomHashMap<ItemStack> drops = new Object2LongOpenCustomHashMap<>(
        ItemStackLinkedSet.TYPE_AND_TAG
    );
    private int effects;

    private MiningBatch() {}

    public static void begin() {
        ACTIVE.set(new MiningBatch());
    }

    @Nullable
    public static MiningBatch current() {
        return ACTIVE.get();
    }

    @Nullable
    public static MiningBatch end() {
        var batch = ACTIVE.get();
        ACTIVE.remove();
        return batch;
    }

    public boolean showEffect() {
        int index = effects++;
        return index < 64 && index % 8 == 0;
    }

    public void collect(ItemStack stack) {
        long count = drops.getLong(stack);
        // Only the first stack of each type needs a stable copy as the map key.
        if (count == 0) {
            drops.put(stack.copyWithCount(1), stack.getCount());
        } else {
            drops.addTo(stack, stack.getCount());
        }
    }

    public void drop(ServerLevel level, BlockPos pos) {
        for (var entry : drops.object2LongEntrySet()) {
            var stack = entry.getKey();
            long remaining = entry.getLongValue();
            while (remaining > 0) {
                int count = (int) Math.min(stack.getMaxStackSize(), remaining);
                Block.popResource(level, pos, stack.copyWithCount(count));
                remaining -= count;
            }
        }
    }
}
