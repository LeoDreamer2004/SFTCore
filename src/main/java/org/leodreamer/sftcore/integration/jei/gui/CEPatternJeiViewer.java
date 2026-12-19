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

    public static void openRecipe(ResourceLocation id) {
        var runtime = SFTJeiPlugin.getRuntime();
        var level = Minecraft.getInstance().level;
        if (runtime == null || level == null) {
            return;
        }
        var holder = level.getRecipeManager().byKey(id).orElse(null);
        if (holder == null) {
            return;
        }
        var typeId = BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType());
        var manager = runtime.getRecipeManager();
        var direct = typeId == null ? null : manager.getRecipeType(typeId).orElse(null);
        if (direct != null && tryOpenRecipe(runtime, id, direct)) {
            return;
        }
        // Some Create categories use a different ID than the underlying recipe type.
        var categories = manager.createRecipeCategoryLookup().includeHidden().get()
            .filter(CreateRecipeCategory.class::isInstance).iterator();
        while (categories.hasNext()) {
            var type = categories.next().getRecipeType();
            if (!type.equals(direct) && tryOpenRecipe(runtime, id, type)) {
                return;
            }
        }
    }

    private static <T> boolean tryOpenRecipe(IJeiRuntime runtime, ResourceLocation id, RecipeType<T> type) {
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
