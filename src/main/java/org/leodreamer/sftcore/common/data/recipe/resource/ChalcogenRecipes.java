package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;

public final class ChalcogenRecipes {

    private ChalcogenRecipes() {}

    public static void init(RecipeOutput provider) {
        anodeSlime(provider);
        selenium(provider);
        tellurium(provider);
    }

    private static void anodeSlime(RecipeOutput provider) {
        // Preserve direct smelting's copper yield without letting refined copper re-enter the process.
        flashSmelt(provider, Chalcopyrite, 2, 8);
        flashSmelt(provider, Bornite, 1, 6);
        flashSmelt(provider, Chalcocite, 0, 5);

        SFTRecipeBuilder.of("blister_copper_refining", ELECTROLYZER_RECIPES)
            .inputItems(dust, BLISTER_COPPER, 16)
            .inputFluids(SulfuricAcid, 3000)
            .outputItems(dust, Copper, 16)
            .outputItems(dust, ANODE_SLIME, 4)
            .outputFluids(DilutedSulfuricAcid.getFluid(3000))
            .duration(320).EUt(VA[UV]).save(provider);

        // Match the gold and silica yield of GT's five-dust centrifuge recipe.
        SFTRecipeBuilder.of("platinum_residue_washing", CHEMICAL_BATH_RECIPES)
            .inputItems(dust, PlatinumSludgeResidue, 5)
            .inputFluids(SulfuricAcid, 3000)
            .outputItems(dust, Gold, 3)
            .outputItems(dust, SiliconDioxide, 2)
            .outputItems(dust, ANODE_SLIME, 2)
            .outputFluids(DilutedSulfuricAcid.getFluid(3000))
            .duration(240).EUt(VA[UV]).save(provider);

        // Selenium leaves in the off-gas while tellurium remains in the calcine.
        SFTRecipeBuilder.of("anode_slime_roasting", BLAST_RECIPES)
            .inputItems(dust, ANODE_SLIME, 4)
            .inputFluids(Oxygen, 8000)
            .outputItems(dust, TELLURIUM_DIOXIDE, 6)
            .outputFluids(SELENIUM_DIOXIDE.getFluid(2000))
            .blastFurnaceTemp(4500)
            .duration(320).EUt(VA[UV]).save(provider);
    }

    private static void flashSmelt(RecipeOutput provider, MaterialRegistryEntry ore, int hematite, int sulfur) {
        var recipe = SFTRecipeBuilder.of("blister_copper_from_" + ore.getName(), BLAST_RECIPES)
            .inputItems(dust, ore, 16)
            .inputFluids(Oxygen, (3 * hematite + 2 * sulfur) * 1000)
            .outputItems(dust, BLISTER_COPPER, 16)
            .outputFluids(SulfurDioxide.getFluid(sulfur * 1000));
        if (hematite > 0) {
            recipe.outputItems(dust, Hematite, hematite);
        }
        recipe.blastFurnaceTemp(3600).duration(280).EUt(VA[ZPM]).save(provider);
    }

    private static void selenium(RecipeOutput provider) {
        SFTRecipeBuilder.of("selenous_acid", MIXER_RECIPES)
            .inputFluids(SELENIUM_DIOXIDE, 2000)
            .inputFluids(Water, 2000)
            .outputFluids(SELENOUS_ACID.getFluid(2000))
            .duration(120).EUt(VA[ZPM]).save(provider);

        // Use the smelter off-gas to regenerate the electrolyte.
        SFTRecipeBuilder.of("selenium_precipitation", LARGE_CHEMICAL_RECIPES)
            .inputFluids(SELENOUS_ACID, 2000)
            .inputFluids(SulfurDioxide, 4000)
            .inputFluids(Water, 2000)
            .outputItems(dust, Selenium, 2)
            .outputFluids(SulfuricAcid.getFluid(4000))
            .duration(300).EUt(VA[UV]).save(provider);

        // Sphalerite chlorination supplies zincite alongside the germanium for phase-change alloys.
        SFTRecipeBuilder.of("zinc_selenide", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, Zincite, 4)
            .inputItems(dust, Selenium, 2)
            .inputFluids(Hydrogen, 4000)
            .outputItems(dust, ZINC_SELENIDE, 4)
            .outputFluids(Water.getFluid(2000))
            .duration(240).EUt(VA[UHV]).save(provider);
    }

    private static void tellurium(RecipeOutput provider) {
        SFTRecipeBuilder.of("sodium_tellurite_solution", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, TELLURIUM_DIOXIDE, 6)
            .inputItems(dust, SodiumHydroxide, 12)
            .inputFluids(Water, 2000)
            .outputFluids(SODIUM_TELLURITE_SOLUTION.getFluid(4000))
            .duration(200).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("tellurium_electrowinning", ELECTROLYZER_RECIPES)
            .inputFluids(SODIUM_TELLURITE_SOLUTION, 4000)
            .outputItems(dust, Tellurium, 2)
            .outputItems(dust, SodiumHydroxide, 12)
            .outputFluids(Oxygen.getFluid(4000))
            .outputFluids(Water.getFluid(2000))
            .duration(360).EUt(VA[UV]).save(provider);
    }
}
