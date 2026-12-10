package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CatalystFluidStackHandler extends NotifiableFluidTank {

    public CatalystFluidStackHandler(int slots, int capacity, IO io, IO capabilityIO) {
        super(slots, capacity, io, capabilityIO);
    }

    @Override
    public List<SizedFluidIngredient> handleRecipeInner(
        IO io, @Nullable GTRecipe recipe, List<SizedFluidIngredient> left, boolean simulate
    ) {
        if (recipe == null) {
            return super.handleRecipeInner(io, null, left, simulate);
        }
        for (var content : recipe.getInputContents(FluidRecipeCapability.CAP)) {
            if (content.chance() <= 0) {
                continue;
            }
            var ingredient = ((SizedFluidIngredient) content.content()).ingredient();
            for (var storage : getStorages()) {
                var fluid = storage.getFluid();
                if (!fluid.isEmpty() && ingredient.test(fluid)) {
                    return left;
                }
            }
        }
        return super.handleRecipeInner(io, recipe, left, simulate);
    }
}
