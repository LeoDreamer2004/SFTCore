package org.leodreamer.sftcore.api.feature;

import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IRecipeHandlerCache {

    RecipeHandlerCache sftcore$getRecipeHandlerCache();
}
