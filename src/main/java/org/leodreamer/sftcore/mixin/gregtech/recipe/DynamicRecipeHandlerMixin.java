package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.recipe.loading.DirectRecipeMap;

import com.gregtechceu.gtceu.data.dynamic.DynamicRecipeHandler;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = DynamicRecipeHandler.class, remap = false)
public abstract class DynamicRecipeHandlerMixin {

    @ModifyArg(
        method = "handleRecipesEarly",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/common/data/GTRecipes;recipeAddition(Lnet/minecraft/data/recipes/RecipeOutput;)V"
        )
    )
    private static RecipeOutput sftcore$wrapOutput(
        RecipeOutput output, @Local(argsOnly = true) Map<ResourceLocation, JsonElement> recipes
    ) {
        return recipes instanceof DirectRecipeMap direct ? direct.wrap(output) : output;
    }
}
