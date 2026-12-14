package org.leodreamer.sftcore.mixin.jei;

import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IJeiGrindstoneRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.platform.IPlatformRecipeHelper;
import mezz.jei.library.plugins.vanilla.VanillaPlugin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = VanillaPlugin.class, remap = false)
public abstract class JEIVanillaPluginMixin {

    // Skip synthetic recipe generation, not just its registration or display.
    @Redirect(
        method = "registerRecipes",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/library/plugins/vanilla/anvil/AnvilRecipeMaker;getAnvilRecipes(Lmezz/jei/api/recipe/vanilla/IVanillaRecipeFactory;Lmezz/jei/api/runtime/IIngredientManager;)Ljava/util/List;"
        )
    )
    private List<IJeiAnvilRecipe> sftcore$skipAnvilRecipes(
        IVanillaRecipeFactory vanillaRecipeFactory, IIngredientManager ingredientManager
    ) {
        return List.of();
    }

    @Redirect(
        method = "registerRecipes",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/library/plugins/vanilla/grindstone/GrindstoneRecipeMaker;getGrindstoneRecipes(Lmezz/jei/api/runtime/IIngredientManager;Lmezz/jei/common/platform/IPlatformRecipeHelper;)Ljava/util/List;"
        )
    )
    private List<IJeiGrindstoneRecipe> sftcore$skipGrindstoneRecipes(
        IIngredientManager ingredientManager, IPlatformRecipeHelper platformHelper
    ) {
        return List.of();
    }
}
