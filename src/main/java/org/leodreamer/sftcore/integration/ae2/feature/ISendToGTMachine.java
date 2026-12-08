package org.leodreamer.sftcore.integration.ae2.feature;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import org.jetbrains.annotations.Nullable;

public interface ISendToGTMachine {

    record RecipeInfo(GTRecipeType type, int circuit) {}

    void sftcore$setGTRecipeInfo(@Nullable RecipeInfo recipeInfo);

    void sftcore$sendToGTMachine(int chooseIndex);
}
