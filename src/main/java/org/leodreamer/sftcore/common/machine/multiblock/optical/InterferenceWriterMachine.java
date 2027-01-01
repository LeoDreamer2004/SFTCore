package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@DataGenScanned
public final class InterferenceWriterMachine extends OpticalWorkableMachine implements OpticalProcess {

    @RegisterLanguage("Arms synchronized")
    private static final String SYNCED = "sftcore.optics.writer.synced";
    @RegisterLanguage("Arms out of sync")
    private static final String UNSYNCED = "sftcore.optics.writer.unsynced";

    public InterferenceWriterMachine(BlockEntityCreationInfo info) {
        super(info, new ArmLogic());
    }

    private boolean armsSynchronized() {
        var inputs = getOpticalPorts().getInputs();
        if (inputs.size() != 2) {
            return false;
        }
        var left = inputs.getFirst().beam();
        var right = inputs.getLast().beam();
        return left != null && right != null && left.light().band() == right.light().band() &&
            left.light().flux() == right.light().flux();
    }

    @Override
    public @Nullable GTRecipe fullModifyRecipe(GTRecipe recipe) {
        return armsSynchronized() ? super.fullModifyRecipe(recipe) : null;
    }

    @Override
    public void supplyChanged() {
        if (recipeLogic.isWorking() && !armsSynchronized()) {
            // The controller and Jade already show the arm state on a dedicated line.
            recipeLogic.setWaiting(null);
        }
        super.supplyChanged();
    }

    @Override
    public Component getProcessStatus() {
        return armStatus(armsSynchronized());
    }

    private static Component armStatus(boolean synced) {
        return Component.translatable(synced ? SYNCED : UNSYNCED);
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var synced = new BooleanSyncValue(this::armsSynchronized);
        syncManager.syncValue("armsSynchronized", synced);
        widgets.addFirst(Text.dynamic(() -> armStatus(synced.getBoolValue())).asWidget());
        return widgets;
    }

    private static final class ArmLogic extends SFTRecipeLogic {

        private boolean synchronizedInputs() {
            return ((InterferenceWriterMachine) getMachine()).armsSynchronized();
        }

        // GT can restart a cached recipe without applying modifiers again.
        @Override
        protected ActionResult checkRecipe(GTRecipe recipe) {
            return synchronizedInputs() ? super.checkRecipe(recipe) : ActionResult.FAIL_NO_REASON;
        }

        // onWorking runs after tick IO. Pause here so neither EU nor progress changes.
        @Override
        public void handleRecipeWorking() {
            if (synchronizedInputs()) {
                super.handleRecipeWorking();
            } else if (!isWaiting()) {
                setWaiting(null);
            }
        }
    }
}
