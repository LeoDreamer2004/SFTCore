package org.leodreamer.sftcore.client.gui.recipe;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.kinetics.KineticRecipeHelper;
import org.leodreamer.sftcore.client.gui.FittedText;
import org.leodreamer.sftcore.common.recipe.condition.RPMCondition;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.CWURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.integration.recipeviewer.entry.item.ItemStackList;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ButtonWidget;
import com.simibubi.create.AllBlocks;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.recipe.RecipeGraphics.BUTTON_HEIGHT;
import static org.leodreamer.sftcore.client.gui.recipe.RecipeGraphics.BUTTON_WIDTH;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
final class RecipeStats extends ParentWidget<RecipeStats> {

    @RegisterLanguage("Time")
    private static final String TIME = "sftcore.recipe.panel.time";
    @RegisterLanguage("Energy")
    private static final String ENERGY = "sftcore.recipe.panel.energy";
    @RegisterLanguage("Generated")
    private static final String GENERATED = "sftcore.recipe.panel.generated";
    @RegisterLanguage("Current")
    private static final String CURRENT = "sftcore.recipe.panel.current";
    @RegisterLanguage("Max.")
    private static final String MAX_COST = "sftcore.recipe.panel.max_cost";
    @RegisterLanguage("Min. rate")
    private static final String COMPUTATION = "sftcore.recipe.panel.computation";
    @RegisterLanguage("Total")
    private static final String TOTAL_CWU = "sftcore.recipe.panel.total_cwu";
    @RegisterLanguage("Speed")
    private static final String SPEED = "sftcore.recipe.panel.speed";
    @RegisterLanguage("Stress")
    private static final String STRESS = "sftcore.recipe.panel.stress";
    @RegisterLanguage("%s s (%s ticks)")
    private static final String DURATION_TOOLTIP = "sftcore.recipe.panel.duration_tooltip";
    @RegisterLanguage("%s EU/t (%s A @ %s)")
    private static final String POWER_TOOLTIP = "sftcore.recipe.panel.power_tooltip";

    private static final int ROW_HEIGHT = 12;

    private final List<Line> lines = new ArrayList<>(4);
    private final IO energyIO;
    private final boolean kinetic;
    private final int buttonTop;
    private RecipePalette colors;
    private FittedText voltage;

    RecipeStats(GTRecipe recipe, int tier) {
        var energy = RecipeHelper.getRealEUtWithIO(recipe);
        float stress = KineticRecipeHelper.getRequiredStress(recipe);
        energyIO = energy.io();
        kinetic = energy.isEmpty() && stress > 0;
        buildLines(recipe, tier, energy.getTotalEU(), stress);

        int controlHeight = kinetic ? 18 : energy.isEmpty() ? 0 : BUTTON_HEIGHT;
        int gap = controlHeight > 0 ? BUTTON_WIDTH + 9 : 0;
        int height = Math.max(lines.size() * ROW_HEIGHT - 3, controlHeight);
        buttonTop = (height - BUTTON_HEIGHT) / 2;
        widthRel(1f).height(height);
        for (int i = 0; i < lines.size(); i++) {
            int index = i;
            child(
                new Widget<>().widthRelOffset(1, -gap).height(ROW_HEIGHT - 2).top(index * ROW_HEIGHT)
                    .background((context, x, y, w, h, theme) -> lines.get(index).draw(context.getGraphics(), w))
                    .tooltipBuilder(tooltip -> tooltip.addLine(lines.get(index).tooltip))
            );
        }
        if (kinetic) {
            child(
                GTRecipePanel.displaySlot(ItemStackList.of(AllBlocks.SHAFT.asStack()))
                    .background(IDrawable.NONE).right(4).top((height - 18) / 2)
            );
        } else if (energyIO == IO.OUT) {
            child(
                new Widget<>().size(BUTTON_WIDTH, BUTTON_HEIGHT).right(0).top(buttonTop)
                    .background(
                        (context, x, y, w, h, theme) -> RecipeGraphics.generator(
                            context.getGraphics(), colors, voltage
                        )
                    )
            );
        }
    }

    RecipePalette colors() {
        return colors;
    }

    void attachButton(ButtonWidget<?> button) {
        if (energyIO == IO.IN) {
            child(
                button.size(BUTTON_WIDTH, BUTTON_HEIGHT).right(0).top(buttonTop)
                    .overlay(IDrawable.NONE)
                    .background(
                        (context, x, y, w, h, theme) -> RecipeGraphics.voltage(
                            context.getGraphics(), colors, voltage, button.isHovering()
                        )
                    )
            );
        }
    }

    /** GTM keeps the slot and condition layout fixed while applying an overclock. */
    void update(GTRecipe recipe, int tier) {
        lines.clear();
        long eu = RecipeHelper.getRealEUt(recipe).getTotalEU();
        buildLines(recipe, tier, eu, KineticRecipeHelper.getRequiredStress(recipe));
        // ModularUI caches rich tooltips. Refresh them on the next hover.
        for (var child : getChildren()) {
            if (child instanceof Widget<?> widget) {
                widget.markTooltipDirty();
            }
        }
    }

    private void buildLines(GTRecipe recipe, int tier, long eu, float requiredStress) {
        int displayTier = Math.clamp(tier, GTValues.ULV, GTValues.MAX);
        colors = kinetic ? RecipePalette.KINETIC : RecipePalette.forTier(displayTier);

        int cwu = 0;
        for (var content : recipe.getTickInputContents(CWURecipeCapability.CAP)) {
            cwu += CWURecipeCapability.CAP.of(content.content());
        }
        boolean totalComputation = cwu > 0 && recipe.data.getBoolean("duration_is_total_cwu");
        if (!recipe.data.getBoolean("hide_duration") && !totalComputation) {
            String seconds = FormattingUtil.formatNumbers(recipe.duration / 20.0);
            String ticks = FormattingUtil.formatNumbers(recipe.duration);
            add(TIME, seconds, "s", Component.translatable(DURATION_TOOLTIP, seconds, ticks));
        }
        if (energyIO != IO.NONE) {
            String tierName = GTValues.VN[displayTier];
            voltage = FittedText.of(tierName);
            if (totalComputation) {
                // Research consumes EU per tick and advances by the supplied CWU, not one tick at a time.
                add(MAX_COST, eu / cwu, "EU/CWU");
            } else {
                add(energyIO == IO.OUT ? GENERATED : ENERGY, eu * recipe.duration, "EU");
            }
            String amps = FormattingUtil.formatNumber2Places((double) eu / GTValues.V[displayTier]);
            var power = Component.translatable(POWER_TOOLTIP, FormattingUtil.formatNumbers(eu), amps, tierName);
            add(CURRENT, amps, "A", power);
        }
        if (cwu > 0) {
            add(COMPUTATION, cwu, "CWU/t");
        }
        if (totalComputation) {
            add(TOTAL_CWU, recipe.duration, "CWU");
        }
        for (var condition : recipe.conditions) {
            if (condition instanceof RPMCondition speed) {
                String value = KineticRecipeHelper.format(speed.getRpm());
                String limit = speed.isReverse() ? "< " + value : value;
                String tooltip = speed.isReverse() ? limit : "≥ " + value;
                add(SPEED, limit, "RPM", Component.literal(tooltip + " RPM"));
            }
        }
        if (requiredStress > 0) {
            String stress = KineticRecipeHelper.format(requiredStress);
            add(STRESS, stress, "su", Component.literal(stress + " su"));
        }
    }

    private void add(String key, long amount, String unit) {
        String full = FormattingUtil.formatNumbers(amount);
        String number = full.length() > 9 ? FormattingUtil.formatNumberReadable2F(amount, false) : full;
        add(key, number, unit, Component.translatable(key).append("  " + full + " " + unit));
    }

    private void add(String key, String value, String unit, Component tooltip) {
        var name = FittedText.of(Component.translatable(key));
        lines.add(new Line(name, FittedText.of(value), FittedText.of(unit), tooltip));
    }

    private record Line(FittedText name, FittedText number, FittedText unit, Component tooltip) {

        void draw(GuiGraphics graphics, int width) {
            int unitX = width - unit.width() + 1;
            int labelWidth = Math.min(name.width(), (width - unit.width()) / 2);
            int dotsX = labelWidth + 4;
            int numberX = Math.max(dotsX, unitX - number.width() - 2);
            name.draw(graphics, 0, 1, RecipePalette.LABEL, labelWidth);
            RecipeGraphics.dots(graphics, dotsX, numberX - 3);
            number.draw(graphics, numberX, 1, RecipePalette.VALUE, unitX - 2 - numberX);
            unit.draw(graphics, unitX, 1, RecipePalette.UNIT, unit.width());
        }
    }
}
