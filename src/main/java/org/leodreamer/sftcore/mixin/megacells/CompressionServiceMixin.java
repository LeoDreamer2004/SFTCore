package org.leodreamer.sftcore.mixin.megacells;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import gripe._90.megacells.misc.CompressionOverride;
import gripe._90.megacells.misc.CompressionService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Mixin(value = CompressionService.class, remap = false)
public class CompressionServiceMixin {

    @Unique
    private static Map<List<CraftingRecipe>, Map<Item, List<CraftingRecipe>>> sftcore$reverseRecipes;

    @WrapMethod(method = "loadRecipes")
    private static void sftcore$scopeRecipeIndex(
        RecipeManager recipeManager, RegistryAccess access, Operation<Void> original
    ) {
        sftcore$reverseRecipes = new IdentityHashMap<>();
        try {
            original.call(recipeManager, access);
        } finally {
            sftcore$reverseRecipes = null;
        }
    }

    @WrapOperation(
        method = "isIrreversible",
        at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;")
    )
    private static Iterator<CraftingRecipe> sftcore$findReverseCandidates(
        List<CraftingRecipe> candidates, Operation<Iterator<CraftingRecipe>> original,
        CraftingRecipe recipe, List<CraftingRecipe> recipes, List<CompressionOverride> overrides, RegistryAccess access
    ) {
        if (sftcore$reverseRecipes == null) {
            return original.call(candidates);
        }
        var index = sftcore$reverseRecipes.computeIfAbsent(candidates, CompressionServiceMixin::sftcore$indexInputs);
        var output = recipe.getResultItem(access).getItem();
        return index.getOrDefault(output, List.of()).iterator();
    }

    @Unique
    private static Map<Item, List<CraftingRecipe>> sftcore$indexInputs(List<CraftingRecipe> recipes) {
        var index = new IdentityHashMap<Item, List<CraftingRecipe>>();
        for (var recipe : recipes) {
            var ingredients = recipe.getIngredients();
            if (ingredients.isEmpty()) {
                continue;
            }
            var seenItems = new HashSet<Item>();
            for (var stack : ingredients.getFirst().getItems()) {
                var item = stack.getItem();
                if (seenItems.add(item)) {
                    index.computeIfAbsent(item, ignored -> new ArrayList<>()).add(recipe);
                }
            }
        }
        return index;
    }
}
