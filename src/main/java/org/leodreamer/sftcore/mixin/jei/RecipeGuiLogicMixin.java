package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.client.gui.recipe.GTRecipePage;
import org.leodreamer.sftcore.integration.jei.multiblock.MultiblockCategory;

import com.gregtechceu.gtceu.integration.recipeviewer.jei.recipe.GTRecipeJEICategory;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.gui.recipes.RecipeGuiGrid;
import mezz.jei.gui.recipes.RecipeGuiLogic;
import mezz.jei.gui.recipes.layouts.IRecipeLayoutList;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeGuiLogic.class, remap = false)
public abstract class RecipeGuiLogicMixin {

    @Shadow
    private @Nullable IRecipeCategory<?> cachedRecipeCategory;
    @Shadow
    private @Nullable IRecipeLayoutList cachedRecipeLayoutsWithButtons;

    @Shadow
    public abstract boolean isScrolling();

    @Shadow
    public abstract IRecipeCategory<?> getSelectedRecipeCategory();

    // Use the usable recipe area after JEI has laid out the navigation bar and any search bar.
    @Inject(method = "getVisibleRecipeLayoutsWithButtons", at = @At("HEAD"))
    private void sftcore$fitStructurePreview(
        CallbackInfoReturnable<?> cir, @Local(argsOnly = true) ImmutableSize2i availableSize
    ) {
        if (
            getSelectedRecipeCategory() instanceof MultiblockCategory preview &&
                preview.fit(availableSize.height()) && preview == cachedRecipeCategory
        ) {
            // RecipeLayout snapshots width and height in its constructor.
            cachedRecipeLayoutsWithButtons = null;
        }
    }

    @ModifyExpressionValue(
        method = "getVisibleRecipeLayoutsWithButtons",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/gui/recipes/RecipeGuiGrid;calculate(Lmezz/jei/common/util/ImmutableSize2i;Lmezz/jei/common/util/ImmutableSize2i;I)Lmezz/jei/gui/recipes/RecipeGuiGrid;"
        )
    )
    private RecipeGuiGrid sftcore$fitRecipes(
        RecipeGuiGrid grid, @Local(argsOnly = true) ImmutableSize2i availableSize
    ) {
        if (
            cachedRecipeCategory instanceof GTRecipeJEICategory && cachedRecipeLayoutsWithButtons != null &&
                !isScrolling()
        ) {
            return GTRecipePage.fit(grid, availableSize.height(), cachedRecipeLayoutsWithButtons);
        }
        return grid;
    }
}
