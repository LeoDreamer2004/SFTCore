package org.leodreamer.sftcore.client.gui.recipe;

import com.gregtechceu.gtceu.integration.recipeviewer.jei.recipe.GTRecipeJEICategory;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.recipes.IRecipeLayoutWithButtons;
import mezz.jei.gui.recipes.RecipeGuiGrid;
import mezz.jei.gui.recipes.layouts.IRecipeLayoutList;
import mezz.jei.gui.recipes.lookups.ILookupState;

import java.util.ArrayDeque;
import java.util.List;

/** Paged GTM lookup. Only the current page holds layouts. Past pages keep their row boundaries. */
public final class GTRecipePage {

    private static final int GAP = 5;
    // GTRecipeViewerWidget declares coverChildrenHeight(60), even for recipes with no statistics.
    private static final int MIN_HEIGHT = 60;

    private final IRecipeLayoutList recipes;
    private final int height;
    private final int columns;
    private final int rowCount;
    private final Int2ObjectOpenHashMap<Rows> boundaries = new Int2ObjectOpenHashMap<>();

    private Rows current;
    private List<IRecipeLayoutWithButtons<?>> visible;
    private int pageIndex;
    private int pageCount;

    public GTRecipePage(IRecipeLayoutList recipes, int height, int columns, int anchor) {
        this.recipes = recipes;
        this.height = height;
        this.columns = columns;
        this.rowCount = Math.ceilDiv(recipes.size(), columns);
        // JEI exposes integer page numbers. Each unmeasured row is a provisional page until visited.
        pageCount = rowCount;
        open(Math.clamp(anchor / columns, 0, rowCount - 1), false);
        pageIndex = current.first;
    }

    public boolean matches(IRecipeLayoutList recipes, int height, int columns, int anchor) {
        return this.recipes == recipes && this.height == height && this.columns == columns &&
            anchor >= firstRecipe() && anchor < firstRecipe() + visible.size();
    }

    public RecipeGuiGrid grid() {
        return new RecipeGuiGrid(current.last - current.first + 1, columns);
    }

    public List<IRecipeLayoutWithButtons<?>> visible() {
        return visible;
    }

    public int pageIndex() {
        return pageIndex;
    }

    public int pageCount() {
        return pageCount;
    }

    public String range() {
        int first = firstRecipe() + 1;
        int last = firstRecipe() + visible.size();
        return (first == last ? Integer.toString(first) : first + "\u2013" + last) + " / " + recipes.size();
    }

    public boolean next(ILookupState state) {
        if (pageCount == 1) {
            return false;
        }
        int row = (current.last + 1) % rowCount;
        pageIndex = row == 0 ? 0 : pageIndex + 1;
        open(row, false);
        state.setRecipeIndex(firstRecipe());
        return true;
    }

    public boolean previous(ILookupState state) {
        if (pageCount == 1) {
            return false;
        }
        // Merging unseen rows changes the page count but leaves the known suffix intact.
        int pagesAfter = current.first == 0 ? 0 : pageCount - pageIndex;
        int row = current.first == 0 ? rowCount - 1 : current.first - 1;
        open(row, true);
        pageIndex = pageCount - pagesAfter - 1;
        state.setRecipeIndex(firstRecipe());
        return true;
    }

    private int firstRecipe() {
        return current.first * columns;
    }

    private void open(int row, boolean backwards) {
        var known = boundaries.get(row);
        if (known != null) {
            current = known;
            int end = Math.min((known.last + 1) * columns, recipes.size());
            visible = List.copyOf(recipes.subList(firstRecipe(), end));
            return;
        }

        // Grow from either end without crossing an existing page, including on first-to-last wrap.
        var layouts = new ArrayDeque<IRecipeLayoutWithButtons<?>>();
        int remaining = height;
        int first = row;
        int last = row;
        while (row >= 0 && row < rowCount && !boundaries.containsKey(row)) {
            int start = row * columns;
            var line = recipes.subList(start, Math.min(start + columns, recipes.size()));
            int rowHeight = rowHeight(line);
            if (!layouts.isEmpty() && rowHeight > remaining) {
                break;
            }
            if (backwards) {
                first = row;
                for (var layout : line.reversed()) {
                    layouts.addFirst(layout);
                }
            } else {
                last = row;
                layouts.addAll(line);
            }
            remaining -= rowHeight + GAP;
            if (remaining < MIN_HEIGHT) {
                break;
            }
            // On resize or history restore, fill spare space above an anchor near the end.
            if (last == rowCount - 1 && boundaries.isEmpty()) {
                backwards = true;
            }
            row = backwards ? first - 1 : last + 1;
        }
        visible = List.copyOf(layouts);
        current = new Rows(first, last);
        boundaries.put(current.first, current);
        boundaries.put(current.last, current);
        pageCount -= current.last - current.first;
    }

    public static void align(ImmutableRect2i area, int columns, List<IRecipeLayoutWithButtons<?>> layouts) {
        if (
            layouts.size() <= 1 ||
                !(layouts.getFirst().getRecipeLayout().getRecipeCategory() instanceof GTRecipeJEICategory)
        ) {
            return;
        }
        // JEI otherwise uses the first recipe's height for every row. Keep the horizontal
        // placement, and move the buttons and hit boxes together with their recipe.
        var sizes = new int[Math.ceilDiv(layouts.size(), columns)];
        int remaining = area.height() - (sizes.length - 1) * GAP;
        for (int row = 0; row < sizes.length; row++) {
            int start = row * columns;
            sizes[row] = rowHeight(layouts.subList(start, Math.min(start + columns, layouts.size())));
            remaining -= sizes[row];
        }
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

    private static int rowHeight(List<IRecipeLayoutWithButtons<?>> row) {
        int height = 0;
        for (var layout : row) {
            height = Math.max(height, layout.getRecipeLayout().getRectWithBorder().getHeight());
        }
        return height;
    }

    private record Rows(int first, int last) {}
}
