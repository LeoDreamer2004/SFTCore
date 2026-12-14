package org.leodreamer.sftcore.mixin.jei;

import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import thelm.packagedauto.api.IFluidStackWrapper;
import thelm.packagedauto.integration.jei.FluidPackageManagerPlugin;
import thelm.packagedauto.integration.jei.PackagedAutoJEIPlugin;

import java.util.Arrays;

@Pseudo
@Mixin(value = PackagedAutoJEIPlugin.class, remap = false)
public abstract class PackagedAutoPluginMixin {

    @ModifyArg(
        method = "registerCategories",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/registration/IRecipeCategoryRegistration;addRecipeCategories([Lmezz/jei/api/recipe/category/IRecipeCategory;)V"
        ), index = 0
    )
    private IRecipeCategory<?>[] sftcore$removeFluidCategories(IRecipeCategory<?>[] categories) {
        return Arrays.stream(categories)
            .filter(category -> category.getRecipeType().getRecipeClass() != IFluidStackWrapper.class)
            .toArray(IRecipeCategory[]::new);
    }

    @WrapWithCondition(
        method = "registerAdvanced",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/registration/IAdvancedRegistration;addRecipeManagerPlugin(Lmezz/jei/api/recipe/advanced/IRecipeManagerPlugin;)V"
        )
    )
    private boolean sftcore$skipFluidRecipeManager(IAdvancedRegistration registration, IRecipeManagerPlugin plugin) {
        return !(plugin instanceof FluidPackageManagerPlugin);
    }

    @WrapOperation(
        method = "registerRecipeCatalysts",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/registration/IRecipeCatalystRegistration;addRecipeCatalyst(Lnet/minecraft/world/item/ItemStack;[Lmezz/jei/api/recipe/RecipeType;)V"
        )
    )
    private void sftcore$registerUsefulCatalysts(
        IRecipeCatalystRegistration registration, ItemStack ingredient, RecipeType<?>[] recipeTypes,
        Operation<Void> original
    ) {
        var retained = Arrays.stream(recipeTypes).filter(type -> type.getRecipeClass() != IFluidStackWrapper.class)
            .toArray(RecipeType[]::new);
        if (retained.length != 0) {
            original.call(registration, ingredient, retained);
        }
    }
}
