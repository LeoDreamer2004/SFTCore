package org.leodreamer.sftcore.client.gui.recipe;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.client.gui.FittedText;
import org.leodreamer.sftcore.client.gui.recipe.RecipeGraphics.Icon;
import org.leodreamer.sftcore.common.recipe.condition.RPMCondition;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.common.recipe.condition.CleanroomCondition;
import com.gregtechceu.gtceu.common.recipe.condition.DimensionCondition;
import com.gregtechceu.gtceu.common.recipe.condition.EnvironmentalHazardCondition;
import com.gregtechceu.gtceu.common.recipe.gui.GTRecipeUIModifiers;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.integration.recipeviewer.entry.item.ItemStackList;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.recipe.RecipePalette.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
final class RecipeRequirements {

    @RegisterLanguage("Heat")
    private static final String TEMPERATURE = "sftcore.recipe.panel.temperature";
    @RegisterLanguage("%1$s (%2$s)")
    private static final String TEMPERATURE_WITH_COIL = "sftcore.recipe.panel.temperature_with_coil";
    @RegisterLanguage("Excludes %s")
    private static final String EXCLUDES = "sftcore.recipe.panel.excludes";
    @RegisterLanguage("Startup: %s EU · %s")
    private static final String STARTUP = "sftcore.recipe.panel.startup";

    private static final int NOTE_COLOR = 0xff364e66;
    private static final int ICON_GAP = 13;
    private static final int SLOT_SIZE = 18;
    private static final int SLOT_PITCH = SLOT_SIZE + 2;

    private RecipeRequirements() {}

    static void append(GTRecipeViewerWidget widget, GTRecipe recipe) {
        var column = widget.textComponents;
        int first = column.getChildren().size();
        for (var condition : recipe.conditions) {
            switch (condition) {
                case RPMCondition ignored -> {
                    // Shown alongside stress and duration in the statistics.
                }
                case CleanroomCondition room -> {
                    if (room.getCleanroom() != null) {
                        var text = room.isReverse() ? Component.translatable(
                            EXCLUDES, Component.translatable(room.getCleanroom().getTranslationKey())
                        ) : room.getTooltips();
                        column.child(note(Icon.CLEAN, text));
                    }
                }
                case EnvironmentalHazardCondition hazard -> {
                    String text = ChatFormatting.stripFormatting(hazard.getTooltips().getString());
                    column.child(note(Icon.INFO, Component.literal(text)));
                }
                case DimensionCondition dimension -> {
                    dimension.modifyUI().buildRecipeUI(recipe, widget);
                    if (
                        column.getChildren().getLast() instanceof Flow row &&
                            row.getChildren().getFirst() instanceof TextWidget<?> label
                    ) {
                        label.value(dimension.getTooltips());
                    }
                }
                default -> condition.modifyUI().buildRecipeUI(recipe, widget);
            }
        }
        for (var modifier : recipe.getType().getUiLayout().getRecipeUIModifiers()) {
            if (modifier == GTRecipeUIModifiers.TEMP_COIL_INFO) {
                if (recipe.data.contains("ebf_temp")) {
                    column.child(temperature(recipe.data.getInt("ebf_temp")));
                }
            } else {
                modifier.buildRecipeUI(recipe, widget);
            }
        }
        // Preserve third-party widgets and GTM's interactive dimension, block and fluid slots.
        var children = column.getChildren();
        if (children.size() > first) {
            for (int i = children.size() - 1; i >= first; i--) {
                var child = children.get(i);
                if (child instanceof TextWidget<?> text) {
                    style(text, GTRecipePanel.CONTENT_WIDTH);
                } else if (
                    child instanceof Flow row && !row.getChildren().isEmpty() &&
                        row.getChildren().getFirst() instanceof TextWidget<?> label
                ) {
                    styleSlotRow(column, i, row, label);
                }
            }
            column.addChild(
                new Widget<>().widthRel(1f).height(7)
                    .background((context, x, y, w, h, theme) -> RecipeGraphics.divider(context.getGraphics(), w)),
                first
            );
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    private static void styleSlotRow(Flow column, int index, Flow row, TextWidget<?> label) {
        int slots = row.getChildren().size() - 1;
        int space = GTRecipePanel.CONTENT_WIDTH - slots * SLOT_PITCH;
        if (space < 60) {
            // Wrapped flows measure only the tallest child. Reserve every row of slots.
            row.remove(0);
            column.addChild(label, index);
            int rows = Math.ceilDiv(slots, GTRecipePanel.CONTENT_WIDTH / SLOT_PITCH);
            row.wrap().coverChildrenHeight(rows * SLOT_SIZE);
            space = GTRecipePanel.CONTENT_WIDTH;
        }
        style(label, space);
    }

    private static void style(TextWidget<?> text, int width) {
        if (text.getKey().getContents() instanceof TranslatableContents line) {
            if ("gtceu.recipe.eu_to_start".equals(line.getKey())) {
                text.value(Component.translatable(STARTUP, line.getArgs()));
            } else if ("gtceu.recipe.byproduct_tier".equals(line.getKey())) {
                // The inline LV color is too light against the panel.
                text.value(Component.literal(ChatFormatting.stripFormatting(text.getKey().getString())));
            }
        }
        text.color(NOTE_COLOR).shadow(false).maxWidth(width - ICON_GAP).paddingLeft(ICON_GAP).margin(0, 1)
            .background((context, x, y, w, h, theme) -> Icon.INFO.draw(context.getGraphics(), (h - 9) / 2));
    }

    private static Widget<?> note(Icon icon, Component text) {
        var label = FittedText.of(text);
        return new Widget<>().widthRel(1f).height(10)
            .background((context, x, y, w, h, theme) -> {
                var graphics = context.getGraphics();
                icon.draw(graphics, 1);
                label.draw(graphics, ICON_GAP, 2, NOTE_COLOR, w - ICON_GAP);
            })
            .tooltip(tooltip -> tooltip.addLine(text));
    }

    private static ParentWidget<?> temperature(int kelvin) {
        var choices = new ItemStackList();
        var material = Component.empty();
        for (var coil : ICoilType.ALL_COILS_TEMPERATURE_SORTED.get()) {
            if (coil.getCoilTemperature() < kelvin) {
                continue;
            }
            var item = new ItemStack(GTCEuAPI.HEATING_COILS.get(coil).get());
            if (choices.isEmpty()) {
                var holder = coil.getMaterial();
                material = holder == null ? item.getHoverName().copy() :
                    Component.translatable(holder.value().getUnlocalizedName());
            }
            choices.add(item);
        }
        var heat = FittedText.of(Component.translatable(TEMPERATURE));
        String temperature = FormattingUtil.formatTemperature(kelvin).replace(" K", "K");
        var value = choices.isEmpty() ? FittedText.of(temperature) :
            FittedText.of(Component.translatable(TEMPERATURE_WITH_COIL, temperature, material));
        int valueX = ICON_GAP + heat.width() + 4;
        int slotSpace = choices.isEmpty() ? 0 : SLOT_PITCH;
        var row = new ParentWidget<>().widthRel(1f).height(SLOT_SIZE)
            .background((context, x, y, w, h, theme) -> {
                var graphics = context.getGraphics();
                Icon.HEAT.draw(graphics, 4);
                heat.draw(graphics, ICON_GAP, 5, LABEL, heat.width());
                value.draw(graphics, valueX, 5, VALUE, w - valueX - slotSpace);
            });
        if (!choices.isEmpty()) {
            row.child(
                GTRecipePanel.displaySlot(choices)
                    .background(IDrawable.EMPTY).right(0).verticalCenter()
            );
        }
        return row;
    }
}
