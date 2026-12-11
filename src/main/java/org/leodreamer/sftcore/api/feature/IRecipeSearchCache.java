package org.leodreamer.sftcore.api.feature;

import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IRecipeSearchCache {

    @Nullable
    RecipeSearchCache sftcore$getRecipeSearchCache();
}
