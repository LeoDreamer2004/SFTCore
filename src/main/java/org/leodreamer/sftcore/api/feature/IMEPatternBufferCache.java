package org.leodreamer.sftcore.api.feature;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IMEPatternBufferCache {

    int sftcore$getSlotCount();

    boolean sftcore$hasInternalContent(int slot);

    @Nullable
    GTRecipe sftcore$getCachedRecipe(int slot);

    void sftcore$setCachedRecipe(int slot, GTRecipe recipe);

    void sftcore$clearCachedRecipe(int slot);

    @Nullable
    RecipeHandlerList sftcore$getSlotHandler(int slot);
}
