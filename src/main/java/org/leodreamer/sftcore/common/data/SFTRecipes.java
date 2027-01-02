package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.common.data.recipe.chemistry.*;
import org.leodreamer.sftcore.common.data.recipe.component.ComponentRecipes;
import org.leodreamer.sftcore.common.data.recipe.electronics.*;
import org.leodreamer.sftcore.common.data.recipe.integration.*;
import org.leodreamer.sftcore.common.data.recipe.machine.*;
import org.leodreamer.sftcore.common.data.recipe.resource.*;

import net.minecraft.data.recipes.RecipeOutput;

public final class SFTRecipes {

    private SFTRecipes() {}

    public static void init(RecipeOutput provider) {
        BasicResourceRecipes.init(provider);
        GreenhouseRecipes.init(provider);
        ExtractionRecipes.init(provider);
        OreProcessingRecipes.init(provider);
        ElementRecipes.init(provider);
        RareEarthRecipes.init(provider);
        ScandiumRecipes.init(provider);
        ChalcogenRecipes.init(provider);
        SpecialtyElementRecipes.init(provider);
        CuprateRecipes.init(provider);
        MagnetariumRecipes.init(provider);
        MagneticRecipes.init(provider);

        PetrochemicalRecipes.init(provider);
        PolymerRecipes.init(provider);
        AromaticPolymerRecipes.init(provider);
        ElectronicChemicalRecipes.init(provider);
        SpintronicChemicalRecipes.init(provider);
        CatalystRecipes.init(provider);
        ChemicalPlantRecipes.init(provider);

        WaferRecipes.init(provider);
        OpticalRecipes.init(provider);
        NonlinearCrystalRecipes.init(provider);
        PhotonicChipRecipes.init(provider);
        FlexibleElectronicsRecipes.init(provider);
        CircuitRecipes.init(provider);
        SpintronicCircuitRecipes.init(provider);
        PrintedCircuitRecipes.init(provider);

        ComponentRecipes.init(provider);

        CasingRecipes.init(provider);
        ControllerRecipes.init(provider);
        ChemicalPlantConstructionRecipes.init(provider);
        CircuitFabricationConstructionRecipes.init(provider);
        FusionConstructionRecipes.init(provider);
        ImplosionConstructionRecipes.init(provider);
        PhaseTransitionConstructionRecipes.init(provider);
        OpticalConstructionRecipes.init(provider);
        MagneticConstructionRecipes.init(provider);
        SpaceConstructionRecipes.init(provider);
        IOHatchRecipes.init(provider);
        FunctionalHatchRecipes.init(provider);
        WirelessRecipes.init(provider);
        CoverRecipes.init(provider);
        UtilityRecipes.init(provider);

        CreateRecipes.init(provider);
        MekanismRecipes.init(provider);
        AE2Recipes.init(provider);
        MEAutomationRecipes.init(provider);
    }
}
