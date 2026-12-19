package org.leodreamer.sftcore.mixin.gregtech.xei;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.integration.recipeviewer.jei.recipe.GTRecipeJEICategory;

import mezz.jei.api.recipe.category.IRecipeCategory;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = GTRecipeJEICategory.class, remap = false)
public abstract class GTRecipeJEICategoryMixin implements IRecipeCategory<GTRecipe> {

    @Override
    public boolean needsRecipeBorder() {
        return false;
    }
}
