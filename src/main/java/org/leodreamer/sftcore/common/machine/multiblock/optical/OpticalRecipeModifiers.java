package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;

import java.util.List;

public final class OpticalRecipeModifiers {

    private static final List<RecipeCapability<?>> RATES = List.of(EURecipeCapability.CAP, OpticalRecipeCapability.CAP);

    private OpticalRecipeModifiers() {}

    public static ModifierFunction amplifyLaser(MetaMachine ignored, GTRecipe recipe) {
        // The parallel hatch already scaled the beam. Each completed overclock doubles its rate.
        if (recipe.ocLevel == 0) {
            return ModifierFunction.IDENTITY;
        }
        return ModifierFunction.builder()
            .tickOutputModifier(ContentModifier.multiplier(1 << recipe.ocLevel))
            .build();
    }

    public static int batchLimit(IRecipeLogicMachine machine, GTRecipe recipe, int limit) {
        // A 4096-parallel oscillator already takes 4,096,000 mB before batching.
        int largest = Math.max(1, recipe.getTotalRuns());
        for (var input : recipe.getInputContents(FluidRecipeCapability.CAP)) {
            if (input.chance() == input.maxChance()) {
                largest = Math.max(largest, FluidRecipeCapability.CAP.of(input.content()).amount());
            }
        }
        limit = Math.min(limit, Integer.MAX_VALUE / largest);
        return limit <= 1 ? limit : limitByMaterials(machine, recipe, limit);
    }

    // The beam is already accounted for by the parallel calculation. More time does not require a stronger beam.
    static int limitByMaterials(IRecipeLogicMachine machine, GTRecipe recipe, int limit) {
        int available = ParallelLogic.getMaxByInput(machine, recipe, limit, RATES);
        return available == 0 ? 0 :
            ParallelLogic.limitByOutputMerging(machine, recipe, available, machine::canVoidRecipeOutputs, RATES);
    }

    public static ModifierFunction parallel(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof WorkableMultiblockMachine workable)) {
            return RecipeModifier.nullWrongType(WorkableMultiblockMachine.class, machine);
        }
        // GT bounds each batch by the actual handlers, including sustained light and any EU/t.
        int parallel = ParallelLogic.getParallelAmount(machine, recipe, Integer.MAX_VALUE);
        if (parallel == 0) {
            var reason = workable.recipeLogic.getBestFailureReason();
            return reason == null ? ModifierFunction.NULL : ModifierFunction.cancel(reason);
        }
        if (parallel == 1) {
            return ModifierFunction.IDENTITY;
        }
        var modifier = ModifierFunction.builder().modifyAllContents(ContentModifier.multiplier(parallel))
            .parallels(parallel);
        if (recipe.tickInputs.containsKey(EURecipeCapability.CAP)) {
            modifier.eutMultiplier(parallel);
        }
        return modifier.build();
    }
}
