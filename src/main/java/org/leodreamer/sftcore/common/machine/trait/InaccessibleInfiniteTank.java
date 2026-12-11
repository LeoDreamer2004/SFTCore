package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;

import appeng.api.stacks.AEFluidKey;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class InaccessibleInfiniteTank extends NotifiableFluidTank {

    private final FluidStorageDelegate storage;

    public InaccessibleInfiniteTank(KeyStorage internalBuffer) {
        super(List.of(new FluidStorageDelegate(internalBuffer)), IO.OUT, IO.NONE);
        internalBuffer.setOnContentsChanged(this::onContentsChanged);
        storage = (FluidStorageDelegate) getStorages()[0];
        allowSameFluids = true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<SizedFluidIngredient> handleRecipe(IO io, @Nullable GTRecipe recipe, List<?> left, boolean simulate) {
        var result = handleRecipeInner(io, recipe, (List<SizedFluidIngredient>) left, simulate);
        if (io == IO.OUT && !simulate) {
            storage.internalBuffer.onChanged();
        }
        return result;
    }

    @Override
    public int getTanks() {
        return 128;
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

    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    public void setFluidInTank(int tank, FluidStack fluidStack) {}

    @Override
    public int getTankCapacity(int tank) {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public List<SizedFluidIngredient> handleRecipeInner(
        IO io, @Nullable GTRecipe recipe, List<SizedFluidIngredient> left, boolean simulate
    ) {
        if (io != IO.OUT) {
            return left;
        }
        var action = simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE;
        for (var it = left.listIterator(); it.hasNext();) {
            var ingredient = it.next();
            if (ingredient.ingredient().hasNoFluids()) {
                it.remove();
                continue;
            }
            var fluids = ingredient.getFluids();
            if (fluids.length == 0 || fluids[0].isEmpty()) {
                it.remove();
                continue;
            }
            var output = fluids[0];
            int remaining = ingredient.amount() - storage.fill(output, action);
            if (remaining <= 0) {
                it.remove();
            } else {
                it.set(new SizedFluidIngredient(ingredient.ingredient(), remaining));
            }
        }
        return left;
    }

    private static class FluidStorageDelegate extends CustomFluidTank {

        private final KeyStorage internalBuffer;

        private FluidStorageDelegate(KeyStorage internalBuffer) {
            super(0);
            this.internalBuffer = internalBuffer;
        }

        @Override
        public int getCapacity() {
            return Integer.MAX_VALUE;
        }

        @Override
        public void setFluid(FluidStack fluid) {}

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            var key = AEFluidKey.of(resource);
            int amount = resource.getAmount();
            long oldValue = internalBuffer.storage.getOrDefault(key, 0);
            long changeValue = Math.min(Long.MAX_VALUE - oldValue, amount);
            if (changeValue > 0 && action.execute()) {
                internalBuffer.storage.put(key, oldValue + changeValue);
            }
            return (int) changeValue;
        }

        @Override
        public boolean supportsFill(int tank) {
            return false;
        }

        @Override
        public boolean supportsDrain(int tank) {
            return false;
        }
    }
}
