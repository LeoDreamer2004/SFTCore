package org.leodreamer.sftcore.api.gui;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeViewerCapabilityLayoutBuilder;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.world.item.ItemStack;

import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.value.DoubleValue;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ProgressWidget;
import net.neoforged.neoforge.fluids.FluidStack;

public final class CircuitFabricationUI {

    private CircuitFabricationUI() {}

    @SuppressWarnings("UnstableApiUsage")
    public static ParentWidget<?> buildMainRow(
        GTRecipeViewerWidget viewer, GTRecipeTypeUILayout layout, GTRecipe recipe
    ) {
        RecipeViewerCapabilityLayoutBuilder.EU.createCapabilityUILayout(layout, viewer, IO.IN);
        var progress = DoubleValue.simulateProgress(2000);
        var row = new ParentWidget<>().size(144, 72).horizontalCenter()
            .child(
                new ProgressWidget().size(54, 72).pos(72, 0)
                    .texture(GTGuiTextures.PROGRESS_BAR_ASSEMBLY_LINE, ProgressDrawable.Direction.RIGHT).value(progress)
            )
            .child(
                new ProgressWidget().size(10, 18).pos(130, 18)
                    .texture(GTGuiTextures.PROGRESS_BAR_ASSEMBLY_LINE_ARROW, ProgressDrawable.Direction.UP)
                    .value(progress)
            )
            .child(item(IO.OUT, 0).pos(126, 0))
            .child(item(IO.IN, 0).pos(126, 36));
        for (int i = 0; i < 16; i++) {
            row.child(item(IO.IN, i + 1).pos(i % 4 * 18, i / 4 * 18));
        }
        for (int i = 0; i < 4; i++) {
            row.child(
                RecipeViewerSlotWidget.create(FluidStack.class).value(FluidStack.EMPTY)
                    .background(GuiTextures.SLOT_FLUID)
                    .name(GTRecipeViewerWidget.capabilityWidgetName(FluidRecipeCapability.CAP, IO.IN, i))
                    .pos(90, i * 18)
            );
        }
        return row;
    }

    @SuppressWarnings("UnstableApiUsage")
    private static RecipeViewerSlotWidget<ItemStack, ?> item(IO io, int index) {
        return RecipeViewerSlotWidget.create(ItemStack.class).value(ItemStack.EMPTY)
            .background(GuiTextures.SLOT_ITEM)
            .name(GTRecipeViewerWidget.capabilityWidgetName(ItemRecipeCapability.CAP, io, index));
    }
}
