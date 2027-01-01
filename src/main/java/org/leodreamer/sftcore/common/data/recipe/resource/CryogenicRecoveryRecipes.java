package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.GTMaterials.Helium;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.CRYOGENIC_RECOVERY_RECIPES;

public final class CryogenicRecoveryRecipes {

    private CryogenicRecoveryRecipes() {}

    public static void copyFrom(GTRecipeBuilder freezer, RecipeOutput provider) {
        var recovery = CRYOGENIC_RECOVERY_RECIPES.copyFrom(freezer).id(SFTCore.id(freezer.id.getPath()));
        var liquidHelium = RecipeHelper.makeFluidIngredient(Helium.getFluid(FluidStorageKeys.LIQUID, 1));
        var coolant = recovery.input.getOrDefault(FluidRecipeCapability.CAP, List.of()).stream()
            .filter(input -> input.chance() > 0)
            .filter(input -> ((SizedFluidIngredient) input.content()).ingredient().equals(liquidHelium))
            .findFirst().orElse(null);
        var batch = ContentModifier.multiplier(coolant == null ? 3 : 2);

        // Two runs share one coolant charge. GTM's normal gas output then returns the entire charge.
        for (var side : List.of(recovery.input, recovery.output)) {
            side.forEach(
                (cap, entries) -> entries.replaceAll(
                    entry -> entry == coolant ? entry : SFTRecipeBuilder.scaleIngredient(cap, entry, batch)
                )
            );
        }
        recovery.save(provider);
    }
}
