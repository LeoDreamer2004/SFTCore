package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.api.recipe.content.MapChemicalStackIngredient;

import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager;

import mekanism.api.chemical.ChemicalStack;

import java.util.List;

public final class SFTRecipeLookupIngredients {

    private SFTRecipeLookupIngredients() {}

    public static void init() {
        MapIngredientTypeManager.registerMapIngredient(
            ChemicalStack.class,
            stack -> List.of(new MapChemicalStackIngredient(stack.getChemical()))
        );
    }
}
