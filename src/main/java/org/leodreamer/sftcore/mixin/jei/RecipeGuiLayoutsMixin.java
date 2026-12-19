package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.client.gui.recipe.GTRecipePage;

import net.minecraft.MethodsReturnNonnullByDefault;

import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.recipes.IRecipeLayoutWithButtons;
import mezz.jei.gui.recipes.RecipeGuiGrid;
import mezz.jei.gui.recipes.RecipeGuiLayouts;
import mezz.jei.gui.recipes.RecipeGuiScrollState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeGuiLayouts.class, remap = false)
public abstract class RecipeGuiLayoutsMixin {

    @Shadow
    @Final
    private List<IRecipeLayoutWithButtons<?>> recipeLayoutsWithButtons;

    @Inject(method = "updateLayout", at = @At("RETURN"))
    private void sftcore$alignRows(
        ImmutableRect2i recipeLayoutsArea, RecipeGuiGrid grid,
        @Nullable RecipeGuiScrollState scrollState, CallbackInfo ci
    ) {
        if (scrollState == null) {
            GTRecipePage.align(recipeLayoutsArea, grid.columns(), recipeLayoutsWithButtons);
        }
    }
}
