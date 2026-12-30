package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.data.recipe.electronics.WaferRecipeOutput;

import com.gregtechceu.gtceu.data.recipe.misc.CircuitRecipes;

import net.minecraft.data.recipes.RecipeOutput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = CircuitRecipes.class, remap = false)
public abstract class CircuitRecipesMixin {

    @ModifyArg(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/data/recipe/misc/CircuitRecipes;waferRecipes(Lnet/minecraft/data/recipes/RecipeOutput;)V"
        )
    )
    private static RecipeOutput sftcore$includeWaferFabrication(RecipeOutput provider) {
        return new WaferRecipeOutput(provider);
    }
}
