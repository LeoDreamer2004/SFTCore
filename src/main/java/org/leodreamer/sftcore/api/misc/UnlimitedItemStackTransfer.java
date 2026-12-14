package org.leodreamer.sftcore.api.misc;

import com.gregtechceu.gtceu.api.item.datacomponents.LargeItemContent;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class UnlimitedItemStackTransfer extends CustomItemStackHandler {

    private static final Codec<List<ItemStack>> CONTENTS = LargeItemContent.CODEC.xmap(
        content -> content.stored().copyWithCount((int) Math.min(content.amount(), Integer.MAX_VALUE)),
        stack -> stack.isEmpty() ? LargeItemContent.EMPTY : new LargeItemContent(stack, stack.getCount())
    ).listOf().optionalFieldOf("items", List.of()).codec();

    public UnlimitedItemStackTransfer(int size) {
        super(size);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        // Preserve ownership of the caller's stack even when the whole stack fits an empty slot.
        return super.insertItem(slot, !simulate && getStackInSlot(slot).isEmpty() ? stack.copy() : stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        var existing = getStackInSlot(slot);
        if (amount <= 0 || existing.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int count = Math.min(amount, Math.min(existing.getCount(), getSlotLimit(slot)));
        if (!simulate) {
            setStackInSlot(slot, existing.copyWithCount(existing.getCount() - count));
        }
        return existing.copyWithCount(count);
    }

    @Override
    public int getSlotLimit(int slot) {
        return Integer.MAX_VALUE;
    }

    @Override
    protected int getStackLimit(int slot, ItemStack stack) {
        return getSlotLimit(slot);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        var ops = provider.createSerializationContext(NbtOps.INSTANCE);
        return (CompoundTag) CONTENTS.encodeStart(ops, stacks).getOrThrow();
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        var ops = provider.createSerializationContext(NbtOps.INSTANCE);
        var items = CONTENTS.parse(ops, nbt).getOrThrow();
        for (int slot = 0; slot < stacks.size(); slot++) {
            var stack = slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
            if (!stack.isEmpty()) {
                stack.limitSize(getSlotLimit(slot));
            }
            stacks.set(slot, stack);
        }
        onLoad();
    }
}
