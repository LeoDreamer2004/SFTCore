package org.leodreamer.sftcore.client.gui.recipe;

import org.leodreamer.sftcore.api.recipe.RecipeTitle;
import org.leodreamer.sftcore.common.data.recipe.GTMRecipeTitles;

import com.gregtechceu.gtceu.api.capability.recipe.CWURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.common.mui.GTRecipeTypeUIs;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.integration.recipeviewer.RecipeSlotRole;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.integration.recipeviewer.entry.item.ItemStackList;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ButtonWidget;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.recipe.RecipeGraphics.*;

/** Presentation for one visible GTM recipe. GTM owns the slots, progress widgets and overclock calculation. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class GTRecipePanel {

    static final int CONTENT_WIDTH = 150;
    private static final int PADDING = 8;
    private static final int BOTTOM = 7 + DEPTH;
    private static final int TITLE_X = INSET + 18;
    private static final int TITLE_RIGHT = INSET + 23;
    private static final Set<String> STAT_WIDGETS = Set.of(
        GTRecipeViewerWidget.capabilityWidgetName(EURecipeCapability.CAP, IO.IN, 0),
        GTRecipeViewerWidget.capabilityWidgetName(EURecipeCapability.CAP, IO.OUT, 0),
        GTRecipeViewerWidget.capabilityWidgetName(CWURecipeCapability.CAP, IO.IN, 0),
        GTRecipeViewerWidget.capabilityWidgetName(CWURecipeCapability.CAP, IO.OUT, 0)
    );

    private final GTRecipeViewerWidget widget;
    private final RecipeStats stats;
    private final @Nullable RecipeTitle title;
    private final List<FormattedCharSequence> lines;
    private final int headerHeight;

    public GTRecipePanel(GTRecipeViewerWidget widget, GTRecipe recipe, int tier) {
        this.widget = widget;
        var declared = RecipeTitle.readFrom(recipe.data);
        title = declared != null ? declared : GTMRecipeTitles.get(recipe.id);
        int width = CONTENT_WIDTH + 2 * PADDING;
        lines = title == null ? List.of() : Minecraft.getInstance().font.split(
            Component.translatable(title.translationKey()), width - TITLE_X - TITLE_RIGHT
        );
        headerHeight = lines.isEmpty() ? 0 : 14 + (lines.size() - 1) * 10;
        widget.margin(0).padding(PADDING, PADDING, PADDING + headerHeight, BOTTOM)
            .coverChildrenWidth(width)
            .background((context, x, y, w, h, theme) -> draw(context.getGraphics(), w, h));
        widget.recipeContentRow.marginTop(0).marginBottom(9);
        if (recipe.getType().getUiLayout().getCustomUIBuilder() == GTRecipeTypeUIs.RESEARCH_STATION) {
            // GTM sizes the row to its backdrop, but the output slot extends below it.
            widget.recipeContentRow.coverChildrenHeight();
        }

        // GTM adds duration first, then the named EU and computation containers. Remove them before
        // loadContentIntoSlots populates them, leaving every other capability's widgets intact.
        var column = widget.textComponents.childPadding(0);
        column.remove(0);
        for (int i = column.getChildren().size() - 1; i >= 0; i--) {
            String name = column.getChildren().get(i).getName();
            if (name != null && STAT_WIDGETS.contains(name)) {
                column.remove(i);
            }
        }
        stats = new RecipeStats(recipe, tier);
        column.addChild(stats, 0);
    }

    // Keep the recipe viewer's experimental slot API out of the presentation widgets.
    @SuppressWarnings("UnstableApiUsage")
    static Widget<?> displaySlot(ItemStackList items) {
        return RecipeViewerSlotWidget.create(ItemStack.class).recipeSlotRole(RecipeSlotRole.RENDER_ONLY).value(items);
    }

    public void update(GTRecipe recipe, int tier) {
        stats.update(recipe, tier);
    }

    public void addRequirements(GTRecipe recipe) {
        RecipeRequirements.append(widget, recipe);
    }

    public void finish() {
        var column = widget.textComponents;
        if (column.getChildren().getLast() instanceof ButtonWidget<?> button) {
            // ModularUI's Widget.equals rejects subclasses, even the same button instance.
            column.remove(column.getChildren().size() - 1);
            stats.attachButton(button);
        }
        // Keep GTM's development-only copy-ID action clear of the controls and condition slots.
        for (var child : widget.getChildren()) {
            if (child instanceof ButtonWidget<?> debug) {
                widget.paddingBottom(BOTTOM + 16);
                debug.right(PADDING).bottom(6).height(13);
            }
        }
    }

    private void draw(GuiGraphics graphics, int width, int height) {
        var colors = stats.colors();
        frame(graphics, width, height);
        if (title != null && headerHeight > 0) {
            header(graphics, width, headerHeight, title.category(), colors);
            var font = Minecraft.getInstance().font;
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), TITLE_X, INSET + 3 + i * 10, colors.ink, false);
            }
        }
        tray(graphics, INSET + headerHeight, width, widget.recipeContentRow.getArea().height + 2 * INSET, colors);
    }
}
