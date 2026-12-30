package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import java.util.Map;

import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.CHEMICAL_RESEARCH_MODULE;

public final class ChemicalControlCoreMachine extends ChemicalProcessMachine {

    public ChemicalControlCoreMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    public Map<MultiblockMachineDefinition, Integer> getConnectedModules() {
        return link.network().modules();
    }

    @Override
    public boolean isRecipeLogicAvailable() {
        return super.isRecipeLogicAvailable() && getConnectedModules().containsKey(CHEMICAL_RESEARCH_MODULE.get());
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        if (oldStatus == RecipeLogic.Status.SUSPEND || newStatus == RecipeLogic.Status.SUSPEND) {
            // RecipeLogic calls this callback before storing the new status.
            scheduleForNextServerTick(link::refreshNetwork);
        }
    }
}
