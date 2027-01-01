package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;

public final class ScandiumRecipes {

    private ScandiumRecipes() {}

    public static void init(RecipeOutput provider) {
        extraction(provider);
        refining(provider);
        piezoelectricCeramic(provider);
    }

    private static void extraction(RecipeOutput provider) {
        // Two bauxite batches still return all their salt, trading the Nd/Cr rolls for scandium.
        SFTRecipeBuilder.of("bauxite_slag_leaching", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, BauxiteSlag, 16)
            .inputFluids(HydrochloricAcid, 8000)
            .outputItems(dust, Salt, 16)
            .outputFluids(SCANDIUM_LEACHATE.getFluid(8000))
            .duration(320).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("scandium_extraction", CENTRIFUGE_RECIPES)
            .inputFluids(SCANDIUM_LEACHATE, 8000)
            .inputFluids(BLENDED_EXTRACTANT, 1000)
            .outputFluids(SCANDIUM_EXTRACT.getFluid(5000))
            .outputFluids(DilutedHydrochloricAcid.getFluid(4000))
            .duration(360).EUt(VA[UV]).save(provider);

        // Distilling the raffinate supplies the water for stripping and returns 2 B of acid.
        SFTRecipeBuilder.of("scandium_precipitation", LARGE_CHEMICAL_RECIPES)
            .inputFluids(SCANDIUM_EXTRACT, 5000)
            .inputFluids(Ammonia, 6000)
            .inputFluids(Water, 2000)
            .outputItems(dust, SCANDIUM_HYDROXIDE, 14)
            .outputItems(dust, AmmoniumChloride, 12)
            .outputFluids(SPENT_RARE_EARTH_EXTRACTANT.getFluid(1000))
            .duration(240).EUt(VA[ZPM]).save(provider);
    }

    private static void refining(RecipeOutput provider) {
        SFTRecipeBuilder.of("scandia_calcination", BLAST_RECIPES)
            .inputItems(dust, SCANDIUM_HYDROXIDE, 14)
            .outputItems(dust, SCANDIUM_OXIDE, 5)
            .outputFluids(Steam.getFluid(3000))
            .blastFurnaceTemp(3600)
            .duration(200).EUt(VA[LuV]).save(provider);

        // Six quicklime and twelve ammonium chloride feed three rounds of GT's Solvay recovery.
        SFTRecipeBuilder.of("scandium_reduction", BLAST_RECIPES)
            .inputItems(dust, SCANDIUM_OXIDE, 5)
            .inputItems(dust, Calcium, 3)
            .inputFluids(Argon, 1000)
            .outputItems(dust, Scandium, 2)
            .outputItems(dust, Quicklime, 6)
            .blastFurnaceTemp(7200)
            .duration(400).EUt(VA[UV]).save(provider);
    }

    private static void piezoelectricCeramic(RecipeOutput provider) {
        // Circuits 1 and 2 already smelt aluminium dust in the blast furnace.
        SFTRecipeBuilder.of("aluminium_scandium_nitride", BLAST_RECIPES)
            .circuitMeta(3)
            .inputItems(dust, Aluminium, 3)
            .inputItems(dust, Scandium)
            .inputFluids(Nitrogen, 4000)
            .outputItems(dust, ALUMINIUM_SCANDIUM_NITRIDE, 8)
            .blastFurnaceTemp(7200)
            .duration(320).EUt(VA[UV]).save(provider);
    }
}
