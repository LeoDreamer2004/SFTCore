package org.leodreamer.sftcore.mixin.jei;

import net.minecraft.world.item.crafting.CraftingRecipe;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.IExtendableCraftingRecipeCategory;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IJeiFuelingRecipe;
import mezz.jei.api.recipe.vanilla.IJeiGrindstoneRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.platform.IPlatformRecipeHelper;
import mezz.jei.library.plugins.vanilla.VanillaPlugin;
import mezz.jei.library.plugins.vanilla.crafting.FireworkRocketRecipeCategoryExtension;
import mezz.jei.library.plugins.vanilla.crafting.FireworkStarRecipeCategoryExtension;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = VanillaPlugin.class, remap = false)
public abstract class JEIVanillaPluginMixin {

    @Unique
    private static final String FUEL_RECIPES = "Lmezz/jei/library/plugins/vanilla/cooking/fuel/FuelRecipeMaker;getFuelRecipes(Lmezz/jei/api/runtime/IIngredientManager;)Ljava/util/List;";

    @Unique
    private @Nullable List<IJeiFuelingRecipe> sftcore$pendingFuels;

    @ModifyExpressionValue(method = "registerCategories", at = @At(value = "INVOKE", target = FUEL_RECIPES))
    private List<IJeiFuelingRecipe> sftcore$rememberFuels(List<IJeiFuelingRecipe> fuels) {
        sftcore$pendingFuels = fuels;
        return fuels;
    }

    @WrapOperation(method = "registerRecipes", at = @At(value = "INVOKE", target = FUEL_RECIPES))
    private List<IJeiFuelingRecipe> sftcore$reuseFuels(
        IIngredientManager ingredientManager, Operation<List<IJeiFuelingRecipe>> original
    ) {
        var fuels = sftcore$pendingFuels;
        sftcore$pendingFuels = null;
        return fuels != null ? fuels : original.call(ingredientManager);
    }

    @WrapWithCondition(
        method = "registerVanillaCategoryExtensions",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/recipe/category/extensions/vanilla/crafting/IExtendableCraftingRecipeCategory;addExtension(Ljava/lang/Class;Lmezz/jei/api/recipe/category/extensions/vanilla/crafting/ICraftingCategoryExtension;)V"
        )
    )
    private boolean sftcore$skipFireworkExtensions(
        IExtendableCraftingRecipeCategory craftingCategory, Class<? extends CraftingRecipe> recipeClass,
        ICraftingCategoryExtension<?> extension
    ) {
        return !(extension instanceof FireworkStarRecipeCategoryExtension ||
            extension instanceof FireworkRocketRecipeCategoryExtension);
    }

    // JEI 19.76 registers only the dynamic star and rocket lookup plugins here.
    @Inject(method = "registerAdvanced", at = @At("HEAD"), cancellable = true)
    private void sftcore$skipFireworkLookups(CallbackInfo ci) {
        ci.cancel();
    }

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
