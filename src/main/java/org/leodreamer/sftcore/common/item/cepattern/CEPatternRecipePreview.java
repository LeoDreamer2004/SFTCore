package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import com.gregtechceu.gtceu.api.recipe.chance.logic.ChanceLogic;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.gui.ContentOverlay;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import appeng.client.gui.me.common.StackSizeRenderer;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.Widget;
import brachy.modularui.widget.scroll.VerticalScrollData;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CEPatternRecipePreview {

    static final int GRID_SCROLLBAR_WIDTH = 4;

    private static final IDrawable ARROW = AEMuiStyle.icon(Icon.ARROW_RIGHT);

    private CEPatternRecipePreview() {}

    public static IWidget create(CECompiledRecipe compiled, IntSupplier multiplier, int columns, int rows) {
        var inputs = new ArrayList<IWidget>();
        var outputs = new ArrayList<IWidget>();
        for (var ingredient : compiled.getItemInputs().values()) {
            addSlot(
                inputs, Arrays.stream(ingredient.getItems())
                    .map(GenericStack::fromItemStack).filter(Objects::nonNull).toList(),
                multiplier, null
            );
        }
        for (var ingredient : compiled.getFluidInputs().values()) {
            addSlot(
                inputs, Arrays.stream(ingredient.getFluids())
                    .map(GenericStack::fromFluidStack).filter(Objects::nonNull).toList(),
                multiplier, null
            );
        }
        for (var output : compiled.getItemOutputs().values()) {
            var stack = GenericStack.fromItemStack(output);
            if (stack != null) {
                addSlot(outputs, List.of(stack), multiplier, null);
            }
        }
        for (var fluid : compiled.getFluidOutputs().values()) {
            var stack = GenericStack.fromFluidStack(fluid);
            if (stack != null) {
                addSlot(outputs, List.of(stack), multiplier, null);
            }
        }
        for (var output : compiled.getChancedItemOutputs()) {
            var stack = GenericStack.fromItemStack(output.stack());
            if (stack != null) {
                var overlay = new ContentOverlay(
                    new Content(
                        new SizedIngredient(Ingredient.of(output.stack()), output.stack().getCount()), output.chance(),
                        ChanceLogic.getMaxChancedValue()
                    ), false
                );
                addSlot(outputs, List.of(stack), multiplier, overlay);
            }
        }

        return Flow.row().coverChildren().childPadding(4)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .child(createGrid(inputs, columns, rows))
            .child(ARROW.asWidget().size(16))
            .child(createGrid(outputs, columns, rows));
    }

    private static void addSlot(
        List<IWidget> slots, List<GenericStack> candidates, IntSupplier multiplier, @Nullable ContentOverlay overlay
    ) {
        if (candidates.isEmpty()) {
            return;
        }
        slots.add(createSlot(candidates, multiplier, overlay, true));
    }

    static IWidget icon(GenericStack stack) {
        return createSlot(List.of(stack), () -> 1, null, false);
    }

    private static IWidget createSlot(
        List<GenericStack> candidates, IntSupplier multiplier, @Nullable ContentOverlay overlay, boolean showAmount
    ) {
        var widget = new Widget<>().size(18).background(AEMuiStyle.SLOT).disableHoverBackground();
        return widget.overlay((context, x, y, width, height, theme) -> {
            var stack = candidates.get((int) ((context.getTick() / 20) % candidates.size()));
            long amount = stack.amount() * multiplier.getAsInt();
            if (stack.what() instanceof AEItemKey item) {
                context.getGraphics().renderItem(item.toStack(1), x + 1, y + 1);
                if (showAmount) {
                    AEGuiHelper.drawAmountOverlay(context.getGraphics(), amount, x + 1, y + 1);
                }
            } else {
                AEGuiHelper.drawFluid(context.getGraphics(), stack, x + 1, y + 1);
                if (showAmount) {
                    StackSizeRenderer.renderSizeLabel(
                        context.getGraphics(), Minecraft.getInstance().font, x + 1, y + 1,
                        stack.what().formatAmount(amount, AmountFormat.SLOT), false
                    );
                }
            }
            if (overlay != null) {
                overlay.drawChance(context.getGraphics(), x, y, 18, 18);
            }
            if (widget.isHovering()) {
                AEGuiHelper.drawSelectionOverlay(context.getGraphics(), x + 1, y + 1, 16, 16);
            }
        }).tooltipAutoUpdate(true).tooltipDynamic(tooltip -> {
            var stack = candidates.get((int) ((widget.getContext().getTick() / 20) % candidates.size()));
            AEKeyRendering.getTooltip(stack.what()).forEach(tooltip::addLine);
            if (showAmount && stack.what() instanceof AEFluidKey) {
                tooltip.addLine(
                    Component
                        .literal(stack.what().formatAmount(stack.amount() * multiplier.getAsInt(), AmountFormat.FULL))
                        .withStyle(ChatFormatting.GRAY)
                );
            }
            if (overlay != null) {
                Content.addChanceTooltips(tooltip, overlay.content(), ChanceLogic.OR.get());
            }
        });
    }

    private static IWidget createGrid(List<IWidget> slots, int columns, int rows) {
        return new Grid().size(columns * 18 + GRID_SCROLLBAR_WIDTH, rows * 18)
            .scrollable(new VerticalScrollData(false, GRID_SCROLLBAR_WIDTH))
            .minElementMargin(0).minColWidth(18).minRowHeight(18)
            .gridOfSizeWidth(
                Math.max(columns * rows, slots.size()), columns,
                (x, y, index) -> index < slots.size() ? slots.get(index) :
                    new Widget<>().size(18).background(AEMuiStyle.SLOT)
            );
    }
}
