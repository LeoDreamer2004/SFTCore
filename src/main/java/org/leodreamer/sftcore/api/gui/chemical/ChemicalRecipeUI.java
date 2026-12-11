package org.leodreamer.sftcore.api.gui.chemical;

import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.gui.CapabilityContentBuilder;
import com.gregtechceu.gtceu.api.recipe.gui.ContentOverlay;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeViewerCapabilityLayoutBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.integration.recipeviewer.RecipeSlotRole;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.widgets.SlotGroupWidget;
import mekanism.api.chemical.ChemicalStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ChemicalRecipeUI {

    private static final RecipeViewerCapabilityLayoutBuilder LAYOUT = (layout, widget, io) -> {
        int slots = layout.getRecipeType().getMaxSlots(ChemicalRecipeCapability.CAP, io);
        if (slots == 0) {
            return;
        }

        if (slots == 1) {
            var slot = createSlot(layout, io, 0);
            if (io == IO.IN) {
                widget.inputColumn.child(slot);
            } else {
                widget.outputColumn.child(slot);
            }
            return;
        }

        var slotGroupWidget = SlotGroupWidget.builder()
            .matrix(layout.capabilityInfo(ChemicalRecipeCapability.CAP).getRecipeViewerGrid(io))
            .key('s', i -> createSlot(layout, io, i))
            .build()
            .coverChildren(18, 18);

        if (io == IO.IN) {
            widget.inputColumn.child(slotGroupWidget);
        } else {
            widget.outputColumn.child(slotGroupWidget);
        }
    };

    private static final CapabilityContentBuilder CONTENT = (
        widget, content, io, perTick,
        recipeType, recipe, chanceTier, recipeTier
    ) -> {
        if (widget instanceof RecipeViewerSlotWidget<?, ?> slot) {
            @SuppressWarnings("unchecked")
            var chemicalSlot = (RecipeViewerSlotWidget<ChemicalStack, ?>) slot;
            chemicalSlot.value(ChemicalRecipeCapability.CAP.of(content.content()))
                .overlay(new ContentOverlay(content, perTick));
            chemicalSlot.chance((float) content.chance() / content.maxChance());
            chemicalSlot.recipeSlotRole(
                io == IO.OUT ? RecipeSlotRole.OUTPUT :
                    content.chance() == 0 ? RecipeSlotRole.CATALYST : RecipeSlotRole.INPUT
            );
            chemicalSlot.tooltipBuilder(tooltip -> {
                Content.addChanceTooltips(
                    tooltip, content,
                    recipe.getChanceLogicForCapability(ChemicalRecipeCapability.CAP, io, perTick)
                );
                if (perTick) {
                    tooltip.addLine(Component.translatable("gtceu.gui.content.per_tick"));
                }
            });
        }
    };

    private static RecipeViewerSlotWidget<ChemicalStack, ?> createSlot(GTRecipeTypeUILayout layout, IO io, int index) {
        return RecipeViewerSlotWidget.create(ChemicalStack.class)
            .value(ChemicalStack.EMPTY)
            .size(18)
            .recipeSlotRole(io == IO.IN ? RecipeSlotRole.INPUT : RecipeSlotRole.OUTPUT)
            .background(
                GuiTextures.SLOT_FLUID,
                layout.capabilityInfo(ChemicalRecipeCapability.CAP).getOverlay(io, index)
            )
            .name(GTRecipeViewerWidget.capabilityWidgetName(ChemicalRecipeCapability.CAP, io, index));
    }

    private ChemicalRecipeUI() {}

    public static GTRecipeTypeUILayout.Builder apply(GTRecipeTypeUILayout.Builder builder) {
        return builder
            .setRecipeViewerLayoutCapabilityLayoutBuilder(ChemicalRecipeCapability.CAP, LAYOUT)
            .setCapabilityContentBuilder(ChemicalRecipeCapability.CAP, CONTENT);
    }
}
