package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.crafting.Ingredient;

import net.neoforged.neoforge.common.crafting.SizedIngredient;

import static com.gregtechceu.gtceu.api.GTValues.IV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.common.data.GTBlocks.INDUSTRIAL_TNT;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ELECTRIC_IMPLOSION_RECIPES;

public final class ElectricImplosionRecipes {

    private ElectricImplosionRecipes() {}

    public static void copyFrom(GTRecipeBuilder implosion, RecipeOutput provider) {
        // GTM generates four explosive variants per material. Use only the industrial TNT variant.
        var inputs = implosion.input.get(ItemRecipeCapability.CAP);
        if (inputs == null || inputs.size() < 2 || !(inputs.getLast().content() instanceof SizedIngredient explosive)) {
            return;
        }
        var values = explosive.ingredient().getValues();
        if (
            values.length != 1 || !(values[0] instanceof Ingredient.ItemValue(var stack)) ||
                !stack.is(INDUSTRIAL_TNT.asItem())
        ) {
            return;
        }
        var electric = ELECTRIC_IMPLOSION_RECIPES.copyFrom(implosion).id(SFTCore.id(implosion.id.getPath()));
        electric.input.get(ItemRecipeCapability.CAP).removeLast();
        electric.EUt(VA[IV]).save(provider);
    }
}
