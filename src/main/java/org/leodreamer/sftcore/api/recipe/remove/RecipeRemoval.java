package org.leodreamer.sftcore.api.recipe.remove;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeRemovals;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class RecipeRemoval {

    public static final RecipeRemoval INSTANCE = new RecipeRemoval();

    private final Set<Item> outputs = new HashSet<>();
    private final Set<Item> inputs = new HashSet<>();
    private final Map<String, Set<Item>> modOutputs = new HashMap<>();

    private RecipeRemoval() {
        SFTRecipeRemovals.init(this);
    }

    public boolean test(ResourceLocation id, Recipe<?> recipe, HolderLookup.Provider registries) {
        if (SFTCore.MOD_ID.equals(id.getNamespace())) {
            return false;
        }

        var scopedOutputs = modOutputs.get(id.getNamespace());

        // special test for GT
        if (recipe instanceof GTRecipe gtRecipe) {
            var capability = ItemRecipeCapability.CAP;
            for (var content : gtRecipe.getOutputContents(capability)) {
                var stacks = capability.of(content.content()).getItems();
                if (stacks.length == 0) {
                    continue;
                }
                var item = stacks[0].getItem();
                if (outputs.contains(item) || scopedOutputs != null && scopedOutputs.contains(item)) {
                    return true;
                }
            }
            for (var content : gtRecipe.getInputContents(capability)) {
                var stacks = capability.of(content.content()).getItems();
                if (stacks.length == 0) {
                    continue;
                }
                var item = stacks[0].getItem();
                if (inputs.contains(item)) {
                    return true;
                }
            }
            return false;
        }

        var output = recipe.getResultItem(registries).getItem();
        if (outputs.contains(output) || scopedOutputs != null && scopedOutputs.contains(output)) {
            return true;
        }
        if (inputs.isEmpty()) {
            return false;
        }
        for (var ingredient : recipe.getIngredients()) {
            if (ingredient.isCustom()) {
                continue;
            }
            for (var value : ingredient.getValues()) {
                if (value instanceof Ingredient.ItemValue itemValue) {
                    var item = itemValue.item().getItem();
                    if (inputs.contains(item)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void output(@Nullable ItemLike item) {
        if (item != null) {
            outputs.add(item.asItem());
        }
    }

    public void output(String mod, @Nullable ItemLike item) {
        if (item != null) {
            modOutputs.computeIfAbsent(mod, ignored -> new HashSet<>()).add(item.asItem());
        }
    }

    public void input(@Nullable ItemLike item) {
        if (item != null) {
            inputs.add(item.asItem());
        }
    }
}
