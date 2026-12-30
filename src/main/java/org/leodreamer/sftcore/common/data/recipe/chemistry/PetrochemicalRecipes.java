package org.leodreamer.sftcore.common.data.recipe.chemistry;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class PetrochemicalRecipes {

    private PetrochemicalRecipes() {}

    public static void init(RecipeOutput provider) {
        desulfurization(provider);
        petrochemicals(provider);
    }

    private static void desulfurization(RecipeOutput provider) {
        desulfurize(provider, "heavy_fuel", SulfuricHeavyFuel, HeavyFuel);
        desulfurize(provider, "light_fuel", SulfuricLightFuel, LightFuel);
        desulfurize(provider, "naphtha", SulfuricNaphtha, Naphtha);
        desulfurize(provider, "gas", SulfuricGas, RefineryGas);
    }

    private static void desulfurize(
        RecipeOutput provider, String id, MaterialRegistryEntry input, MaterialRegistryEntry output
    ) {
        SFTRecipeBuilder.of(id, DESULFURIZE_RECIPES)
            .notConsumable(dust, ActivatedCarbon, 8)
            .inputFluids(input.getFluid(32000))
            .outputItems(dust, Sulfur, 32)
            .outputFluids(output.getFluid(40000))
            .duration(900)
            .EUt(VA[HV])
            .save(provider);
    }

    private static void petrochemicals(RecipeOutput provider) {
        SFTRecipeBuilder.of("benzene_chlorination", SUBSTITUTION_RECIPES)
            .inputFluids(Benzene.getFluid(1000))
            .inputFluids(Chlorine.getFluid(2000))
            .outputFluids(Chlorobenzene.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(1000))
            .duration(30).EUt(VA[LuV]).save(provider);

        SFTRecipeBuilder.of("ethylbenzene", COUPLING_RECIPES)
            .inputFluids(Benzene.getFluid(1000))
            .inputFluids(Ethylene.getFluid(1000))
            .outputFluids(Ethylbenzene.getFluid(1000))
            .duration(60).EUt(VA[LuV]).save(provider);

        SFTRecipeBuilder.of("butane_cracking", CLEAVAGE_RECIPES)
            .inputFluids(Butane.getFluid(1000))
            .outputFluids(Ethylene.getFluid(1000))
            .outputFluids(Ethane.getFluid(1000))
            .duration(60).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("octane_aromatization", CYCLIZATION_RECIPES)
            .inputFluids(Octane.getFluid(1000))
            .outputFluids(Ethylbenzene.getFluid(1000))
            .outputFluids(Hydrogen.getFluid(8000))
            .duration(90).EUt(VA[ZPM]).save(provider);
    }
}
