package org.leodreamer.sftcore.api.gui.chemical;

import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.integration.jei.gui.ChemicalJeiSlot;

import com.gregtechceu.gtceu.GTCEu;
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
import brachy.modularui.integration.recipeviewer.entry.EntryList;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.SlotGroupWidget;
import mekanism.api.chemical.ChemicalStack;

import java.util.List;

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

    // GTM supplies ModularUI's experimental recipe slots for custom ingredients.
    @SuppressWarnings("UnstableApiUsage")
    private static final CapabilityContentBuilder CONTENT = (
        widget, content, io, perTick,
        recipeType, recipe, chanceTier, recipeTier
    ) -> {
        if (widget instanceof RecipeViewerSlotWidget<?, ?> slot) {
            @SuppressWarnings("unchecked")
            var chemicalSlot = (RecipeViewerSlotWidget<ChemicalStack, ?>) slot;
            // MUI defaults custom ingredient entries to an item-slot background when setting their value.
            var background = chemicalSlot.getBackground();
            chemicalSlot.value(new ChemicalEntryList(ChemicalRecipeCapability.CAP.of(content.content())))
                .background(background == null ? GuiTextures.SLOT_FLUID : background)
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
                    tooltip.addLine(Component.translatable("gui.gtceu.recipe_content.per_tick"));
                }
            });
        }
    };

    @SuppressWarnings("UnstableApiUsage")
    private static Widget<?> createSlot(GTRecipeTypeUILayout layout, IO io, int index) {
        var slot = GTCEu.Mods.isJEILoaded() ? ChemicalJeiSlot.create() :
            RecipeViewerSlotWidget.create(ChemicalStack.class);
        return slot.value(new ChemicalEntryList(ChemicalStack.EMPTY))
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

    private record ChemicalEntryList(ChemicalStack stack) implements EntryList<ChemicalStack> {

        @Override
        public List<ChemicalStack> getStacks() {
            return stack.isEmpty() ? List.of() : List.of(stack);
        }

        @Override
        public boolean isEmpty() {
            return stack.isEmpty();
        }

        @Override
        public Class<ChemicalStack> getType() {
            return ChemicalStack.class;
        }
    }
}
