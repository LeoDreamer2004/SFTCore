package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalPorts;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

public class OpticalWorkableMachine extends WorkableElectricMultiblockMachine implements OpticalDevice {

    public enum Role {
        SOURCE,
        PROCESSOR
    }

    public static final int SOURCE_FLUX = 64;
    private final Role role;
    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();
    private @Nullable GTRecipe emitting;

    public OpticalWorkableMachine(BlockEntityCreationInfo info, Role role) {
        super(info);
        this.role = role;
    }

    protected OpticalWorkableMachine(BlockEntityCreationInfo info, RecipeLogic logic) {
        super(info, logic);
        this.role = Role.PROCESSOR;
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        activeBlocks = OpticalAssembly.install(this, name, activeBlocks);
        opticalPorts.refresh(this);
        opticalPorts.indicate(recipeLogic.isWorking());
    }

    @Override
    public void invalidateStructure(String name) {
        disconnect();
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        disconnect();
        super.onPartUnload();
    }

    private void disconnect() {
        stopEmission();
        opticalPorts.clear();
    }

    @Override
    public void supplyChanged() {
        // Never reset a process recipe that has already taken items or coolant.
        opticalPorts.indicate(recipeLogic.isWorking());
        recipeLogic.markLastRecipeDirty();
        recipeLogic.updateTickSubscription();
    }

    @Override
    public void opticsChanged() {
        if (emitting != null) {
            publish(emitting);
        }
    }

    @Override
    public boolean onWorking() {
        if (!super.onWorking()) {
            return false;
        }
        if (role == Role.PROCESSOR) {
            return true;
        }
        var running = recipeLogic.getLastRecipe();
        if (running != null && emitting != running) {
            emitting = running;
            publish(running);
        }
        return true;
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        opticalPorts.indicate(newStatus == RecipeLogic.Status.WORKING);
        if (newStatus != RecipeLogic.Status.WORKING) {
            stopEmission();
        }
    }

    private void stopEmission() {
        emitting = null;
        if (!opticalPorts.getOutputs().isEmpty()) {
            opticalPorts.getOutputs().getFirst().emit(null);
        }
    }

    private void publish(GTRecipe recipe) {
        var outputs = recipe.getTickOutputContents(OpticalRecipeCapability.CAP);
        if (opticalPorts.getOutputs().isEmpty() || outputs.isEmpty()) {
            return;
        }
        var output = opticalPorts.getOutputs().getFirst();
        var light = OpticalRecipeCapability.CAP.of(outputs.getFirst().content());
        output.emit(OpticalBeam.source(light, getBlockPos(), output.getFrontFacing()));
        opticalPorts.indicate(recipeLogic.isWorking());
    }
}
