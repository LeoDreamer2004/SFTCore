package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.core.Direction;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChemicalProcessMachine extends WorkableElectricMultiblockMachine {

    final ChemicalLink link = attachTrait(new ChemicalLink());

    public ChemicalProcessMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public boolean isRecipeLogicAvailable() {
        return super.isRecipeLogicAvailable() && link.network().powered();
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        return isRecipeLogicAvailable() && super.beforeWorking(recipe);
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        link.onRotated();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(ChemicalDisplay.connection(link, syncManager));
        return widgets;
    }
}
