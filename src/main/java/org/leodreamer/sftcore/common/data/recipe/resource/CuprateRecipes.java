package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.FieldProfile;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BLAST_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_RECIPES;
import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalBand.VIS;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LEVITATION_SMELTING_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.PULSED_PHASE_TRANSITION_RECIPES;

public final class CuprateRecipes {

    private CuprateRecipes() {}

    public static void init(RecipeOutput provider) {
        // Enriched naquadah waste already supplies barium sulfide as a byproduct.
        SFTRecipeBuilder.of("barite_reduction", BLAST_RECIPES)
            .inputItems(dust, Barite, 6)
            .inputItems(dust, Carbon, 4)
            .outputItems(dust, BariumSulfide, 2)
            .outputFluids(CarbonMonoxide.getFluid(4000))
            .blastFurnaceTemp(3600)
            .duration(240).EUt(VA[ZPM]).save(provider);

        // Ordinary water and carbon dioxide alone also match GT's formic acid recipe.
        SFTRecipeBuilder.of("barium_carbonate", CHEMICAL_RECIPES)
            .inputItems(dust, BariumSulfide, 2)
            .inputFluids(CarbonDioxide, 1000)
            .inputFluids(DistilledWater, 1000)
            .outputItems(dust, BARIUM_CARBONATE, 5)
            .outputFluids(HydrogenSulfide.getFluid(1000))
            .duration(160).EUt(VA[HV]).save(provider);

        // Return the carbon dioxide to carbonation. Send one in four batches to Gd-211 synthesis.
        SFTRecipeBuilder.of("barium_cuprate", BLAST_RECIPES)
            .inputItems(dust, BARIUM_CARBONATE, 5)
            .inputItems(dust, CupricOxide, 2)
            .outputItems(dust, BARIUM_CUPRATE, 4)
            .outputFluids(CarbonDioxide.getFluid(1000))
            .blastFurnaceTemp(7200)
            .duration(240).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("gadolinium_211_precursor", BLAST_RECIPES)
            .inputItems(dust, BARIUM_CUPRATE, 4)
            .inputItems(dust, Gadolinium, 2)
            .inputFluids(Oxygen, 3000)
            .outputItems(dust, GADOLINIUM_211_PRECURSOR, 9)
            .blastFurnaceTemp(10800)
            .duration(480).EUt(VA[UHV]).save(provider);

        // Only the phase formed without a crucible is suitable for the superconducting melt.
        SFTRecipeBuilder.of("gadolinium_211", LEVITATION_SMELTING_RECIPES)
            .magneticField(FieldProfile.GRADIENT, 6)
            .minimumLight(IR, 16)
            .inputItems(dust, GADOLINIUM_211_PRECURSOR, 9)
            .outputItems(dust, GADOLINIUM_211, 9)
            .duration(600).EUt(VA[UEV]).save(provider);

        SFTRecipeBuilder.of("asterium_gadolinium_cuprate", PULSED_PHASE_TRANSITION_RECIPES)
            .minimumLight(VIS, 16)
            .inputItems(dust, GADOLINIUM_211, 9)
            .inputItems(dust, BARIUM_CUPRATE, 12)
            .inputItems(dust, CupricOxide, 4)
            .inputItems(dust, ASTERIUM)
            .inputFluids(Oxygen, 1000)
            .outputFluids(ASTERIUM_GADOLINIUM_CUPRATE.getFluid(27 * L))
            .duration(3600).EUt(VA[UEV]).save(provider);
    }
}
