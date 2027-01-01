package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** GT's lookup keeps one recipe per conflicting ingredient path. Preserve that order, then try omitted smelts. */
final class RefinerSmeltingRecipes {

    private static final Map<Item, List<GTRecipe>> MISSING = new IdentityHashMap<>();
    private static long generation = -1;

    private RefinerSmeltingRecipes() {}

    static Iterator<GTRecipe> search(IRecipeCapabilityHolder machine) {
        var furnace = GTRecipeTypes.FURNACE_RECIPES.get();
        var standard = furnace.searchRecipe(machine, recipe -> true);
        long current = RecipeSearchCache.generation();
        if (generation != current) {
            rebuild();
            generation = current;
        }
        if (MISSING.isEmpty()) {
            return standard;
        }

        LinkedHashSet<GTRecipe> candidates = null;
        for (var handler : machine.getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP)) {
            for (var content : handler.getContents()) {
                if (!(content instanceof ItemStack stack)) {
                    continue;
                }
                var extra = MISSING.get(stack.getItem());
                if (extra != null) {
                    if (candidates == null) {
                        candidates = new LinkedHashSet<>();
                        standard.forEachRemaining(candidates::add);
                    }
                    candidates.addAll(extra);
                }
            }
        }
        return candidates == null ? standard : candidates.iterator();
    }

    private static void rebuild() {
        MISSING.clear();
        var furnace = GTRecipeTypes.FURNACE_RECIPES.get();
        var cap = ItemRecipeCapability.CAP;
        for (var holder : furnace.getProxyRecipes().getOrDefault(RecipeType.SMELTING, List.of())) {
            var recipe = holder.value();
            var inputs = recipe.getInputContents(cap);
            if (inputs.size() != 1) {
                continue;
            }
            for (var stack : cap.of(inputs.getFirst().content()).getItems()) {
                if (furnace.db().find(Map.of(cap, List.of(stack)), recipe::equals) == null) {
                    MISSING.computeIfAbsent(stack.getItem(), ignored -> new ArrayList<>()).add(recipe);
                }
            }
        }
    }
}
