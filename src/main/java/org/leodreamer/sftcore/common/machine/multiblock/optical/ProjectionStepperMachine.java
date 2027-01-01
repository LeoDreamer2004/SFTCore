package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

@DataGenScanned
public final class ProjectionStepperMachine extends OpticalWorkableMachine implements OpticalProcess {

    @RegisterLanguage("Speed: %s×")
    private static final String SPEED = "sftcore.optics.stepper.speed";

    private static final int BASE_SPEED = 100;
    private static final int MAX_SPEED = 200;
    private static final int TICKS_PER_PERCENT = 20;

    @SaveField
    private int batchSpeed = BASE_SPEED;

    public ProjectionStepperMachine(BlockEntityCreationInfo info) {
        super(info, Role.PROCESSOR);
    }

    private int nextSpeed() {
        long bonus = recipeLogic.getTotalContinuousRunningTime() / TICKS_PER_PERCENT;
        return BASE_SPEED + (int) Math.min(MAX_SPEED - BASE_SPEED, bonus);
    }

    public static ModifierFunction continuousSpeed(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof ProjectionStepperMachine stepper)) {
            return RecipeModifier.nullWrongType(ProjectionStepperMachine.class, machine);
        }
        return ModifierFunction.builder().durationMultiplier((double) BASE_SPEED / stepper.nextSpeed()).build();
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (!super.beforeWorking(recipe)) {
            return false;
        }
        // Capture the multiplier only once the candidate is accepted.
        batchSpeed = nextSpeed();
        return true;
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        if (newStatus == RecipeLogic.Status.IDLE) {
            // A cached, already accelerated recipe must not survive a cold start.
            recipeLogic.markLastRecipeDirty();
            batchSpeed = BASE_SPEED;
        }
    }

    @Override
    public Component getProcessStatus() {
        return speedLabel(currentSpeed());
    }

    private int currentSpeed() {
        return recipeLogic.isActive() ? batchSpeed : BASE_SPEED;
    }

    private static Component speedLabel(int percent) {
        return Component.translatable(SPEED, String.format(Locale.ROOT, "%.2f", percent / 100.0));
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var speed = new IntSyncValue(this::currentSpeed);
        syncManager.syncValue("batchSpeed", speed);
        widgets.addFirst(Text.dynamic(() -> speedLabel(speed.getIntValue())).asWidget());
        return widgets;
    }
}
