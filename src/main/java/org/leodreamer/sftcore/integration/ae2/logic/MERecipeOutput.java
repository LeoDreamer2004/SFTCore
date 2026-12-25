package org.leodreamer.sftcore.integration.ae2.logic;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.spoilage.SpoilContext;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderFluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

import javax.annotation.ParametersAreNonnullByDefault;

/** Recipe IO for an ME part's local buffer. The part still owns persistence and network transfers. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MERecipeOutput {

    public interface Handler {

        MERecipeOutput sftcore$getRecipeOutput();
    }

    private final KeyStorage buffer;
    private final long capacity;
    @Nullable
    private AEKey lastKey;

    public MERecipeOutput(KeyStorage buffer, long capacity) {
        this.buffer = buffer;
        this.capacity = capacity;
    }

    int transferSingle(GTRecipe recipe, Object value, int multiplier, boolean simulate) {
        AEKey key;
        int amount;
        if (value instanceof SizedIngredient item && item.count() > 0) {
            multiplier = Math.min(multiplier, Integer.MAX_VALUE / item.count());
            var output = itemOutput(recipe, item.ingredient().getItems(), item.count() * multiplier);
            if (output.isEmpty()) {
                return 0;
            }
            key = key(output);
            amount = output.getCount();
        } else if (value instanceof SizedFluidIngredient fluid && fluid.amount() > 0) {
            var fluids = fluid.ingredient().getStacks();
            if (fluids.length == 0 || fluids[0].isEmpty()) {
                return 0;
            }
            multiplier = Math.min(multiplier, Integer.MAX_VALUE / fluid.amount());
            key = key(fluids[0]);
            amount = fluid.amount() * multiplier;
        } else {
            return 0;
        }
        long stored = buffer.storage.getLong(key);
        if (capacity - stored < amount) {
            return 0;
        }
        if (!simulate) {
            buffer.storage.put(key, stored + amount);
            buffer.onChanged();
        }
        return multiplier;
    }

    public List<SizedIngredient> handleItems(@Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate) {
        var batch = new Batch(simulate, left.size());
        for (var it = left.listIterator(); it.hasNext();) {
            var ingredient = it.next();
            var inner = ingredient.ingredient();
            int count = ingredient.count();
            if (inner.getCustomIngredient() instanceof IntProviderIngredient ranged && simulate) {
                inner = ranged.getInner();
                count = ranged.getMaxRoll();
            }
            var output = itemOutput(recipe, inner.getItems(), count);
            int remaining = output.isEmpty() ? 0 : batch.insert(key(output), output.getCount());
            if (remaining == 0) {
                it.remove();
            } else {
                it.set(new SizedIngredient(inner, remaining));
            }
        }
        batch.finish();
        return left;
    }

    public List<SizedFluidIngredient> handleFluids(List<SizedFluidIngredient> left, boolean simulate) {
        var batch = new Batch(simulate, left.size());
        for (var it = left.listIterator(); it.hasNext();) {
            var ingredient = it.next();
            var inner = ingredient.ingredient();
            int amount = ingredient.amount();
            if (inner instanceof IntProviderFluidIngredient ranged && simulate) {
                inner = ranged.getInner();
                amount = ranged.getMaxRoll();
            }
            var fluids = inner.getStacks();
            int remaining = fluids.length == 0 || fluids[0].isEmpty() ? 0 : batch.insert(key(fluids[0]), amount);
            if (remaining == 0) {
                it.remove();
            } else {
                it.set(new SizedFluidIngredient(inner, remaining));
            }
        }
        batch.finish();
        return left;
    }

    private static ItemStack itemOutput(@Nullable GTRecipe recipe, ItemStack[] stacks, int count) {
        if (stacks.length == 0 || stacks[0].isEmpty()) {
            return ItemStack.EMPTY;
        }
        var output = stacks[0].copyWithCount(count);
        var spoilable = GTCapabilityHelper.getSpoilable(output);
        if (spoilable != null) {
            spoilable.updateFreshness(SpoilContext.EMPTY, true);
        }
        if (recipe != null) {
            recipe.mutateOutput(output);
        }
        return output;
    }

    private AEKey key(ItemStack stack) {
        if (lastKey instanceof AEItemKey cached && cached.matches(stack)) {
            return cached;
        }
        lastKey = Objects.requireNonNull(AEItemKey.of(stack));
        return lastKey;
    }

    private AEKey key(FluidStack stack) {
        if (lastKey instanceof AEFluidKey cached && cached.matches(stack)) {
            return cached;
        }
        lastKey = Objects.requireNonNull(AEFluidKey.of(stack));
        return lastKey;
    }

    private final class Batch {

        private final boolean simulate;
        private final long maxTotal;
        @Nullable
        private Object2LongOpenHashMap<AEKey> reserved;
        private boolean changed;

        private Batch(boolean simulate, int size) {
            this.simulate = simulate;
            this.maxTotal = (long) size * Integer.MAX_VALUE;
        }

        private int insert(AEKey key, int amount) {
            long stored = buffer.storage.getLong(key);
            long space = Math.max(0, capacity - stored);
            if (simulate) {
                // Only repeated keys close to capacity need reservations during a dry run.
                if (maxTotal > Integer.MAX_VALUE && space < maxTotal) {
                    if (reserved == null) {
                        reserved = new Object2LongOpenHashMap<>();
                    }
                    space -= reserved.addTo(key, amount);
                }
                return amount - Math.clamp(space, 0, amount);
            }
            int accepted = (int) Math.min(amount, space);
            if (accepted > 0) {
                buffer.storage.put(key, stored + accepted);
                changed = true;
            }
            return amount - accepted;
        }

        private void finish() {
            if (changed) {
                buffer.onChanged();
            }
        }
    }
}
