package org.leodreamer.sftcore.common.machine.trait.chemical;

import net.minecraft.MethodsReturnNonnullByDefault;

import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class DisplayChemicalHandler implements IChemicalHandler {

    private final ArrayList<ChemicalStack> chemicals;

    public DisplayChemicalHandler(List<ChemicalStack> chemicals) {
        this.chemicals = new ArrayList<>(chemicals.size());

        for (var stack : chemicals) {
            this.chemicals.add(stack == null || stack.isEmpty() ? ChemicalStack.EMPTY : stack.copy());
        }
    }

    @Override
    public int getChemicalTanks() {
        return chemicals.size();
    }

    @Override
    public ChemicalStack getChemicalInTank(int tank) {
        if (tank < 0 || tank >= chemicals.size()) {
            return ChemicalStack.EMPTY;
        }
        return chemicals.get(tank);
    }

    @Override
    public void setChemicalInTank(int i, ChemicalStack stack) {
        if (i < 0 || i >= chemicals.size()) {
            return;
        }
        chemicals.set(i, stack.isEmpty() ? ChemicalStack.EMPTY : stack.copy());
    }

    @Override
    public long getChemicalTankCapacity(int tank) {
        ChemicalStack stack = getChemicalInTank(tank);
        return stack.isEmpty() ? 1 : Math.max(1, stack.getAmount());
    }

    @Override
    public boolean isValid(int tank, ChemicalStack stack) {
        return false;
    }

    @Override
    public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
        return stack;
    }

    @Override
    public ChemicalStack extractChemical(int tank, long amount, Action action) {
        return ChemicalStack.EMPTY;
    }
}
