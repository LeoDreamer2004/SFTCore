package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.recipe.condition.ChemicalModulesCondition;

import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.MapIngredientTypeManager;

import net.minecraft.world.item.Item;

import org.jetbrains.annotations.Nullable;

import java.util.List;

import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.AUTOMATED_CATALYST_MODULE;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.CHEMICAL_PLANT_RECIPES;

/** One registered recipe per process. Only a connected machine or the matching JEI view removes the cartridge pair. */
public enum AutomatedCatalysis implements GTRecipeType.ICustomRecipeLogic {

    INSTANCE;

    private static long generation = -1;
    private static List<List<AbstractMapIngredient>> keys = List.of();

    static List<List<AbstractMapIngredient>> lookupKeys() {
        long current = RecipeSearchCache.generation();
        if (generation != current) {
            keys = SFTItems.CATALYSTS.stream()
                .map(c -> MapIngredientTypeManager.getFrom(c.active().asStack(), ItemRecipeCapability.CAP))
                .toList();
            generation = current;
        }
        return keys;
    }

    static GTRecipe prepare(GTRecipe recipe) {
        var items = ItemRecipeCapability.CAP;
        var inputs = recipe.getInputContents(items);
        var outputs = recipe.getOutputContents(items);
        if (recipe.recipeType != CHEMICAL_PLANT_RECIPES.get() || inputs.isEmpty() || outputs.isEmpty()) {
            return recipe;
        }
        for (var catalyst : SFTItems.CATALYSTS) {
            int in = find(inputs, catalyst.active().get());
            int out = find(outputs, catalyst.spent().get());
            if (in == -1 || out == -1) {
                continue;
            }
            var prepared = recipe.copy();
            prepared.getInputContents(items).remove(in);
            prepared.getOutputContents(items).remove(out);
            if (prepared.getInputContents(items).isEmpty()) {
                prepared.inputs.remove(items);
            }
            if (prepared.getOutputContents(items).isEmpty()) {
                prepared.outputs.remove(items);
            }
            prepared.conditions.replaceAll(
                condition -> condition instanceof ChemicalModulesCondition required && !required.isReverse() ?
                    required.withModule(AUTOMATED_CATALYST_MODULE.get()) : condition
            );
            return prepared;
        }
        return recipe;
    }

    private static int find(List<Content> contents, Item item) {
        for (int i = 0; i < contents.size(); i++) {
            var content = contents.get(i);
            if (content.chance() <= 0 || content.chance() != content.maxChance()) {
                continue;
            }
            var ingredient = ItemRecipeCapability.CAP.of(content.content());
            if (ingredient.count() != 1) {
                continue;
            }
            var stacks = ingredient.getItems();
            if (stacks.length == 1 && stacks[0].is(item)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public @Nullable GTRecipe createCustomRecipe(IRecipeCapabilityHolder holder) {
        // Actual searches use the normal recipe index and retain the original ID for ME caches.
        return null;
    }

    @Override
    public void buildRepresentativeRecipes() {
        var type = CHEMICAL_PLANT_RECIPES.get();
        for (var category : type.getCategories()) {
            for (var recipe : List.copyOf(type.getRecipesInCategory(category))) {
                var automated = prepare(recipe);
                if (automated != recipe) {
                    automated.id = recipe.id.withPrefix("/").withSuffix("_automated");
                    type.addToCategoryMap(category, automated);
                }
            }
        }
    }
}
