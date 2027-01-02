package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.RecipeInterlock;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalPorts;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import lombok.Getter;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.UV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.STELLAR_PUMP_RECIPES;

/** Sunlight replaces the oscillator's water feed. The beam still passes through the ordinary shutter and optics. */
@DataGenScanned
public final class StellarPumpMachine extends MercuryMachine implements OpticalDevice {

    @RegisterLanguage("Open the optical output and point it upward")
    private static final String OUTPUT = "gui.sftcore.space.open_upward_output";

    public static final int SOURCE_FLUX = 16 * OpticalFlux.SOURCE_FLUX;

    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();

    public StellarPumpMachine(BlockEntityCreationInfo info) {
        super(info, true, StellarPumpMachine::pump);
    }

    private static GTRecipe pump() {
        return SFTRecipeBuilder.of("sunlight", STELLAR_PUMP_RECIPES)
            .outputLight(OpticalBand.IR, SOURCE_FLUX)
            .EUt(VA[UV]).duration(200).build();
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        if (isFormed() && !isRemote()) {
            opticalPorts.refresh(this);
            opticsChanged();
        }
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
    public void onUnload() {
        opticalPorts.clear();
        super.onUnload();
    }

    @Override
    public boolean isRecipeLogicAvailable() {
        return super.isRecipeLogicAvailable() && canEmit();
    }

    private boolean canEmit() {
        if (opticalPorts.getOutputs().size() != 1) {
            return false;
        }
        var port = opticalPorts.getOutputs().getFirst();
        return !port.isRemoved() && port.getFrontFacing() == Direction.UP && port.isWorkingEnabled();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var ready = new BooleanSyncValue(this::canEmit);
        syncManager.syncValue("stellarOutput", ready);
        widgets.add(
            Text.lang(OUTPUT).withStyle(ChatFormatting.YELLOW)
                .asWidget().setEnabledIf(widget -> isFormed() && !ready.getBoolValue())
        );
        return widgets;
    }

    @Override
    public void opticsChanged() {
        if (isRemote()) {
            return;
        }
        if (!isRecipeLogicAvailable()) {
            opticalPorts.stopOutputs();
            if (recipeLogic.isWorking()) {
                RecipeInterlock.pause(recipeLogic, null);
            }
        }
        recipeLogic.updateTickSubscription();
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        if (newStatus != RecipeLogic.Status.WORKING) {
            opticalPorts.stopOutputs();
        }
    }

    @Override
    public boolean onWorking() {
        if (!super.onWorking() || !isRecipeLogicAvailable()) {
            return false;
        }
        var recipe = recipeLogic.getLastRecipe();
        if (recipe == null) {
            return false;
        }
        var output = opticalPorts.getOutputs().getFirst();
        var rate = recipe.getTickOutputContents(OpticalRecipeCapability.CAP).getFirst();
        var light = OpticalRecipeCapability.CAP.of(rate.content());
        if (output.getFlux() != light.flux() || output.getBand() != light.band()) {
            output.emit(OpticalBeam.source(light, getBlockPos(), Direction.UP));
        }
        return true;
    }
}
