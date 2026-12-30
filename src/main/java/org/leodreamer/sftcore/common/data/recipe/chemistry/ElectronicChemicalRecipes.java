package org.leodreamer.sftcore.common.data.recipe.chemistry;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dustTiny;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DISTILLERY_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MIXER_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class ElectronicChemicalRecipes {

    private ElectronicChemicalRecipes() {}

    public static void init(RecipeOutput provider) {
        solventsAndResists(provider);
        printingInks(provider);
        waferMaterials(provider);
    }

    private static void solventsAndResists(RecipeOutput provider) {
        SFTRecipeBuilder.of("electronic_grade_solvent", DISTILLERY_RECIPES)
            .circuitMeta(24)
            .inputFluids(Acetone.getFluid(5000))
            .outputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(4000))
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(360).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("ethylene_glycol", SUBSTITUTION_RECIPES)
            .inputFluids(Dichloroethane.getFluid(1000))
            .inputFluids(DistilledWater.getFluid(2000))
            .outputFluids(ETHYLENE_GLYCOL.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(2000))
            .duration(120).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("thiophene", CYCLIZATION_RECIPES)
            .inputItems(dust, Sulfur)
            .inputFluids(Butadiene.getFluid(1000))
            .outputFluids(THIOPHENE.getFluid(1000))
            .outputFluids(Hydrogen.getFluid(2000))
            .duration(240).EUt(VA[UV]).save(provider);

        // Return the acid to GT's acetic anhydride reactor; only ethenone needs replenishing.
        SFTRecipeBuilder.of("hydroquinone_monoacetate", SUBSTITUTION_RECIPES)
            .inputFluids(HYDROQUINONE.getFluid(1000))
            .inputFluids(AceticAnhydride.getFluid(1000))
            .outputFluids(HYDROQUINONE_MONOACETATE.getFluid(1000))
            .outputFluids(AceticAcid.getFluid(1000))
            .duration(240).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("photoresist_resin", POLYMERIZATION_RECIPES)
            .inputFluids(HYDROQUINONE_MONOACETATE.getFluid(250))
            .inputFluids(Styrene.getFluid(500))
            .inputFluids(Toluene.getFluid(1000))
            .outputFluids(PHOTORESIST_RESIN.getFluid(2000))
            .duration(360).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("photoresist", CHEMICAL_RECIPES)
            .inputFluids(PHOTORESIST_RESIN.getFluid(2000))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(1000))
            .outputFluids(PHOTORESIST.getFluid(2000))
            .outputFluids(Toluene.getFluid(1000))
            .duration(180).EUt(VA[ZPM]).save(provider);
    }

    private static void printingInks(RecipeOutput provider) {
        SFTRecipeBuilder.of("ethylenedioxythiophene", CYCLIZATION_RECIPES)
            .inputFluids(THIOPHENE.getFluid(1000))
            .inputFluids(ETHYLENE_GLYCOL.getFluid(1000))
            .outputFluids(ETHYLENEDIOXYTHIOPHENE.getFluid(1000))
            .outputFluids(Hydrogen.getFluid(4000))
            .duration(300).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("pedot_pss", POLYMERIZATION_RECIPES)
            .inputItems(dust, SodiumBisulfate)
            .inputFluids(ETHYLENEDIOXYTHIOPHENE.getFluid(250))
            .inputFluids(Styrene.getFluid(250))
            .outputFluids(PEDOT_PSS.getFluid(500))
            .duration(300).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("conductive_ink", MIXER_RECIPES)
            .inputItems(dust, Silver, 2)
            .inputItems(dust, Graphene)
            .inputFluids(PEDOT_PSS.getFluid(500))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(500))
            .outputFluids(CONDUCTIVE_INK.getFluid(1000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("hexylthiophene", COUPLING_RECIPES)
            .inputItems(dustTiny, Palladium)
            .inputFluids(THIOPHENE.getFluid(250))
            .inputFluids(Propene.getFluid(500))
            .outputFluids(HEXYLTHIOPHENE.getFluid(250))
            .duration(240).EUt(VA[UV]).save(provider);

        // Size the batch for GT's 1 B acid electrolysis recipe so one run can restart the loop.
        SFTRecipeBuilder.of("dichlorohexylthiophene", CHEMICAL_RECIPES)
            .inputFluids(HEXYLTHIOPHENE.getFluid(500))
            .inputFluids(Chlorine.getFluid(2000))
            .outputFluids(DICHLOROHEXYLTHIOPHENE.getFluid(500))
            .outputFluids(HydrochloricAcid.getFluid(1000))
            .duration(360).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("p3ht", POLYMERIZATION_RECIPES)
            .inputFluids(DICHLOROHEXYLTHIOPHENE.getFluid(250))
            .outputFluids(P3HT.getFluid(250))
            .outputFluids(Chlorine.getFluid(500))
            .duration(360).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("semiconductor_ink", MIXER_RECIPES)
            .inputFluids(P3HT.getFluid(250))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(500))
            .outputFluids(SEMICONDUCTOR_INK.getFluid(1000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("dielectric_ink", MIXER_RECIPES)
            .inputItems(dust, Barium)
            .inputItems(dust, Rutile)
            .inputFluids(FERROELECTRIC_POLYMER.getFluid(2 * L))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(750))
            .outputFluids(DIELECTRIC_INK.getFluid(1000))
            .duration(480).EUt(VA[UV]).save(provider);
    }

    private static void waferMaterials(RecipeOutput provider) {
        SFTRecipeBuilder.of("dichloromethane", SUBSTITUTION_RECIPES)
            .inputFluids(Chloromethane.getFluid(1000))
            .inputFluids(Chlorine.getFluid(2000))
            .outputFluids(DICHLOROMETHANE.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(1000))
            .duration(120).EUt(VA[LuV]).save(provider);

        SFTRecipeBuilder.of("malononitrile", SUBSTITUTION_RECIPES)
            .inputItems(dust, PotassiumCyanide, 6)
            .inputFluids(DICHLOROMETHANE.getFluid(1000))
            .outputFluids(MALONONITRILE.getFluid(1000))
            .outputItems(dust, RockSalt, 4)
            .duration(240).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("fluoranil", SUBSTITUTION_RECIPES)
            .inputFluids(HYDROQUINONE.getFluid(1000))
            .inputFluids(Fluorine.getFluid(10000))
            .outputFluids(FLUORANIL.getFluid(1000))
            .outputFluids(HydrofluoricAcid.getFluid(6000))
            .duration(360).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("f4tcnq", COUPLING_RECIPES)
            .inputFluids(FLUORANIL.getFluid(500))
            .inputFluids(MALONONITRILE.getFluid(1000))
            .outputFluids(F4TCNQ.getFluid(500))
            .outputFluids(Water.getFluid(1000))
            .duration(480).EUt(VA[UV]).save(provider);

        // Only the wafer coating needs doped P3HT. Printed components still use the base ink.
        SFTRecipeBuilder.of("doped_semiconductor_ink", MIXER_RECIPES)
            .inputFluids(SEMICONDUCTOR_INK.getFluid(1000))
            .inputFluids(F4TCNQ.getFluid(50))
            .outputFluids(DOPED_SEMICONDUCTOR_INK.getFluid(1000))
            .duration(240).EUt(VA[UV]).save(provider);

        CHEMICAL_RECIPES.recipeBuilder(GERMANOSILICATE_SOL.getId())
            .inputItems(dust, SiliconDioxide, 3)
            .inputFluids(GERMANIUM_TETRACHLORIDE, 250)
            .inputFluids(DistilledWater, 500)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 1000)
            .outputFluids(GERMANOSILICATE_SOL.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(1000))
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(360).EUt(VA[ZPM]).save(provider);
    }
}
