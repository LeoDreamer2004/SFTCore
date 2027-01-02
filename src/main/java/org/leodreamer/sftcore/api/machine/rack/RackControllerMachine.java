package org.leodreamer.sftcore.api.machine.rack;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.core.Direction;

import java.util.List;

/** Standard powered host. Passive or specialized controllers can attach {@link ModuleRack} directly. */
public class RackControllerMachine extends WorkableElectricMultiblockMachine {

    private final ModuleRack rack = attachTrait(new ModuleRack());

    public RackControllerMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    protected RackControllerMachine(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    public final List<RackModuleMachine<?>> getModules() {
        return rack.getModules();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        if (oldFacing != newFacing) {
            ModuleRack.recheckAfterRotation(this);
        }
    }
}
