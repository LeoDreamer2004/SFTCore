package org.leodreamer.sftcore.integration.jei.gui;

import org.leodreamer.sftcore.integration.jei.SFTJeiPlugin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;

import java.util.List;

public final class CEPatternJeiViewer {

    private CEPatternJeiViewer() {}

    public static boolean openRecipe(ResourceLocation id) {
        var runtime = SFTJeiPlugin.getRuntime();
        var level = Minecraft.getInstance().level;
        if (runtime == null || level == null) {
            return false;
        }
        var holder = level.getRecipeManager().byKey(id).orElse(null);
        if (holder == null) {
            return false;
        }
        var typeId = BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType());
        var manager = runtime.getRecipeManager();
        if (typeId != null && manager.getRecipeType(typeId).map(type -> openRecipe(runtime, id, type)).orElse(false)) {
            return true;
        }
        // Some Create categories use a different ID than the underlying recipe type.
        return manager.createRecipeCategoryLookup().includeHidden().get()
            .filter(CreateRecipeCategory.class::isInstance)
            .anyMatch(category -> openRecipe(runtime, id, category.getRecipeType()));
    }

    private static <T> boolean openRecipe(IJeiRuntime runtime, ResourceLocation id, RecipeType<T> type) {
        var manager = runtime.getRecipeManager();
        var category = manager.getRecipeCategory(type);
        var recipe = manager.createRecipeLookup(type).includeHidden().get()
            .filter(
                value -> id.equals(category.getRegistryName(value)) || category.getSourceRecipeIds(value).contains(id)
            )
            .findFirst().orElse(null);
        if (recipe == null) {
            return false;
        }
        runtime.getGuiRuntime().getRecipesGui().showRecipes(category, List.of(recipe), List.of());
        return true;
    }
}
