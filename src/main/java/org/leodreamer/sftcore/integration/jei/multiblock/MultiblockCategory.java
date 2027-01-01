package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.data.lang.StructureLabels;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.integration.recipeviewer.jei.MultiblockInfoJeiCategory;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import com.google.common.collect.MapMaker;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/** JEI owns the lifetime of each display. Never keep a preview level in the category or the ingredient index. */
public final class MultiblockCategory implements IRecipeCategory<MultiblockMachineDefinition> {

    // JEI passes only the slot view to transfer handlers. Empty views compare equal, so match by identity.
    // Neither the layout nor its preview should outlive JEI's own references.
    private static final Map<IRecipeSlotsView, PreviewState> PREVIEWS = new MapMaker()
        .weakKeys().weakValues().makeMap();

    private final MultiblockInfoJeiCategory original;
    private final Map<MultiblockMachineDefinition, Map<Block, Integer>> minimumMaterials = new IdentityHashMap<>();
    private ScreenRectangle area = new ScreenRectangle(0, 0, StructurePreview.WIDTH, StructurePreview.HEIGHT);

    public MultiblockCategory(MultiblockInfoJeiCategory original) {
        this.original = original;
    }

    public static void clearPreviews() {
        PREVIEWS.clear();
        StructureStages.clear();
    }

    public boolean fit(int availableHeight) {
        // JEI expands the recipe area horizontally. Preserve native item size and page the lists vertically.
        int height = Math.clamp(availableHeight, 1, StructurePreview.HEIGHT);
        if (height == area.height()) {
            return false;
        }
        int width = Math.ceilDiv(StructurePreview.WIDTH * height, Math.max(height, StructurePreview.MIN_HEIGHT));
        area = new ScreenRectangle(0, 0, width, height);
        return true;
    }

    @Override
    public boolean needsRecipeBorder() {
        return false;
    }

    @Override
    public RecipeType<MultiblockMachineDefinition> getRecipeType() {
        return original.getRecipeType();
    }

    @Override
    public Component getTitle() {
        return original.getTitle();
    }

    @Override
    public IDrawable getIcon() {
        return original.getIcon();
    }

    @Override
    public ResourceLocation getRegistryName(MultiblockMachineDefinition definition) {
        return definition.getId();
    }

    @Override
    public int getWidth() {
        return area.width();
    }

    @Override
    public int getHeight() {
        return area.height();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MultiblockMachineDefinition definition, IFocusGroup focuses) {
        builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(definition.asStack());
        if (!GTCEu.isClientThread()) {
            return;
        }
        // JEI calls setRecipe both during indexing and when creating a recipe layout.
        minimumMaterials.computeIfAbsent(definition, StructurePlan::minimumMaterials).forEach((block, count) -> {
            var stack = new ItemStack(block, count);
            if (!stack.isEmpty()) {
                builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStack(stack);
            }
        });
    }

    @Override
    public void createRecipeExtras(
        IRecipeExtrasBuilder builder, MultiblockMachineDefinition definition, IFocusGroup focuses
    ) {
        var plan = StructurePlan.create(definition);
        if (plan == null) {
            builder.addText(Component.translatable(StructureLabels.NO_PREVIEW), getWidth(), getHeight());
            return;
        }
        var state = new PreviewState(plan);
        var preview = new StructurePreview(state, area);
        builder.addWidget(preview);
        builder.addGuiEventListener(preview);
        if (builder instanceof IRecipeLayoutDrawable<?> layout) {
            PREVIEWS.put(layout.getRecipeSlotsView(), state);
        }
    }

    public static Map<Item, Integer> orderInputs(MultiblockMachineDefinition definition, IRecipeSlotsView slots) {
        var state = PREVIEWS.get(slots);
        if (state == null || state.plan.definition != definition || !state.ready()) {
            return Map.of();
        }
        return state.structure.orderInputs(state.stage != 0);
    }

    /** Distinguish upgrade orders for the same controller in AE without changing the controller item. */
    public static ItemStack orderTarget(MultiblockMachineDefinition definition, IRecipeSlotsView slots) {
        var state = PREVIEWS.get(slots);
        if (state == null || state.plan.definition != definition || state.stage == 0) {
            return definition.asStack();
        }
        var target = state.stages.machine(state.stage).asStack();
        if (state.stages.numbered()) {
            var level = Component.translatable(StructureText.TIER, state.stage + 1);
            target.set(DataComponents.ITEM_NAME, target.getHoverName().copy().append(" ").append(level));
        }
        return target;
    }

    @Nullable
    public static ITypedIngredient<?> ingredientUnderMouse(IRecipeLayoutDrawable<?> layout, double x, double y) {
        if (!layout.isMouseOver(x, y)) {
            return null;
        }
        for (var widget : layout.getWidgets()) {
            if (widget instanceof StructurePreview preview) {
                var rect = layout.getRect();
                var part = preview.partAt(x - rect.getX(), y - rect.getY());
                return part == null ? null : part.ingredient();
            }
        }
        return null;
    }
}
