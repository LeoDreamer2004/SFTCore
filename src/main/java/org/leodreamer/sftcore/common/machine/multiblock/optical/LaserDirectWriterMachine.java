package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;

public final class LaserDirectWriterMachine extends OpticalWorkableMachine implements OpticalProcess {

    public LaserDirectWriterMachine(BlockEntityCreationInfo info) {
        super(info, Role.PROCESSOR);
    }

    /** External recipes can declare a minimum. Narrow both parallel calculation and sustained tick IO. */
    public static ModifierFunction exactBand(MetaMachine machine, GTRecipe recipe) {
        var cap = OpticalRecipeCapability.CAP;
        for (var input : recipe.getTickInputContents(cap)) {
            if (cap.of(input.content()).minimum()) {
                return LaserDirectWriterMachine::withExactBands;
            }
        }
        return ModifierFunction.IDENTITY;
    }

    private static GTRecipe withExactBands(GTRecipe recipe) {
        var copy = recipe.copy();
        copy.getTickInputContents(OpticalRecipeCapability.CAP).replaceAll(content -> {
            var light = OpticalRecipeCapability.CAP.of(content.content());
            return new Content(new OpticalFlux(light.band(), light.flux()), content.chance(), content.maxChance());
        });
        return copy;
    }
}
