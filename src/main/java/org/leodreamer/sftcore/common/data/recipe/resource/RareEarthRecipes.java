package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.api.optics.OpticalBand.NUV;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.PHOTOCHEMICAL_REACTION_MODULE_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.SUBSTITUTION_RECIPES;

/** Optical-grade separation branches off the same two sludges as conventional acid extraction. */
public final class RareEarthRecipes {

    private RareEarthRecipes() {}

    public static void init(RecipeOutput provider) {
        extractant(provider);
        lightRareEarths(provider);
        heavyRareEarths(provider);
    }

    private static void extractant(RecipeOutput provider) {
        SFTRecipeBuilder.of("triethyl_phosphate", CHEMICAL_RECIPES)
            .inputFluids(PhosphoricAcid, 1000)
            .inputFluids(Ethanol, 3000)
            .outputFluids(TRIETHYL_PHOSPHATE.getFluid(1000))
            .outputFluids(Water.getFluid(3000))
            .duration(160).EUt(VA[MV]).save(provider);

        SFTRecipeBuilder.of("blended_extractant", MIXER_RECIPES)
            .inputFluids(TRIETHYL_PHOSPHATE, 125)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 375)
            .outputFluids(BLENDED_EXTRACTANT.getFluid(500))
            .duration(120).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("activated_extractant", PHOTOCHEMICAL_REACTION_MODULE_RECIPES)
            .inputLight(NUV, 1)
            .inputFluids(BLENDED_EXTRACTANT, 1000)
            .outputFluids(ACTIVATED_EXTRACTANT.getFluid(1000))
            .duration(240).EUt(VA[UHV]).save(provider);

        // All three extraction lines recover 75% of the ester and its carrier solvent.
        DISTILLATION_RECIPES.recipeBuilder(SFTCore.id("rare_earth_extractant_regeneration"))
            .disableDistilleryRecipes(true)
            .inputFluids(SPENT_RARE_EARTH_EXTRACTANT, 2000)
            .outputFluids(TRIETHYL_PHOSPHATE.getFluid(375))
            .outputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(1125))
            .duration(360).EUt(VA[ZPM]).save(provider);
    }

    private static void lightRareEarths(RecipeOutput provider) {
        SFTRecipeBuilder.of("lanthanum_neodymium_leachate", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, LightRareEarthSludge, 8)
            .inputFluids(HydrochloricAcid, 2000)
            .inputFluids(HydrogenPeroxide, 1000)
            .outputItems(dust, OPTICAL_CERIA, 2)
            .outputFluids(LANTHANUM_NEODYMIUM_LEACHATE.getFluid(3000))
            .duration(320).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("lanthanum_neodymium_separation", CENTRIFUGE_RECIPES)
            .inputFluids(LANTHANUM_NEODYMIUM_LEACHATE, 3000)
            .inputFluids(ACTIVATED_EXTRACTANT, 1000)
            .outputFluids(LANTHANUM_RAFFINATE.getFluid(2000))
            .outputFluids(NEODYMIUM_EXTRACT.getFluid(2000))
            .duration(300).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("lanthanum_waveguide_sol", LARGE_CHEMICAL_RECIPES)
            .inputFluids(LANTHANUM_RAFFINATE, 2000)
            .inputFluids(Ammonia, 2000)
            .inputFluids(GERMANOSILICATE_SOL, 1000)
            .outputFluids(LANTHANUM_WAVEGUIDE_SOL.getFluid(1000))
            .outputItems(dust, AmmoniumChloride, 4)
            .duration(360).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("neodymium_stripping", SUBSTITUTION_RECIPES)
            .inputFluids(NEODYMIUM_EXTRACT, 2000)
            .inputFluids(Hydrogen, 2000)
            .outputItems(dust, Neodymium, 2)
            .outputFluids(NEODYMIUM_DOPANT.getFluid(1000))
            .outputFluids(SPENT_RARE_EARTH_EXTRACTANT.getFluid(1000))
            .duration(280).EUt(VA[UHV]).save(provider);
    }

    private static void heavyRareEarths(RecipeOutput provider) {
        SFTRecipeBuilder.of("samarium_yttrium_leachate", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, HeavyRareEarthSludge, 8)
            .inputFluids(HydrochloricAcid, 2000)
            .inputFluids(HydrogenSulfide, 1000)
            .outputItems(dust, PHOTOSENSITIVE_CADMIUM_SULFIDE, 2)
            .outputFluids(SAMARIUM_YTTRIUM_LEACHATE.getFluid(3000))
            .duration(320).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("samarium_yttrium_separation", CENTRIFUGE_RECIPES)
            .inputFluids(SAMARIUM_YTTRIUM_LEACHATE, 3000)
            .inputFluids(ACTIVATED_EXTRACTANT, 1000)
            .outputFluids(YTTRIUM_RAFFINATE.getFluid(2000))
            .outputFluids(SAMARIUM_EXTRACT.getFluid(2000))
            .duration(300).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("samarium_stripping", SUBSTITUTION_RECIPES)
            .inputFluids(SAMARIUM_EXTRACT, 2000)
            .inputFluids(Hydrogen, 3000)
            .outputItems(dust, Samarium, 3)
            .outputFluids(SAMARIUM_SENSITIZER.getFluid(1000))
            .outputFluids(SPENT_RARE_EARTH_EXTRACTANT.getFluid(1000))
            .duration(280).EUt(VA[UHV]).save(provider);
    }
}
