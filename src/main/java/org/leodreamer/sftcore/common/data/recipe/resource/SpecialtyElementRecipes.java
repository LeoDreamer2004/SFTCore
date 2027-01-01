package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;

public final class SpecialtyElementRecipes {

    private SpecialtyElementRecipes() {}

    public static void init(RecipeOutput provider) {
        rubidiumAndCaesium(provider);
        gadolinium(provider);
    }

    private static void rubidiumAndCaesium(RecipeOutput provider) {
        // One formula unit of each ore. Rubidium replaces one of pollucite's two caesium atoms.
        SFTRecipeBuilder.of("alkali_ore_leaching", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, Lepidolite, 20)
            .inputItems(dust, Pollucite, 22)
            .inputFluids(HydrochloricAcid, 6000)
            .inputFluids(Hydrogen, 6000)
            .outputItems(dust, Sapphire, 15)
            .outputItems(dust, SiliconDioxide, 12)
            .outputItems(dust, LithiumChloride, 6)
            .outputFluids(HydrofluoricAcid.getFluid(2000))
            .outputFluids(ALKALI_CHLORIDE_BRINE.getFluid(7000))
            .duration(360).EUt(VA[ZPM]).save(provider);

        DISTILLATION_RECIPES.recipeBuilder(SFTCore.id("alkali_brine_concentration"))
            .disableDistilleryRecipes(true)
            .inputFluids(ALKALI_CHLORIDE_BRINE, 7000)
            .outputItems(dust, RockSalt, 2)
            .outputFluids(RUBIDIUM_CAESIUM_BRINE.getFluid(2000))
            .outputFluids(Water.getFluid(5000))
            .duration(240).EUt(VA[LuV]).save(provider);

        // GT's chloride electrolysis recovers the metals and returns chlorine to the acid loop.
        SFTRecipeBuilder.of("rubidium_caesium_separation", CENTRIFUGE_RECIPES)
            .inputFluids(RUBIDIUM_CAESIUM_BRINE, 2000)
            .inputFluids(CROWN_ETHER, 250)
            .outputItems(dust, RUBIDIUM_CHLORIDE, 2)
            .outputItems(dust, CAESIUM_CHLORIDE, 2)
            .outputFluids(Water.getFluid(2000))
            .duration(320).EUt(VA[UV]).save(provider);
    }

    private static void gadolinium(RecipeOutput provider) {
        // Divert half the usual samarium and yttrium yield into the gadolinium fraction.
        SFTRecipeBuilder.of("gadolinium_extraction", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, HeavyRareEarthSludge, 8)
            .inputFluids(HydrochloricAcid, 9000)
            .inputFluids(FormicAcid, 250)
            .outputItems(dust, Cadmium, 2)
            .outputItems(dust, Samarium, 2)
            .outputItems(dust, Yttrium)
            .outputFluids(GADOLINIUM_CHLORIDE_SOLUTION.getFluid(3000))
            .outputFluids(Water.getFluid(6000))
            .duration(360).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("gadolinium_chloride_drying", DISTILLERY_RECIPES)
            .circuitMeta(1)
            .inputFluids(GADOLINIUM_CHLORIDE_SOLUTION, 3000)
            .outputItems(dust, GADOLINIUM_CHLORIDE, 12)
            .outputFluids(Water.getFluid(3000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("gadolinium_reduction", BLAST_RECIPES)
            .inputItems(dust, GADOLINIUM_CHLORIDE, 8)
            .inputItems(dust, Calcium, 3)
            .outputItems(dust, Gadolinium, 2)
            .outputItems(dust, CalciumChloride, 9)
            .blastFurnaceTemp(5400)
            .duration(240).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("gadolinium_gallium_garnet", BLAST_RECIPES)
            .inputItems(dust, Gadolinium, 3)
            .inputItems(dust, Gallium, 5)
            .inputFluids(Oxygen, 12000)
            .outputItems(dust, GADOLINIUM_GALLIUM_GARNET, 20)
            .blastFurnaceTemp(9000)
            .duration(480).EUt(VA[UV]).save(provider);
    }
}
