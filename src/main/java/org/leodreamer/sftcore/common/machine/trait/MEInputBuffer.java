package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.integration.ae2.slot.ExportOnlyAEItemList;
import com.gregtechceu.gtceu.integration.ae2.slot.ExportOnlyAEItemSlot;
import com.gregtechceu.gtceu.integration.ae2.utils.AEUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.MEStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.annotation.ParametersAreNonnullByDefault;

/** Each position owns one AE stack. Both GT recipe handlers read and consume that same stack. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEInputBuffer extends ExportOnlyAEItemList {

    public static final int SIZE = 16;

    private final NotifiableFluidTank fluids;
    private @Nullable Extractor extractor;

    public MEInputBuffer() {
        super(0);
        var slots = new Slot[SIZE];
        Arrays.setAll(slots, i -> new Slot());
        inventory = slots;
        fluids = new FluidInputs(slots);
    }

    public NotifiableFluidTank fluidView() {
        return fluids;
    }

    public List<@Nullable GenericStack> copyConfig() {
        // Preserve empty positions so a data stick restores each ingredient to its original slot.
        var slots = new ArrayList<@Nullable GenericStack>(inventory.length);
        for (var slot : inventory) {
            slots.add(slot.getConfig());
        }
        return slots;
    }

    @FunctionalInterface
    public interface Extractor {

        long extract(AEKey key, int amount, boolean simulate);
    }

    public void useNetworkStock(Extractor extractor) {
        this.extractor = extractor;
    }

    @Override
    public boolean isStocking() {
        return extractor != null;
    }

    @Override
    public void onContentsChanged() {
        // The inherited vanilla storage has zero slots. The UI syncs the AE slots independently.
        notifyListeners();
        fluids.onContentsChanged();
    }

    @Override
    public boolean isEmpty() {
        for (var slot : inventory) {
            if (slot.getStock() != null && slot.getStock().what() instanceof AEItemKey) {
                return false;
            }
        }
        return true;
    }

    public boolean needsSync() {
        for (var slot : inventory) {
            if (isStocking() ? slot.getConfig() != null : !Objects.equals(slot.getConfig(), slot.getStock())) {
                return true;
            }
        }
        return false;
    }

    public void restock(MEStorage network, IActionSource source) {
        for (var slot : inventory) {
            if (Objects.equals(slot.getConfig(), slot.getStock())) {
                continue;
            }
            var excess = slot.exceedStack();
            if (excess != null) {
                remove(slot, network.insert(excess.what(), excess.amount(), Actionable.MODULATE, source));
                if (slot.getStock() != null) {
                    continue;
                }
            }
            var missing = slot.requestStack();
            if (missing != null && missing.amount() > 0) {
                long extracted = network.extract(missing.what(), missing.amount(), Actionable.MODULATE, source);
                if (extracted > 0) {
                    slot.addStack(new GenericStack(missing.what(), extracted));
                }
            }
        }
    }

    public void flush(MEStorage network, IActionSource source) {
        for (var slot : inventory) {
            var stock = slot.getStock();
            if (stock != null) {
                remove(slot, network.insert(stock.what(), stock.amount(), Actionable.MODULATE, source));
            }
        }
    }

    private static void remove(ExportOnlyAEItemSlot slot, long amount) {
        var stock = slot.getStock();
        if (stock != null && amount > 0) {
            slot.setStock(amount >= stock.amount() ? null : new GenericStack(stock.what(), stock.amount() - amount));
        }
    }

    private final class Slot extends ExportOnlyAEItemSlot {

        private Slot() {
            setOnContentsChanged(MEInputBuffer.this::onContentsChanged);
        }

        @Override
        public void setConfig(@Nullable GenericStack value) {
            if (Objects.equals(config, value)) {
                return;
            }
            config = value;
            if (extractor != null) {
                stock = null;
            }
            onContentsChanged();
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider registries) {
            var tag = super.serializeNBT(registries);
            if (extractor != null) {
                // An availability snapshot is never physical inventory.
                tag.remove(STOCK_TAG);
            }
            return tag;
        }

        private int extract(int amount, boolean simulate) {
            if (stock == null || amount <= 0) {
                return 0;
            }
            int count = (int) Math.min(amount, stock.amount());
            if (extractor != null) {
                count = (int) extractor.extract(stock.what(), count, simulate);
            }
            if (!simulate) {
                remove(this, count);
            }
            return count;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 0 || stock == null || !(stock.what() instanceof AEItemKey item)) {
                return ItemStack.EMPTY;
            }
            int extracted = extract(amount, simulate);
            return extracted == 0 ? ItemStack.EMPTY : item.toStack(extracted);
        }
    }

    private static final class FluidInputs extends NotifiableFluidTank {

        private FluidInputs(Slot[] slots) {
            super(0, 0, IO.IN, IO.NONE);
            // The shared slot already notifies both handlers. Do not attach a second listener per tank.
            storages = new CustomFluidTank[slots.length];
            Arrays.setAll(storages, i -> new FluidView(slots[i]));
        }

        @Override
        public boolean supportsFill(int tank) {
            return false;
        }
    }

    private static final class FluidView extends CustomFluidTank {

        private final Slot slot;

        private FluidView(Slot slot) {
            super(0);
            this.slot = slot;
        }

        @Override
        public FluidStack getFluid() {
            var stock = slot.getStock();
            return stock == null ? FluidStack.EMPTY : AEUtil.toFluidStack(stock);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.isSameFluidSameComponents(resource, getFluid()) ?
                drain(resource.getAmount(), action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            var stock = slot.getStock();
            if (stock == null || !(stock.what() instanceof AEFluidKey fluidKey)) {
                return FluidStack.EMPTY;
            }
            int drained = slot.extract(amount, action.simulate());
            return drained == 0 ? FluidStack.EMPTY : fluidKey.toStack(drained);
        }
    }
}
