package org.leodreamer.sftcore.api.feature;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import org.jetbrains.annotations.Nullable;

public interface IMEPatternBufferCache {

    int sftcore$getSlotCount();

    boolean sftcore$isSlotEmpty(int slot);

    @Nullable
    GTRecipe sftcore$getCachedRecipe(int slot);

    void sftcore$setCachedRecipe(int slot, GTRecipe recipe);

    @Nullable
    RecipeHandlerList sftcore$getSlotHandler(int slot);
}
