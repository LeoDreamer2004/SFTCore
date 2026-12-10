package org.leodreamer.sftcore.mixin.jei;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.client.recipe_viewer.type.RecipeViewerRecipeType;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Arrays;

@Mixin(value = MekanismJEI.class, remap = false)
public abstract class MekanismPluginMixin {

    @WrapWithCondition(
        method = "registerRecipes",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/client/recipe_viewer/jei/RecipeRegistryHelper;register(Lmezz/jei/api/registration/IRecipeRegistration;Lmekanism/client/recipe_viewer/type/IRecipeViewerRecipeType;Lmekanism/common/recipe/IMekanismRecipeTypeProvider;)V"
        )
    )
    private boolean sftcore$skipSmeltingRecipes(
        IRecipeRegistration registration, IRecipeViewerRecipeType<?> type, IMekanismRecipeTypeProvider<?, ?, ?> provider
    ) {
        return type != RecipeViewerRecipeType.SMELTING;
    }

    @WrapOperation(
        method = "registerCategories",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/registration/IRecipeCategoryRegistration;addRecipeCategories([Lmezz/jei/api/recipe/category/IRecipeCategory;)V"
        )
    )
    private void sftcore$registerUsefulCategories(
        IRecipeCategoryRegistration registration, IRecipeCategory<?>[] categories, Operation<Void> original
    ) {
        var retained = Arrays.stream(categories)
            .filter(category -> !category.getRecipeType().getUid().equals(RecipeViewerRecipeType.SMELTING.id()))
            .toArray(IRecipeCategory[]::new);
        if (retained.length != 0) {
            original.call(registration, (Object) retained);
        }
    }

    @ModifyArg(
        method = "registerRecipeCatalysts",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/client/recipe_viewer/jei/CatalystRegistryHelper;register(Lmezz/jei/api/registration/IRecipeCatalystRegistration;[Lmekanism/client/recipe_viewer/type/IRecipeViewerRecipeType;)V"
        ), index = 1
    )
    private IRecipeViewerRecipeType<?>[] sftcore$removeSmeltingCatalyst(IRecipeViewerRecipeType<?>[] types) {
        return Arrays.stream(types).filter(type -> type != RecipeViewerRecipeType.SMELTING)
            .toArray(IRecipeViewerRecipeType[]::new);
    }
}
