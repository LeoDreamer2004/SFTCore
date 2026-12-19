package org.leodreamer.sftcore.common.recipe.loading;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import com.google.common.collect.ForwardingMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

/** One RecipeManager.apply invocation owns both the original map and its pending GTM recipes. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class DirectRecipeMap extends ForwardingMap<ResourceLocation, JsonElement> {

    private final Map<ResourceLocation, JsonElement> recipes;
    private final Map<ResourceLocation, Pending> pending = new HashMap<>();

    public DirectRecipeMap(Map<ResourceLocation, JsonElement> recipes) {
        this.recipes = recipes;
    }

    @Override
    protected Map<ResourceLocation, JsonElement> delegate() {
        return recipes;
    }

    public RecipeOutput wrap(RecipeOutput fallback) {
        return new RecipeOutput() {

            @Override
            public Advancement.Builder advancement() {
                return fallback.advancement();
            }

            @Override
            public void accept(
                ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement,
                ICondition... conditions
            ) {
                if (advancement == null && conditions.length == 0 && recipe instanceof GTRecipe gtRecipe) {
                    var snapshot = GTRecipeSnapshot.create(gtRecipe);
                    if (snapshot != null) {
                        var marker = new JsonObject();
                        marker.addProperty("type", snapshot.recipeType.id.toString());
                        recipes.put(id, marker);
                        pending.put(id, new Pending(marker, snapshot));
                        return;
                    }
                }
                fallback.accept(id, recipe, advancement, conditions);
            }
        };
    }

    public @Nullable GTRecipe resolve(ResourceLocation id, JsonElement json) {
        var entry = pending.get(id);
        // A later writer can replace the same ID with ordinary JSON, even with identical fields.
        return entry != null && entry.marker == json ? entry.recipe : null;
    }

    private record Pending(JsonObject marker, GTRecipe recipe) {}
}
