package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.common.machine.multiblock.chemical.ChemicalProcessMachine;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalPorts;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import lombok.Getter;

public final class PhotochemicalReactionModuleMachine extends ChemicalProcessMachine implements OpticalDevice {

    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();

    public PhotochemicalReactionModuleMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        activeBlocks = OpticalAssembly.install(this, name);
    }

    @Override
    public void invalidateStructure(String name) {
        opticalPorts.clear();
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        opticalPorts.clear();
        super.onPartUnload();
    }

    @Override
    public void opticsChanged() {
        opticalPorts.supplyChanged(recipeLogic);
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        opticalPorts.indicate(newStatus == RecipeLogic.Status.WORKING);
    }
}
