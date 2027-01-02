package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.client.gui.recipe.GTRecipePage;
import org.leodreamer.sftcore.integration.jei.multiblock.MultiblockCategory;

import com.gregtechceu.gtceu.integration.recipeviewer.jei.recipe.GTRecipeJEICategory;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.gui.recipes.IRecipeLayoutWithButtons;
import mezz.jei.gui.recipes.RecipeGuiGrid;
import mezz.jei.gui.recipes.RecipeGuiLogic;
import mezz.jei.gui.recipes.layouts.IRecipeLayoutList;
import mezz.jei.gui.recipes.lookups.ILookupState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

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
    private RecipeGuiGrid recipeGuiGrid;

    @Unique
    private @Nullable GTRecipePage sftcore$page;

    @Shadow
    public abstract boolean isScrolling();

    @Shadow
    public abstract IRecipeCategory<?> getSelectedRecipeCategory();

    // Use the usable recipe area after JEI has laid out the navigation bar and any search bar.
    @Inject(method = "getVisibleRecipeLayoutsWithButtons", at = @At("HEAD"))
    private void sftcore$prepareLayout(
        CallbackInfoReturnable<?> cir, @Local(argsOnly = true) ImmutableSize2i availableSize
    ) {
        var category = getSelectedRecipeCategory();
        if (!(category instanceof GTRecipeJEICategory) || isScrolling()) {
            sftcore$page = null;
        }
        if (
            category instanceof MultiblockCategory preview && preview.fit(availableSize.height()) &&
                preview == cachedRecipeCategory
        ) {
            // RecipeLayout snapshots width and height in its constructor.
            cachedRecipeLayoutsWithButtons = null;
        }
    }

    // JEI has already restored the recipe anchor when switching out of scrolling mode.
    @WrapOperation(
        method = "getVisibleRecipeLayoutsWithButtons",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/gui/recipes/lookups/ILookupState;getVisible(Lmezz/jei/gui/recipes/layouts/IRecipeLayoutList;)Ljava/util/List;"
        )
    )
    private List<IRecipeLayoutWithButtons<?>> sftcore$visibleRecipes(
        ILookupState state, IRecipeLayoutList recipes, Operation<List<IRecipeLayoutWithButtons<?>>> original,
        @Local(argsOnly = true) ImmutableSize2i availableSize
    ) {
        if (!(cachedRecipeCategory instanceof GTRecipeJEICategory) || recipes.size() == 0) {
            sftcore$page = null;
            return original.call(state, recipes);
        }
        int height = availableSize.height();
        int columns = recipeGuiGrid.columns();
        int anchor = state.getRecipeIndex();
        if (sftcore$page == null || !sftcore$page.matches(recipes, height, columns, anchor)) {
            sftcore$page = new GTRecipePage(recipes, height, columns, anchor);
        }
        recipeGuiGrid = sftcore$page.grid();
        state.setRecipesPerPage(recipeGuiGrid.recipesPerPage());
        return sftcore$page.visible();
    }

    @WrapOperation(
        method = "nextPage",
        at = @At(value = "INVOKE", target = "Lmezz/jei/gui/recipes/lookups/ILookupState;nextPage()Z")
    )
    private boolean sftcore$nextPage(ILookupState state, Operation<Boolean> original) {
        return sftcore$page == null ? original.call(state) : sftcore$page.next(state);
    }

    @WrapOperation(
        method = "previousPage",
        at = @At(value = "INVOKE", target = "Lmezz/jei/gui/recipes/lookups/ILookupState;previousPage()Z")
    )
    private boolean sftcore$previousPage(ILookupState state, Operation<Boolean> original) {
        return sftcore$page == null ? original.call(state) : sftcore$page.previous(state);
    }

    @ModifyReturnValue(method = "getPageIndex", at = @At("RETURN"))
    private int sftcore$pageIndex(int original) {
        return sftcore$page == null ? original : sftcore$page.pageIndex();
    }

    @ModifyReturnValue(method = "getPageCount", at = @At("RETURN"))
    private int sftcore$pageCount(int original) {
        return sftcore$page == null ? original : sftcore$page.pageCount();
    }

    @ModifyReturnValue(method = "getPageString", at = @At("RETURN"))
    private String sftcore$pageRange(String original) {
        return sftcore$page == null || sftcore$page.pageCount() == 1 ? original : sftcore$page.range();
    }
}
