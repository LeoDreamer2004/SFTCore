package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.ingot;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Helium;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Iron;
import static org.leodreamer.sftcore.common.data.SFTMaterials.SUB_KELVIN_COOLANT;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ADIABATIC_DEMAGNETIZATION_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LEVITATION_SMELTING_RECIPES;

/** Sub-kelvin cooling and the levitation furnace commissioning recipe. */
public final class MagneticRecipes {

    private MagneticRecipes() {}

    public static void init(RecipeOutput provider) {
        SFTRecipeBuilder.of("sub_kelvin_coolant", ADIABATIC_DEMAGNETIZATION_RECIPES)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 1000))
            .outputFluids(SUB_KELVIN_COOLANT.getFluid(1000))
            .duration(200).EUt(VA[UEV]).save(provider);

        SFTRecipeBuilder.of("iron", LEVITATION_SMELTING_RECIPES)
            .inputItems(dust, Iron).outputItems(ingot, Iron)
            .duration(200).EUt(VA[UEV]).save(provider);
    }
}
