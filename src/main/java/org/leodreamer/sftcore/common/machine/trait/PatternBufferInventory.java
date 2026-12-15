package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.utils.GTMath;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;

import javax.annotation.ParametersAreNonnullByDefault;

/** Isolates inputs by generated pattern and owns the variable-length slot list across world loads. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PatternBufferInventory implements INBTSerializable<CompoundTag> {

    private final Runnable onChanged;
    private final List<PatternSlot> slots = new ArrayList<>();
    private final PatternSlot pendingReturns = new PatternSlot();

    public PatternBufferInventory(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    public int size() {
        return slots.size();
    }

    public PatternSlot get(int index) {
        return slots.get(index);
    }

    public void resize(int size, boolean preserve) {
        // A full or disconnected network must not lose inputs or pass them to a replacement pattern.
        int keep = preserve ? Math.min(size, slots.size()) : 0;
        while (slots.size() > keep) {
            var removed = slots.removeLast();
            removed.items.forEach(pendingReturns::add);
            removed.fluids.forEach(pendingReturns::add);
        }
        while (slots.size() < size) {
            slots.add(new PatternSlot());
        }
    }

    public boolean canRefund() {
        return !pendingReturns.isEmpty() || slots.stream().anyMatch(slot -> !slot.isEmpty());
    }

    @FunctionalInterface
    public interface RefundTarget {

        long insert(AEKey key, long amount);
    }

    public void refund(RefundTarget target) {
        pendingReturns.refund(target);
        for (var slot : slots) {
            slot.refund(target);
        }
    }

    private record Contents(List<List<GenericStack>> slots, List<GenericStack> pendingReturns) {

        private static final Codec<Contents> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                GenericStack.FAULT_TOLERANT_LIST_CODEC.listOf().fieldOf("slots").forGetter(Contents::slots),
                GenericStack.FAULT_TOLERANT_LIST_CODEC.optionalFieldOf("pending_returns", List.of())
                    .forGetter(Contents::pendingReturns)
            ).apply(instance, Contents::new)
        );
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        var contents = new Contents(slots.stream().map(PatternSlot::contents).toList(), pendingReturns.contents());
        return (CompoundTag) Contents.CODEC.encodeStart(ops, contents).getOrThrow();
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        var contents = Contents.CODEC.parse(ops, tag).getOrThrow();
        slots.clear();
        for (var stacks : contents.slots()) {
            var slot = new PatternSlot();
            slot.restore(stacks);
            slots.add(slot);
        }
        pendingReturns.restore(contents.pendingReturns());
    }

    public final class PatternSlot {

        private final PatternBufferCatalysts catalysts = new PatternBufferCatalysts();
        private final Object2LongOpenHashMap<AEItemKey> items = new Object2LongOpenHashMap<>(2);
        private final Object2LongOpenHashMap<AEFluidKey> fluids = new Object2LongOpenHashMap<>(2);
        private @Nullable List<ItemStack> itemStacks;
        private @Nullable List<FluidStack> fluidStacks;
        private @Nullable Set<Item> itemTypes;
        private @Nullable Set<Fluid> fluidTypes;

        private PatternSlot() {}

        public PatternBufferCatalysts catalysts() {
            return catalysts;
        }

        public boolean isItemEmpty() {
            return items.isEmpty();
        }

        public boolean isFluidEmpty() {
            return fluids.isEmpty();
        }

        public boolean isEmpty() {
            return items.isEmpty() && fluids.isEmpty();
        }

        public long itemCount() {
            return items.values().longStream().sum() + catalysts.items().stream().mapToLong(ItemStack::getCount).sum();
        }

        public long fluidAmount() {
            return fluids.values().longStream().sum();
        }

        public Set<Item> getItemTypes() {
            if (itemTypes == null) {
                itemTypes = new ReferenceOpenHashSet<>(items.size());
                items.keySet().forEach(key -> itemTypes.add(key.getItem()));
            }
            return itemTypes;
        }

        public Set<Fluid> getFluidTypes() {
            if (fluidTypes == null) {
                fluidTypes = new ReferenceOpenHashSet<>(fluids.size());
                fluids.keySet().forEach(key -> fluidTypes.add(key.getFluid()));
            }
            return fluidTypes;
        }

        public List<ItemStack> getItems() {
            if (itemStacks == null) {
                itemStacks = new ArrayList<>(catalysts.items());
                items.object2LongEntrySet().forEach(
                    entry -> itemStacks.addAll(
                        GTMath.splitStacks(entry.getKey().getReadOnlyStack(), entry.getLongValue())
                    )
                );
            }
            return itemStacks;
        }

        public List<FluidStack> getFluids() {
            if (fluidStacks == null) {
                fluidStacks = new ArrayList<>(fluids.size());
                fluids.object2LongEntrySet().forEach(
                    entry -> fluidStacks.addAll(
                        GTMath.splitFluidStacks(entry.getKey().toStack(1), entry.getLongValue())
                    )
                );
            }
            return fluidStacks;
        }

        private void invalidate() {
            if (isEmpty()) {
                catalysts.clear();
            }
            itemStacks = null;
            fluidStacks = null;
            itemTypes = null;
            fluidTypes = null;
        }

        private void changed() {
            invalidate();
            onChanged.run();
        }

        private void add(AEKey key, long amount) {
            if (amount <= 0 || catalysts.accept(key, amount)) {
                return;
            }
            if (key instanceof AEItemKey item) {
                items.addTo(item, amount);
            } else if (key instanceof AEFluidKey fluid) {
                fluids.addTo(fluid, amount);
            }
        }

        private List<GenericStack> contents() {
            var stacks = new ArrayList<GenericStack>(items.size() + fluids.size());
            stacks.addAll(catalysts.providers());
            items.forEach((key, amount) -> stacks.add(new GenericStack(key, amount)));
            fluids.forEach((key, amount) -> stacks.add(new GenericStack(key, amount)));
            return stacks;
        }

        private void restore(List<GenericStack> stacks) {
            catalysts.clear();
            items.clear();
            fluids.clear();
            stacks.forEach(stack -> add(stack.what(), stack.amount()));
            invalidate();
        }

        public void pushPattern(IPatternDetails pattern, KeyCounter[] inputs) {
            catalysts.clear();
            pattern.pushInputsToExternalInventory(inputs, this::add);
            changed();
        }

        private void refund(RefundTarget target) {
            boolean returned = transfer(items, target);
            if (transfer(fluids, target) || returned) {
                changed();
            }
        }

        public List<SizedIngredient> handleItems(
            List<SizedIngredient> left, boolean simulate, Consumer<SizedIngredient> consumed
        ) {
            var extraction = new Extraction<>(items, simulate, left.size());
            for (var it = left.listIterator(); it.hasNext();) {
                var input = it.next();
                var candidates = input.getItems();
                if (input.ingredient().hasNoItems() || candidates.length == 0 || candidates[0].isEmpty()) {
                    it.remove();
                    continue;
                }

                int remaining = extraction.take(input.count(), key -> key.matches(input.ingredient()), (key, count) -> {
                    var stack = key.toStack(count);
                    var spoilable = GTCapabilityHelper.getSpoilable(stack);
                    if (spoilable != null) {
                        spoilable.freezeSpoiling();
                    }
                    consumed.accept(new SizedIngredient(Ingredient.of(stack), count));
                });
                if (remaining == 0) {
                    it.remove();
                } else if (remaining != input.count()) {
                    it.set(new SizedIngredient(input.ingredient(), remaining));
                }
            }
            if (extraction.changed) {
                changed();
            }
            return left;
        }

        public List<SizedFluidIngredient> handleFluids(
            List<SizedFluidIngredient> left, boolean simulate, Consumer<SizedFluidIngredient> consumed
        ) {
            var extraction = new Extraction<>(fluids, simulate, left.size());
            for (var it = left.listIterator(); it.hasNext();) {
                var input = it.next();
                var candidates = input.getFluids();
                if (input.ingredient().hasNoFluids() || candidates.length == 0 || candidates[0].isEmpty()) {
                    it.remove();
                    continue;
                }

                int remaining = extraction.take(
                    input.amount(), key -> input.ingredient().test(key.toStack(1)),
                    (key, amount) -> consumed.accept(SizedFluidIngredient.of(key.toStack(amount)))
                );
                if (remaining == 0) {
                    it.remove();
                } else if (remaining != input.amount()) {
                    it.set(new SizedFluidIngredient(input.ingredient(), remaining));
                }
            }
            if (extraction.changed) {
                changed();
            }
            return left;
        }
    }

    private static boolean transfer(Object2LongMap<? extends AEKey> stock, RefundTarget target) {
        boolean changed = false;
        for (var it = stock.object2LongEntrySet().iterator(); it.hasNext();) {
            var entry = it.next();
            long amount = entry.getLongValue();
            long inserted = target.insert(entry.getKey(), amount);
            if (inserted > 0) {
                if (inserted == amount) {
                    it.remove();
                } else {
                    entry.setValue(amount - inserted);
                }
                changed = true;
            }
        }
        return changed;
    }

    /** Simulating multiple ingredients must reserve a matched quantity for the rest of this request. */
    private static final class Extraction<K extends AEKey> {

        private final Object2LongMap<K> available;
        private final boolean simulate;
        private final boolean debit;
        private boolean changed;

        private Extraction(Object2LongOpenHashMap<K> stock, boolean simulate, int requests) {
            this.simulate = simulate;
            this.debit = !simulate || requests > 1;
            this.available = simulate && requests > 1 ? stock.clone() : stock;
        }

        private int take(int requested, Predicate<K> matches, ObjIntConsumer<K> record) {
            int left = requested;
            for (var it = available.object2LongEntrySet().iterator(); left > 0 && it.hasNext();) {
                var entry = it.next();
                var key = entry.getKey();
                if (!matches.test(key)) {
                    continue;
                }
                long amount = entry.getLongValue();
                int taken = (int) Math.min(amount, left);
                if (!simulate) {
                    record.accept(key, taken);
                    changed = true;
                }
                if (debit) {
                    if (taken == amount) {
                        it.remove();
                    } else {
                        entry.setValue(amount - taken);
                    }
                }
                left -= taken;
            }
            return left;
        }
    }
}
