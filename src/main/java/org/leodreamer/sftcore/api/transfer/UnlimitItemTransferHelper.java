package org.leodreamer.sftcore.api.transfer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class UnlimitItemTransferHelper {

    private UnlimitItemTransferHelper() {}

    public static void exportToTarget(
        IItemHandler source, int maxAmount, Predicate<ItemStack> predicate, Level level, BlockPos pos, Direction side
    ) {
        var target = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        if (target == null || maxAmount <= 0) {
            return;
        }
        for (int slot = 0; slot < source.getSlots(); slot++) {
            while (maxAmount > 0) {
                var stack = source.extractItem(slot, Integer.MAX_VALUE, true);
                if (stack.isEmpty() || !predicate.test(stack)) {
                    break;
                }
                var remainder = insertItem(target, stack, true);
                int amount = Math.min(maxAmount, stack.getCount() - remainder.getCount());
                if (amount <= 0) {
                    break;
                }
                stack = source.extractItem(slot, amount, false);
                insertItem(target, stack, false);
                maxAmount -= amount;
            }
            if (maxAmount <= 0) {
                return;
            }
        }
    }

    public static ItemStack insertItem(@Nullable IItemHandler handler, ItemStack stack, boolean simulate) {
        if (handler == null || stack.isEmpty()) {
            return stack;
        }
        var empty = new IntArrayList();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            var current = handler.getStackInSlot(slot);
            if (current.isEmpty()) {
                empty.add(slot);
            } else if (stack.isStackable() && ItemStack.isSameItemSameComponents(stack, current)) {
                stack = handler.insertItem(slot, stack, simulate);
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }
        for (var iterator = empty.intIterator(); iterator.hasNext();) {
            stack = handler.insertItem(iterator.nextInt(), stack, simulate);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return stack;
    }
}
