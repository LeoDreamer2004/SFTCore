package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EURecipeCapability.class, remap = false)
public abstract class EURecipeCapabilityMixin {

    @ModifyReturnValue(method = "getMaxParallelByInput", at = @At("RETURN"))
    private int sftcore$allowSingleRun(
        int original, IRecipeCapabilityHolder holder, GTRecipe recipe, int limit, boolean tick
    ) {
        if (original != 0 || !tick || limit <= 0 || !(holder instanceof WorkableElectricMultiblockMachine machine)) {
            return original;
        }
        if (machine.isGenerator() || RecipeHelper.getRecipeEUtTier(recipe) > machine.getOverclockTier()) {
            return 0;
        }

        // GTM budgets parallels by overclock voltage. Extra amps can still power one run at the same tier.
        var inputs = machine.getEnergyContainer();
        long inputPower = inputs.getInputVoltage() * inputs.getInputAmperage();
        return inputPower >= recipe.getInputEUt().getTotalEU() ? 1 : 0;
    }
}
