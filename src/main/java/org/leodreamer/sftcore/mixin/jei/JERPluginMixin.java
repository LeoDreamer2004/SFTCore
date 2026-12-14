package org.leodreamer.sftcore.mixin.jei;

import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import jeresources.jei.JEIConfig;
import jeresources.jei.enchantment.EnchantmentCategory;
import jeresources.jei.enchantment.EnchantmentWrapper;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Pseudo
@Mixin(value = JEIConfig.class, remap = false)
public abstract class JERPluginMixin {

    @Redirect(
        method = "registerRecipes",
        at = @At(
            value = "INVOKE",
            target = "Ljeresources/jei/enchantment/EnchantmentMaker;createRecipes(Ljava/util/Collection;)Ljava/util/List;"
        )
    )
    private List<EnchantmentWrapper> sftcore$skipEnchantmentGeneration(Collection<ItemStack> itemStacks) {
        return List.of();
    }

    @WrapWithCondition(
        method = "registerRecipes",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/registration/IRecipeRegistration;addRecipes(Lmezz/jei/api/recipe/RecipeType;Ljava/util/List;)V"
        )
    )
    private boolean sftcore$registerUsefulRecipes(
        IRecipeRegistration registration, RecipeType<?> type, List<?> recipes
    ) {
        return type != JEIConfig.ENCHANTMENT_TYPE;
    }

    @ModifyArg(
        method = "registerCategories",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/registration/IRecipeCategoryRegistration;addRecipeCategories([Lmezz/jei/api/recipe/category/IRecipeCategory;)V"
        ), index = 0
    )
    private IRecipeCategory<?>[] sftcore$removeEnchantmentCategory(IRecipeCategory<?>[] categories) {
        return Arrays.stream(categories).filter(category -> !(category instanceof EnchantmentCategory))
            .toArray(IRecipeCategory[]::new);
    }

    @WrapWithCondition(
        method = "resetCategories", at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/recipe/IRecipeManager;unhideRecipeCategory(Lmezz/jei/api/recipe/RecipeType;)V"
        )
    )
    private static boolean sftcore$skipRemovedCategoryReset(IRecipeManager manager, RecipeType<?> type) {
        return type != JEIConfig.ENCHANTMENT_TYPE;
    }

    @WrapWithCondition(
        method = "hideCategories", at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/recipe/IRecipeManager;hideRecipeCategory(Lmezz/jei/api/recipe/RecipeType;)V"
        )
    )
    private static boolean sftcore$skipRemovedCategoryHide(IRecipeManager manager, RecipeType<?> type) {
        return type != JEIConfig.ENCHANTMENT_TYPE;
    }
}
