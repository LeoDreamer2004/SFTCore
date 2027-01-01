package org.leodreamer.sftcore.common.machine.multiblock.optical;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;

public final class OpticalRecipeModifiers {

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
