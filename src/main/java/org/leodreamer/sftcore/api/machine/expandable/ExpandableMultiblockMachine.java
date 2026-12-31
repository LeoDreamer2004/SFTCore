package org.leodreamer.sftcore.api.machine.expandable;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.MutableComponent;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/** A control core or a working module with its own hatches and recipe logic. */
public class ExpandableMultiblockMachine extends WorkableElectricMultiblockMachine {

    private final ExpansionLink link;

    public ExpandableMultiblockMachine(BlockEntityCreationInfo info, ExpansionLink link) {
        super(info);
        this.link = attachTrait(link);
    }

    public final ExpansionNetwork getExpansionNetwork() {
        return link.network();
    }

    public final Map<MultiblockMachineDefinition, Integer> getConnectedModules() {
        return link.network().modules();
    }

    protected void appendModuleRequirements(MutableComponent display, GTRecipe recipe) {}

    void updateExpansionStatus() {
        var logic = getRecipeLogic();
        boolean suspendingCore = link.network().core() == this && !link.network().enabled();
        if (logic.isWorking() && !suspendingCore && !isRecipeLogicAvailable()) {
            // Pause an in-flight batch without consuming its inputs twice.
            logic.setStatus(RecipeLogic.Status.WAITING);
        } else {
            logic.updateTickSubscription();
        }
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        if (oldStatus == RecipeLogic.Status.SUSPEND || newStatus == RecipeLogic.Status.SUSPEND) {
            // GTM fires this callback before storing the new status.
            link.setCoreEnabled(newStatus != RecipeLogic.Status.SUSPEND);
        }
    }

    @Override
    public boolean isRecipeLogicAvailable() {
        return super.isRecipeLogicAvailable() && link.network().enabled();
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
        widgets.add(ExpansionDisplay.connection(link, syncManager));
        return widgets;
    }
}
