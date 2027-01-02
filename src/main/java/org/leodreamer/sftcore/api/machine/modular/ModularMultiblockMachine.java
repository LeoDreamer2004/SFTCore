package org.leodreamer.sftcore.api.machine.modular;

import org.leodreamer.sftcore.api.recipe.RecipeInterlock;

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

/** A working endpoint with its own hatches, recipe logic and local power switch. */
public class ModularMultiblockMachine extends WorkableElectricMultiblockMachine {

    private final ModularLink link;

    public ModularMultiblockMachine(BlockEntityCreationInfo info, ModularLink link) {
        super(info);
        this.link = attachTrait(link);
    }

    protected ModularMultiblockMachine(BlockEntityCreationInfo info, ModularLink link, RecipeLogic logic) {
        super(info, logic);
        this.link = attachTrait(link);
    }

    public final ModularNetwork getModularNetwork() {
        return link.network();
    }

    public final Map<MultiblockMachineDefinition, Integer> getConnectedModules() {
        return link.network().modules();
    }

    protected void appendModuleRequirements(MutableComponent display, GTRecipe recipe) {}

    void updateModularStatus() {
        var logic = getRecipeLogic();
        // A changed network can unlock a recipe without changing anything in the hatches.
        getRecipeVersions().inputVersion++;
        logic.markLastRecipeDirty();
        if (logic.isWorking() && !isRecipeLogicAvailable()) {
            // Pause an in-flight batch without consuming its inputs twice.
            RecipeInterlock.pause(logic, null);
        } else {
            logic.updateTickSubscription();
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
        widgets.add(ModularDisplay.connection(link, syncManager));
        return widgets;
    }
}
