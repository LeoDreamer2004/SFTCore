package org.leodreamer.sftcore.common.data.recipe.chemistry;

import net.minecraft.data.recipes.RecipeOutput;

import net.neoforged.neoforge.fluids.FluidStack;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.foil;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.pipeNormalFluid;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BLAST_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_BATH_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.LARGE_CHEMICAL_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTBlocks.SINTERED_CATALYST_SUPPORT;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.ZIRCONIA;

public final class CatalystRecipes {

    private CatalystRecipes() {}

    public static void init(RecipeOutput provider) {
        BLAST_RECIPES.recipeBuilder(SINTERED_CATALYST_SUPPORT.getId())
            .inputItems(dust, ZIRCONIA, 4)
            .inputItems(dust, SiliconDioxide, 8)
            .inputItems(dust, Graphite, 2)
            .inputFluids(Oxygen, 4000)
            .outputItems(SINTERED_CATALYST_SUPPORT, 2)
            .outputFluids(CarbonDioxide.getFluid(2000))
            .blastFurnaceTemp(7200)
            .duration(400).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(CATALYST_CARTRIDGE.getId())
            .inputItems(SINTERED_CATALYST_SUPPORT)
            .inputItems(pipeNormalFluid, Titanium, 4)
            .inputItems(foil, Polybenzimidazole, 4)
            .inputFluids(SolderingAlloy.getFluid(L))
            .outputItems(CATALYST_CARTRIDGE, 4)
            .duration(240).EUt(VA[ZPM]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(ZEOLITE_CATALYST.active().getId())
            .inputItems(CATALYST_CARTRIDGE, 4)
            .inputItems(dust, Zeolite, 8)
            .inputFluids(HydrochloricAcid.getFluid(2000))
            .outputItems(ZEOLITE_CATALYST.active(), 4)
            .duration(300).EUt(VA[UV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(PALLADIUM_CATALYST.active().getId())
            .inputItems(CATALYST_CARTRIDGE, 4)
            .inputItems(dust, Graphene, 2)
            .inputItems(dust, Palladium)
            .inputFluids(Hydrogen.getFluid(2000))
            .outputItems(PALLADIUM_CATALYST.active(), 4)
            .duration(300).EUt(VA[UV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(TITANIUM_MAGNESIUM_CATALYST.active().getId())
            .inputItems(CATALYST_CARTRIDGE, 4)
            .inputItems(dust, MagnesiumChloride, 6)
            .inputFluids(TitaniumTetrachloride.getFluid(1000))
            .outputItems(TITANIUM_MAGNESIUM_CATALYST.active(), 4)
            .duration(300).EUt(VA[UV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(VANADIUM_MOLYBDENUM_CATALYST.active().getId())
            .inputItems(CATALYST_CARTRIDGE, 4)
            .inputItems(dust, Vanadium, 2)
            .inputItems(dust, Molybdenum, 2)
            .inputFluids(Oxygen.getFluid(4000))
            .outputItems(VANADIUM_MOLYBDENUM_CATALYST.active(), 4)
            .duration(300).EUt(VA[UV]).save(provider);

        regenerate(provider, ZEOLITE_CATALYST, HydrochloricAcid.getFluid(250));
        regenerate(provider, PALLADIUM_CATALYST, Hydrogen.getFluid(250));
        regenerate(
            provider, TITANIUM_MAGNESIUM_CATALYST, TitaniumTetrachloride.getFluid(50)
        );
        regenerate(provider, VANADIUM_MOLYBDENUM_CATALYST, Oxygen.getFluid(500));
    }

    private static void regenerate(RecipeOutput provider, Catalyst catalyst, FluidStack wash) {
        CHEMICAL_BATH_RECIPES.recipeBuilder(catalyst.active().getId().withPrefix("regenerate_"))
            .inputItems(catalyst.spent())
            .inputFluids(wash)
            .outputItems(catalyst.active())
            .duration(120).EUt(VA[ZPM]).save(provider);
    }
}
