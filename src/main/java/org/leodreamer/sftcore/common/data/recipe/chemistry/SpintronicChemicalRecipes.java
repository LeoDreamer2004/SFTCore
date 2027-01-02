package org.leodreamer.sftcore.common.data.recipe.chemistry;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dustTiny;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MIXER_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class SpintronicChemicalRecipes {

    private SpintronicChemicalRecipes() {}

    public static void init(RecipeOutput provider) {
        thinFilms(provider);
        siloxanes(provider);
        packaging(provider);
    }

    private static void thinFilms(RecipeOutput provider) {
        COUPLING_RECIPES.recipeBuilder(ACETYLACETONE.getId())
            .inputFluids(Acetone, 1000)
            .inputFluids(MethylAcetate, 1000)
            .outputFluids(ACETYLACETONE.getFluid(1000))
            .outputFluids(Methanol.getFluid(1000))
            .duration(240).EUt(VA[UV]).save(provider);

        // The tunnel barrier and magnetic film use the same ligand but separate deposition baths.
        chelate(provider, Magnesia, MAGNESIUM_ACETYLACETONATE);
        chelate(provider, MAGNETARIUM_OXIDE, MAGNETARIUM_ACETYLACETONATE);

        MIXER_RECIPES.recipeBuilder(SPIN_POLARIZED_INK.getId())
            .inputItems(dust, Cobalt, 2)
            .inputItems(dustTiny, Ruthenium)
            .inputFluids(MAGNETARIUM_ACETYLACETONATE, 500)
            .inputFluids(PEDOT_PSS, 500)
            .outputFluids(SPIN_POLARIZED_INK.getFluid(1000))
            .duration(200).EUt(VA[UHV]).save(provider);

        CHEMICAL_RECIPES.recipeBuilder(MAGNETARIUM_PHOTORESIST.getId())
            .inputFluids(PHOTORESIST, 750)
            .inputFluids(MAGNETARIUM_ACETYLACETONATE, 200)
            .inputFluids(F4TCNQ, 50)
            .outputFluids(MAGNETARIUM_PHOTORESIST.getFluid(1000))
            .duration(240).EUt(VA[UHV]).save(provider);
    }

    private static void chelate(RecipeOutput provider, MaterialRegistryEntry oxide, MaterialRegistryEntry solution) {
        CHEMICAL_RECIPES.recipeBuilder(solution.getId())
            .inputItems(dust, oxide, 2)
            .inputFluids(ACETYLACETONE, 2000)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 500)
            .outputFluids(solution.getFluid(1000))
            .outputFluids(Water.getFluid(1000))
            .duration(200).EUt(VA[UV]).save(provider);
    }

    private static void siloxanes(RecipeOutput provider) {
        // Recover the ethanol during condensation so the two modules can share a closed loop.
        SUBSTITUTION_RECIPES.recipeBuilder(DIMETHYLDIETHOXYSILANE.getId())
            .inputFluids(Dimethyldichlorosilane, 1000)
            .inputFluids(Ethanol, 2000)
            .outputFluids(DIMETHYLDIETHOXYSILANE.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(2000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        POLYMERIZATION_RECIPES.recipeBuilder(SILOXANE_SOL.getId())
            .inputFluids(DIMETHYLDIETHOXYSILANE, 1000)
            .inputFluids(DistilledWater, 1000)
            .outputFluids(SILOXANE_SOL.getFluid(1000))
            .outputFluids(Ethanol.getFluid(2000))
            .duration(240).EUt(VA[UV]).save(provider);

        MIXER_RECIPES.recipeBuilder(SPIN_ON_GLASS.getId())
            .inputItems(dust, SiliconDioxide, 3)
            .inputFluids(SILOXANE_SOL, 500)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 500)
            .outputFluids(SPIN_ON_GLASS.getFluid(1000))
            .duration(160).EUt(VA[UV]).save(provider);

        MIXER_RECIPES.recipeBuilder(INDEX_MATCHING_GEL.getId())
            .inputFluids(SILOXANE_SOL, 500)
            .inputFluids(GERMANOSILICATE_SOL, 500)
            .outputFluids(INDEX_MATCHING_GEL.getFluid(1000))
            .duration(120).EUt(VA[UV]).save(provider);
    }

    private static void packaging(RecipeOutput provider) {
        MIXER_RECIPES.recipeBuilder(ANISOTROPIC_CONDUCTIVE_ADHESIVE.getId())
            .inputItems(dust, Nickel, 2)
            .inputItems(dust, Gold)
            .inputFluids(Epoxy, 4 * L)
            .inputFluids(DIELECTRIC_INK, 500)
            .outputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE.getFluid(1000))
            .duration(180).EUt(VA[UV]).save(provider);

        MIXER_RECIPES.recipeBuilder(NANOSILVER_PASTE.getId())
            .inputItems(dust, Silver, 4)
            .inputItems(dustTiny, Palladium)
            .inputFluids(ETHYLENE_GLYCOL, 250)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 250)
            .outputFluids(NANOSILVER_PASTE.getFluid(500))
            .duration(240).EUt(VA[UV]).save(provider);

        MIXER_RECIPES.recipeBuilder(DIAMOND_THERMAL_PASTE.getId())
            .inputItems(dust, Diamond)
            .inputItems(dust, Sapphire, 3)
            .inputFluids(PFPE, 750)
            .inputFluids(SiliconeRubber, 2 * L)
            .outputFluids(DIAMOND_THERMAL_PASTE.getFluid(1000))
            .duration(160).EUt(VA[UV]).save(provider);
    }
}
