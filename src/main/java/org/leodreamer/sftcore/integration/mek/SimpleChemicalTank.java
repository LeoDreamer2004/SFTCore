package org.leodreamer.sftcore.integration.mek;

import net.minecraft.MethodsReturnNonnullByDefault;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SimpleChemicalTank implements IChemicalTank {

    private final long capacity;
    private ChemicalStack stored = ChemicalStack.EMPTY;
    private Runnable onChanged = () -> {};

    public SimpleChemicalTank(long capacity) {
        this.capacity = capacity;
    }

    public void setOnContentsChanged(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    @Override
    public void onContentsChanged() {
        onChanged.run();
    }

    @Override
    public ChemicalStack getStack() {
        return stored;
    }

    @Override
    public void setStack(ChemicalStack stack) {
        setStackUnchecked(stack);
        onContentsChanged();
    }

    @Override
    public void setStackUnchecked(ChemicalStack stack) {
        if (stack.isEmpty()) {
            stored = ChemicalStack.EMPTY;
        } else {
            stored = stack.copyWithAmount(Math.min(stack.getAmount(), capacity));
        }
    }

    @Override
    public long getCapacity() {
        return capacity;
    }

    @Override
    public boolean isValid(ChemicalStack stack) {
        return true;
    }

    @Override
    public ChemicalStack insert(ChemicalStack stack, Action action, AutomationType automationType) {
        if (stack.isEmpty() || !isValid(stack)) {
            return stack;
        }

        if (!stored.isEmpty() && !ChemicalStack.isSameChemical(stored, stack)) {
            return stack;
        }

        long storedAmount = stored.getAmount();
        long accepted = Math.min(capacity - storedAmount, stack.getAmount());

        if (accepted <= 0) {
            return stack;
        }

        if (action.execute()) {
            if (stored.isEmpty()) {
                stored = stack.copyWithAmount(accepted);
            } else {
                stored.grow(accepted);
            }
            onContentsChanged();
        }

        long remaining = stack.getAmount() - accepted;
        return remaining <= 0 ? ChemicalStack.EMPTY : stack.copyWithAmount(remaining);
    }

    @Override
    public ChemicalStack extract(long amount, Action action, AutomationType automationType) {
        if (stored.isEmpty() || amount <= 0) {
            return ChemicalStack.EMPTY;
        }

        long extracted = Math.min(amount, stored.getAmount());
        var result = stored.copyWithAmount(extracted);

        if (action.execute()) {
            stored.shrink(extracted);
            if (stored.isEmpty()) {
                stored = ChemicalStack.EMPTY;
            }
            onContentsChanged();
        }

        return result;
    }
}
