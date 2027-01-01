package org.leodreamer.sftcore.client.gui.recipe;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.client.gui.FittedText;
import org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.FieldProfile;
import org.leodreamer.sftcore.common.recipe.condition.MagneticFieldCondition;
import org.leodreamer.sftcore.common.recipe.condition.RPMCondition;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.common.recipe.condition.CleanroomCondition;
import com.gregtechceu.gtceu.common.recipe.condition.DimensionCondition;
import com.gregtechceu.gtceu.common.recipe.condition.EnvironmentalHazardCondition;
import com.gregtechceu.gtceu.common.recipe.gui.GTRecipeUIModifiers;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.integration.recipeviewer.entry.item.ItemStackList;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;

import static org.leodreamer.sftcore.client.gui.recipe.RecipePalette.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ADIABATIC_DEMAGNETIZATION_RECIPES;

@DataGenScanned
final class RecipeRequirements {

    @RegisterLanguage("Heat")
    private static final String TEMPERATURE = "gui.sftcore.recipe.temperature";
    @RegisterLanguage("%1$s (%2$s)")
    private static final String TEMPERATURE_WITH_COIL = "gui.sftcore.recipe.temperature_with_coil";
    @RegisterLanguage("Excludes %s")
    private static final String EXCLUDES = "gui.sftcore.recipe.excludes";
    @RegisterLanguage("Startup: %s EU (%s)")
    private static final String STARTUP = "gui.sftcore.recipe.startup";

    @RegisterLanguage("Two 5×5 pole plates")
    private static final String PLATES = "gui.sftcore.recipe.adr_plates";
    @RegisterLanguage("Close, then retract 3 blocks")
    private static final String STROKES = "gui.sftcore.recipe.adr_strokes";
    @RegisterLanguage("Connect the stroke signal hatch to the drives on both sides")
    private static final String DRIVE = "gui.sftcore.recipe.adr_drive";
    @RegisterLanguage("Orange means redstone is on. Push both plates against the chamber")
    private static final String CLOSE = "gui.sftcore.recipe.adr_close";
    @RegisterLanguage("Blue means redstone is off. Pull each plate back 3 blocks")
    private static final String OPEN = "gui.sftcore.recipe.adr_open";
    @RegisterLanguage("In automatic mode the hall adjusts its central field to the recipe")
    private static final String HALL = "gui.sftcore.recipe.field_center";
    @RegisterLanguage("Center the molten zone")
    private static final String CENTER = "gui.sftcore.recipe.field_uniform";
    @RegisterLanguage("Suspend the melt off-center")
    private static final String OUTER = "gui.sftcore.recipe.field_gradient";
    @RegisterLanguage("The molten zone is 3 blocks behind and 4 above the refiner controller")
    private static final String FOCUS = "gui.sftcore.recipe.field_focus";
    @RegisterLanguage("The melt floats 3 blocks behind and 3 above the smelter controller")
    private static final String SLOPE = "gui.sftcore.recipe.field_slope";
    @RegisterLanguage("At 6 T without shimming, try 7 blocks due east or west of center")
    private static final String RADIUS = "gui.sftcore.recipe.field_radius";
    @RegisterLanguage("Aim a gaussmeter at the floor to preview the machine footprint")
    private static final String METER = "gui.sftcore.recipe.field_meter";
    @RegisterLanguage("A powered Mk2 hall with sub-kelvin coolant skips field checks at 12 T")
    private static final String WAIVE = "gui.sftcore.recipe.field_waive";

    private static final int NOTE_COLOR = 0xff364e66;
    private static final int SLOT_SIZE = 18;
    private static final int SLOT_PITCH = SLOT_SIZE + 2;

    private RecipeRequirements() {}

    static void append(GTRecipeViewerWidget widget, GTRecipe recipe) {
        var column = widget.textComponents;
        int first = column.getChildren().size();
        if (recipe.getType() == ADIABATIC_DEMAGNETIZATION_RECIPES.get()) {
            column.child(note(Component.translatable(PLATES), STROKES, SFTMagneticMachines.PLATE, DRIVE, CLOSE, OPEN));
        }
        for (var condition : recipe.conditions) {
            switch (condition) {
                case RPMCondition ignored -> {
                    // Shown alongside stress and duration in the statistics.
                }
                case MagneticFieldCondition field -> column.child(
                    field.getProfile() == FieldProfile.UNIFORM ?
                        note(field.getTooltips(), CENTER, HALL, FOCUS, METER, WAIVE) :
                        note(field.getTooltips(), OUTER, HALL, SLOPE, RADIUS, METER, WAIVE)
                );
                case CleanroomCondition room -> {
                    if (room.getCleanroom() != null) {
                        var text = room.isReverse() ? Component.translatable(
                            EXCLUDES, Component.translatable(room.getCleanroom().getTranslationKey())
                        ) : room.getTooltips();
                        column.child(note(text));
                    }
                }
                case EnvironmentalHazardCondition hazard -> {
                    String text = ChatFormatting.stripFormatting(hazard.getTooltips().getString());
                    column.child(note(Component.literal(text)));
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
        if (column.getChildren().size() > first) {
            layout(column, first);
        }
    }

    // Preserve third-party widgets and GTM's interactive dimension, block and fluid slots.
    private static void layout(Flow column, int first) {
        var children = column.getChildren();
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
            if ("recipe_condition.gtceu.eu_to_start".equals(line.getKey())) {
                text.value(Component.translatable(STARTUP, line.getArgs()));
            } else if ("gui.gtceu.recipe.byproduct_tier".equals(line.getKey())) {
                // The inline LV color is too light against the panel.
                text.value(Component.literal(ChatFormatting.stripFormatting(text.getKey().getString())));
            }
        }
        text.color(NOTE_COLOR).shadow(false).maxWidth(width).margin(0, 1);
    }

    private static Widget<?> note(Component text, String... details) {
        var label = FittedText.of(text);
        return new Widget<>().widthRel(1f).height(10)
            .background((context, x, y, w, h, theme) -> label.draw(context.getGraphics(), 0, 2, NOTE_COLOR, w))
            .tooltip(tooltip -> {
                tooltip.addLine(text);
                // Shared machine tooltips have colored bullets in their rich translations.
                var language = Language.getInstance();
                for (String key : details) {
                    tooltip.addLine(Component.literal(language.getOrDefault(key)).withStyle(ChatFormatting.GRAY));
                }
            });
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
        int valueX = heat.width() + 4;
        int slotSpace = choices.isEmpty() ? 0 : SLOT_PITCH;
        var row = new ParentWidget<>().widthRel(1f).height(SLOT_SIZE)
            .background((context, x, y, w, h, theme) -> {
                var graphics = context.getGraphics();
                heat.draw(graphics, 0, 5, LABEL, heat.width());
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
