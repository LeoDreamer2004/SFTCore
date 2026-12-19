package org.leodreamer.sftcore.integration.jei.gui;

import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;

import brachy.modularui.integration.jei.JeiRecipeViewerSlot;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ChemicalJeiSlot {

    // Match ModularUI's fluid slots. A display capacity of 1 mB fills every non-empty slot
    // while Mekanism still reads the actual stack amount for the tooltip.
    private static final ChemicalStackRenderer RENDERER = new ChemicalStackRenderer(1, 16, 16) {

        @Override
        public void render(GuiGraphics graphics, ChemicalStack stack) {
            if (stack.isEmpty()) {
                return;
            }
            super.render(graphics, stack);
            ChemicalGuiHelper.drawAmountOverlay(graphics, stack.getAmount(), 0, 0);
        }
    };

    private ChemicalJeiSlot() {}

    public static RecipeViewerSlotWidget<ChemicalStack, ?> create() {
        return new JeiRecipeViewerSlot<ChemicalStack, Void>(ChemicalStack.class) {

            @Override
            public void configureJeiSlotBuilder(IRecipeSlotBuilder builder) {
                super.configureJeiSlotBuilder(builder);
                builder.setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, RENDERER);
            }
        };
    }
}
