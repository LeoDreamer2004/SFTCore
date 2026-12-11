package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import appeng.api.stacks.AEItemKey;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class InaccessibleInfiniteHandler extends NotifiableItemStackHandler {

    private final ItemStackHandlerDelegate delegate;

    public InaccessibleInfiniteHandler(KeyStorage internalBuffer) {
        super(1, IO.OUT, IO.NONE, i -> new ItemStackHandlerDelegate(internalBuffer));
        internalBuffer.setOnContentsChanged(this::onContentsChanged);
        delegate = ((ItemStackHandlerDelegate) storage);
    }

    public static ItemStack getFirstSized(SizedIngredient sizedIngredient) {
        return getFirst(sizedIngredient.ingredient());
    }

    public static ItemStack getFirst(Ingredient ingredient) {
        for (var stack : ingredient.getItems()) {
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<SizedIngredient> handleRecipe(IO io, @Nullable GTRecipe recipe, List<?> left, boolean simulate) {
        if (io != IO.OUT) {
            return (List<SizedIngredient>) left;
        }
        if (!simulate) {
            for (var ingredient : left) {
                var sizedIngredient = (SizedIngredient) ingredient;
                var item = getFirstSized(sizedIngredient);
                int count = sizedIngredient.count();
                if (item.isEmpty()) {
                    continue;
                }
                delegate.insertItem(item, count);
            }
            delegate.internalBuffer.onChanged();
        }
        return Collections.emptyList();
    }

    @Override
    public List<Object> getContents() {
        return Collections.emptyList();
    }

    @Override
    public double getTotalContentAmount() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    private static class ItemStackHandlerDelegate extends CustomItemStackHandler {

        private final KeyStorage internalBuffer;

        private ItemStackHandlerDelegate(KeyStorage internalBuffer) {
            super();
            this.internalBuffer = internalBuffer;
        }

        private void insertItem(ItemStack stack, int count) {
            var key = AEItemKey.of(stack);
            long oldValue = internalBuffer.storage.getOrDefault(key, 0);
            long changeValue = Math.min(Long.MAX_VALUE - oldValue, count);
            internalBuffer.storage.put(key, oldValue + changeValue);
        }

        @Override
        public int getSlots() {
            return Short.MAX_VALUE;
        }

        @Override
        public int getSlotLimit(int slot) {
            return Integer.MAX_VALUE;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {}

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            var key = AEItemKey.of(stack);
            int count = stack.getCount();
            long oldValue = internalBuffer.storage.getOrDefault(key, 0);
            long changeValue = Math.min(Long.MAX_VALUE - oldValue, count);
            if (!simulate) {
                internalBuffer.storage.put(key, oldValue + changeValue);
            } else if (count != changeValue) {
                return stack.copyWithCount((int) (count - changeValue));
            }
            return ItemStack.EMPTY;
        }
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }
}
