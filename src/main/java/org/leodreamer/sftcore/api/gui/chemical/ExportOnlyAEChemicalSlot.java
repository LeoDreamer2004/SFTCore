package org.leodreamer.sftcore.api.gui.chemical;

import com.gregtechceu.gtceu.integration.ae2.slot.ExportOnlyAESlot;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import appeng.api.stacks.GenericStack;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.integration.ae2.slot.ExportOnlyAEFluidSlot}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ExportOnlyAEChemicalSlot extends ExportOnlyAESlot {

    public ExportOnlyAEChemicalSlot() {
        super();
    }

    public ExportOnlyAEChemicalSlot(@Nullable GenericStack config, @Nullable GenericStack stock) {
        super(copyChemical(config), copyChemical(stock));
    }

    @Override
    public void addStack(GenericStack stack) {
        if (!ChemicalGuiHelper.isChemical(stack)) {
            return;
        }

        if (this.stock == null) {
            this.stock = copy(stack);
        } else if (this.stock.what().equals(stack.what())) {
            this.stock = new GenericStack(this.stock.what(), this.stock.amount() + stack.amount());
        } else {
            this.stock = copy(stack);
        }

        onContentsChanged();
    }

    @Override
    public void setStock(@Nullable GenericStack stack) {
        if (stack != null && !ChemicalGuiHelper.isChemical(stack)) {
            return;
        }

        if (this.stock == null && stack == null) {
            return;
        }

        if (
            this.stock != null && stack != null && this.stock.what().equals(stack.what()) &&
                this.stock.amount() == stack.amount()
        ) {
            return;
        }

        this.stock = stack == null ? null : copy(stack);
        onContentsChanged();
    }

    @Override
    public void setConfig(@Nullable GenericStack stack) {
        if (stack != null && !ChemicalGuiHelper.isChemical(stack)) {
            return;
        }

        if (this.config == null && stack == null) {
            return;
        }

        if (
            this.config != null && stack != null && this.config.what().equals(stack.what()) &&
                this.config.amount() == stack.amount()
        ) {
            return;
        }

        this.config = stack == null ? null : copy(stack);
        onContentsChanged();
    }

    public ChemicalStack drain(ChemicalStack requested, Action action) {
        if (requested.isEmpty() || this.stock == null) {
            return ChemicalStack.EMPTY;
        }

        var key = MekanismKey.of(requested);
        if (!this.stock.what().equals(key)) {
            return ChemicalStack.EMPTY;
        }

        long drained = Math.min(this.stock.amount(), requested.getAmount());
        if (drained <= 0) {
            return ChemicalStack.EMPTY;
        }

        var result = requested.copyWithAmount(drained);

        if (action.execute()) {
            long remain = this.stock.amount() - drained;
            this.stock = remain <= 0 ? null : new GenericStack(this.stock.what(), remain);
            onContentsChanged();
        }

        return result;
    }

    public void drainGeneric(long amount, Action action) {
        if (this.stock == null || amount <= 0) {
            return;
        }

        long drained = Math.min(this.stock.amount(), amount);

        if (action.execute()) {
            long remain = this.stock.amount() - drained;
            this.stock = remain <= 0 ? null : new GenericStack(this.stock.what(), remain);
            onContentsChanged();
        }
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        setConfig(tag.contains(CONFIG_TAG) ? GenericStack.readTag(registries, tag.getCompound(CONFIG_TAG)) : null);
        setStock(tag.contains(STOCK_TAG) ? GenericStack.readTag(registries, tag.getCompound(STOCK_TAG)) : null);
    }

    private static @Nullable GenericStack copyChemical(@Nullable GenericStack stack) {
        return ChemicalGuiHelper.isChemical(stack) ? ExportOnlyAESlot.copy(stack) : null;
    }

    private void onContentsChanged() {
        onContentsChanged.run();
    }

    @Override
    public ExportOnlyAEChemicalSlot copy() {
        return new ExportOnlyAEChemicalSlot(
            this.config == null ? null : ExportOnlyAESlot.copy(this.config),
            this.stock == null ? null : ExportOnlyAESlot.copy(this.stock)
        );
    }
}
