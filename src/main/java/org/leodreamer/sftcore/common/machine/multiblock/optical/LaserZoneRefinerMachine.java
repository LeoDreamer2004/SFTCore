package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;
import org.leodreamer.sftcore.common.optics.OpticalPorts;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.chance.logic.ChanceLogic;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.network.chat.Component;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import com.google.common.collect.Iterators;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;

import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LASER_ZONE_REFINER_RECIPES;

public final class LaserZoneRefinerMachine extends WorkableMultiblockMachine implements OpticalProcess, IMuiMachine {

    public static final int PARALLELS_PER_GROUP = 256;
    private static final OpticalFlux SMELTING = new OpticalFlux(OpticalBand.IR, 1, true);

    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();

    @SaveField
    @Getter
    @Setter
    private boolean batchEnabled;

    public LaserZoneRefinerMachine(BlockEntityCreationInfo info) {
        super(info, new RefiningLogic());
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        var builder = IMuiMachine.super.getPanelBuilder(data, syncManager, settings);
        return builder.rightConfigurators(
            right -> right.child(
                GTMuiWidgets.createToggleButton(
                    this::isBatchEnabled, this::setBatchEnabled,
                    GTGuiTextures.BUTTON_BATCH[0], GTGuiTextures.BUTTON_BATCH[1], "machine.gtceu.batching"
                )
            )
        );
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(getMainTextPanel(syncManager).margin(4, 2));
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

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (!super.beforeWorking(recipe)) {
            return false;
        }
        // The standard controller reports the mode selected by the automatic lookup.
        setActiveRecipeType(recipe != null && recipe.recipeType == GTRecipeTypes.FURNACE_RECIPES.get() ? 1 : 0);
        return true;
    }

    public static ModifierFunction opticalHeating(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof LaserZoneRefinerMachine refiner)) {
            return RecipeModifier.nullWrongType(LaserZoneRefinerMachine.class, machine);
        }
        var demand = requiredLight(recipe);
        if (demand == null) {
            return ModifierFunction.NULL;
        }
        var ports = refiner.opticalPorts.getInputs();
        var beam = ports.size() == 1 ? ports.getFirst().beam() : null;
        if (beam == null || !demand.accepts(beam.light().band()) || beam.light().flux() < demand.flux()) {
            var reason = Component.translatable(OpticalFlux.INPUT, demand.display());
            RecipeLogic.putFailureReason(refiner, recipe, reason);
            return ModifierFunction.cancel(reason);
        }

        int parallel = refiner.parallelAmount(recipe, beam.light().flux() / demand.flux());
        if (parallel == 0) {
            var reason = refiner.recipeLogic.getBestFailureReason();
            return reason == null ? ModifierFunction.NULL : ModifierFunction.cancel(reason);
        }

        // Each band already costs 4x more watts per unit of flux. Lock it for the whole accelerated batch.
        int groups = Math.ceilDiv(parallel, PARALLELS_PER_GROUP);
        var light = new OpticalFlux(beam.light().band(), groups * demand.flux());
        int steps = light.band().ordinal() - OpticalBand.IR.ordinal();
        return original -> {
            var copy = original.copy(ContentModifier.multiplier(parallel), false);
            copy.parallels *= parallel;
            copy.tickInputs.remove(EURecipeCapability.CAP);
            int chance = ChanceLogic.getMaxChancedValue();
            var inputs = new ArrayList<Content>(1);
            inputs.add(new Content(light, chance, chance));
            copy.tickInputs.put(OpticalRecipeCapability.CAP, inputs);
            copy.duration = Math.max(1, copy.duration >> steps);
            copy.ocLevel += steps;
            return copy;
        };
    }

    private int parallelAmount(GTRecipe recipe, int groups) {
        // Light heats a whole group. GT still limits individual operations by available inputs and output space.
        int limit = (int) Math.min(Integer.MAX_VALUE, (long) groups * PARALLELS_PER_GROUP);
        return OpticalRecipeModifiers.limitByMaterials(this, recipe, limit);
    }

    private static @Nullable OpticalFlux requiredLight(GTRecipe recipe) {
        if (recipe.recipeType == GTRecipeTypes.FURNACE_RECIPES.get()) {
            return SMELTING;
        }
        var demands = recipe.getTickInputContents(OpticalRecipeCapability.CAP);
        return demands.size() == 1 ? OpticalRecipeCapability.CAP.of(demands.getFirst().content()) : null;
    }

    private static final class RefiningLogic extends SFTRecipeLogic {

        @Override
        public Iterator<GTRecipe> searchRecipe() {
            var machine = getRLMachine();
            return Iterators.concat(
                LASER_ZONE_REFINER_RECIPES.get().searchRecipe(machine, recipe -> true),
                RefinerSmeltingRecipes.search(machine)
            );
        }
    }
}
