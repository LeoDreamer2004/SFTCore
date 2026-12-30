package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;

import net.minecraft.core.Direction;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.List;

public class ChemicalProcessMachine extends WorkableElectricMultiblockMachine {

    private static final ModifierFunction CONNECTED_BONUS = ModifierFunction.builder().durationMultiplier(0.75).build();

    final ChemicalLink link = attachTrait(new ChemicalLink());

    public ChemicalProcessMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    public static ModifierFunction linkedBoost(MetaMachine machine, GTRecipe recipe) {
        return machine instanceof ChemicalProcessMachine module && module.link.network().powered() ?
            CONNECTED_BONUS : ModifierFunction.IDENTITY;
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        link.onRotated();
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        if (!link.network().powered()) {
            link.setActive(newStatus == RecipeLogic.Status.WORKING);
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(ChemicalDisplay.connection(link, syncManager));
        return widgets;
    }
}
