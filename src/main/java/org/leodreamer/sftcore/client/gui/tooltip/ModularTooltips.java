package org.leodreamer.sftcore.client.gui.tooltip;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.gui.chemical.ChemicalTankWidget;
import org.leodreamer.sftcore.common.config.SFTClientConfig;
import org.leodreamer.sftcore.mixin.mui.RichTextAccessor;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.ITextLine;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.TooltipComponentIcon;
import brachy.modularui.drawable.text.RichText;
import brachy.modularui.screen.event.RichTooltipEvent;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.widgets.slot.FluidSlot;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class ModularTooltips {

    private ModularTooltips() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void gather(RichTooltipEvent.Gather.Post event) {
        if (!SFTClientConfig.ALLOY_TOOLTIPS.getAsBoolean() || !(event.getTooltip() instanceof RichText text)) {
            return;
        }
        var style = style(event);
        if (style == null) {
            return;
        }
        // NeoForge copies ModularUI's list view. Work on the per-draw RichText copy and retain its line feeds,
        // spacers and inline icons, which the flattened view cannot round-trip.
        var elements = ((RichTextAccessor) text).sftcore$elements();
        if (elements.isEmpty() || !(elements.getFirst() instanceof Component title) || isInline(elements, 0)) {
            return;
        }
        var layout = new TooltipLayout(
            style, title, event.getGuiContext().getFont(),
            event.getScreenWidth(), event.getMaxWidth()
        );
        elements.set(0, new TooltipComponentIcon(layout.plate, false));
        boolean hasBody = false;
        for (int i = elements.size() - 1; i > 0; i--) {
            var element = elements.get(i);
            if (isBreak(element)) {
                continue;
            }
            if (isInline(elements, i)) {
                hasBody = true;
                continue;
            }
            if (layout.collectMetadata(element)) {
                if (i + 1 < elements.size() && elements.get(i + 1) == Text.LINE_FEED) {
                    elements.remove(i + 1);
                }
                elements.remove(i);
                continue;
            }
            hasBody = true;
            var body = layout.body(element);
            if (body != null) {
                elements.set(i, new TooltipComponentIcon(body, false));
            }
        }
        var footer = layout.footer(hasBody);
        if (footer != null) {
            if (!isBreak(elements.getLast())) {
                elements.add(Text.LINE_FEED);
            }
            elements.add(new TooltipComponentIcon(footer, false));
            text.moveCursorToEnd();
        }
        text.getAsText().clearCache();
    }

    private static boolean isInline(List<Object> elements, int i) {
        return i > 0 && !isBreak(elements.get(i - 1)) ||
            i + 1 < elements.size() && !isBreak(elements.get(i + 1));
    }

    private static boolean isBreak(Object element) {
        return element == Text.LINE_FEED || element instanceof ITextLine;
    }

    @Nullable
    private static TooltipStyle style(RichTooltipEvent.Gather.Post event) {
        var stack = event.getItemStack();
        if (!stack.isEmpty()) {
            return TooltipStyle.forItem(stack);
        }
        if (!(event.getGuiContext() instanceof ModularGuiContext context)) {
            return null;
        }
        var widget = context.getTopHovered();
        if (widget instanceof FluidSlot slot) {
            return TooltipStyle.forIngredient(slot.getFluidStack());
        }
        if (widget instanceof ChemicalTankWidget tank) {
            return TooltipStyle.forIngredient(tank.getChemicalStack());
        }
        var displayed = hoveredIngredient(context);
        return displayed == null ? null : TooltipStyle.forIngredient(displayed.getIngredient());
    }

    @Nullable
    public static ITypedIngredient<?> hoveredIngredient(ModularGuiContext context) {
        if (!(context.getTopHovered() instanceof ISlottedRecipeWidget slots)) {
            return null;
        }
        return slots.getSlotUnderMouse(context.getMouseX(), context.getMouseY())
            .flatMap(hit -> hit.slot().getDisplayedIngredient())
            .orElse(null);
    }
}
