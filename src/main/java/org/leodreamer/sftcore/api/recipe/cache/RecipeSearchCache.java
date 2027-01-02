package org.leodreamer.sftcore.api.recipe.cache;

import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public final class RecipeSearchCache {

    /** Extra index keys only. Actual ingredient checks and consumption still use the machine's handlers. */
    public interface AdditionalInputs {

        void addSearchInputs(List<List<AbstractMapIngredient>> inputs);
    }

    private static final AtomicLong GENERATION = new AtomicLong();

    private long generation = -1;
    private RecipeCapability<?> capability;
    private List<List<AbstractMapIngredient>> ingredients;

    public static long generation() {
        return GENERATION.get();
    }

    public static void invalidateAll() {
        GENERATION.incrementAndGet();
    }

    public void invalidate() {
        ingredients = null;
    }

    public List<List<AbstractMapIngredient>> get(IRecipeHandler<?> handler, RecipeCapability<?> cap) {
        long current = generation();
        if (ingredients == null || capability != cap || generation != current) {
            ingredients = convert(handler, cap);
            capability = cap;
            generation = current;
        }
        return ingredients;
    }

    public static List<List<AbstractMapIngredient>> convert(IRecipeHandler<?> handler, RecipeCapability<?> cap) {
        var result = new ArrayList<List<AbstractMapIngredient>>();
        for (var ingredient : cap.compressIngredients(handler.getContents())) {
            result.add(MapIngredientTypeManager.getFrom(ingredient, cap));
        }
        return result;
    }
}
