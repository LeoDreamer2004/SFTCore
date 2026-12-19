package org.leodreamer.sftcore.client.gui.recipe;

import com.gregtechceu.gtceu.integration.recipeviewer.jei.recipe.GTRecipeJEICategory;

import net.minecraft.MethodsReturnNonnullByDefault;

import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.recipes.IRecipeLayoutWithButtons;
import mezz.jei.gui.recipes.RecipeGuiGrid;
import mezz.jei.gui.recipes.layouts.IRecipeLayoutList;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Compact short JEI lookups without resolving the off-screen layouts of a whole machine category. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class GTRecipePage {

    private static final int GAP = 5;
    // GTRecipeViewerWidget declares coverChildrenHeight(60), even for recipes with no statistics.
    private static final int MIN_HEIGHT = 60;

    private GTRecipePage() {}

    public static RecipeGuiGrid fit(RecipeGuiGrid grid, int height, IRecipeLayoutList recipes) {
        int count = recipes.size();
        int rows = Math.ceilDiv(count, grid.columns());
        if (rows <= grid.rows() || rows > (height + GAP) / (MIN_HEIGHT + GAP)) {
            return grid;
        }
        // ModularUI normally uses the category maximum (250 px). Only change the page size
        // if the complete result fits, keeping JEI's page indices stable for longer lists.
        var sizes = measure(recipes.subList(0, count), grid.columns());
        return requiredHeight(sizes) <= height ? new RecipeGuiGrid(rows, grid.columns()) : grid;
    }

    public static void align(ImmutableRect2i area, int columns, List<IRecipeLayoutWithButtons<?>> layouts) {
        if (
            layouts.size() <= columns ||
                !(layouts.getFirst().getRecipeLayout().getRecipeCategory() instanceof GTRecipeJEICategory)
        ) {
            return;
        }
        // JEI otherwise uses the first recipe's height for every row. Keep the horizontal
        // placement, and move the buttons and hit boxes together with their recipe.
        var sizes = measure(layouts, columns);
        int remaining = area.height() - requiredHeight(sizes);
        if (remaining < 0) {
            return;
        }
        int y = area.y() + remaining / 2;
        for (int i = 0; i < layouts.size(); i++) {
            var layout = layouts.get(i);
            var rect = layout.getRecipeLayout().getRectWithBorder();
            int rowHeight = sizes[i / columns];
            layout.updateBounds(rect.getX(), y + (rowHeight - rect.getHeight()) / 2);
            if ((i + 1) % columns == 0) {
                y += rowHeight + GAP;
            }
        }
    }

    private static int[] measure(List<IRecipeLayoutWithButtons<?>> layouts, int columns) {
        var heights = new int[Math.ceilDiv(layouts.size(), columns)];
        for (int i = 0; i < layouts.size(); i++) {
            int h = layouts.get(i).getRecipeLayout().getRectWithBorder().getHeight();
            heights[i / columns] = Math.max(heights[i / columns], h);
        }
        return heights;
    }

    private static int requiredHeight(int[] heights) {
        int total = (heights.length - 1) * GAP;
        for (int height : heights) {
            total += height;
        }
        return total;
    }
}
