package org.leodreamer.sftcore.client.gui.tooltip;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.config.SFTClientConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import brachy.modularui.drawable.text.TextRenderer;
import brachy.modularui.screen.event.RichTooltipEvent;
import com.mojang.datafixers.util.Either;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class AlloyTooltips {

    private record Element(ClientTooltipComponent renderer) implements TooltipComponent {}

    private AlloyTooltips() {}

    @SubscribeEvent
    public static void registerFactory(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(Element.class, Element::renderer);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void gather(RenderTooltipEvent.GatherComponents event) {
        var stack = event.getItemStack();
        if (!stack.isEmpty() && SFTClientConfig.ALLOY_TOOLTIPS.getAsBoolean()) {
            var font = ClientHooks.getTooltipFont(stack, Minecraft.getInstance().font);
            decorate(
                event.getTooltipElements(), TooltipStyle.forItem(stack), font,
                event.getScreenWidth(), event.getMaxWidth()
            );
        }
    }

    public static void prepareIngredient(
        Object ingredient, List<Either<FormattedText, TooltipComponent>> lines, Font font
    ) {
        if (!SFTClientConfig.ALLOY_TOOLTIPS.getAsBoolean()) {
            return;
        }
        var style = TooltipStyle.forIngredient(ingredient);
        if (style != null) {
            decorate(lines, style, font, Minecraft.getInstance().getWindow().getGuiScaledWidth(), -1);
        }
    }

    private static void decorate(
        List<Either<FormattedText, TooltipComponent>> lines, TooltipStyle style,
        Font font, int screenWidth, int maxWidth
    ) {
        if (lines.isEmpty()) {
            return;
        }
        var title = lines.getFirst().left().orElse(null);
        if (title == null) {
            return;
        }
        var layout = new TooltipLayout(style, title, font, screenWidth, maxWidth);
        lines.set(0, Either.right(new Element(layout.plate)));
        for (int i = lines.size() - 1; i > 0; i--) {
            var line = lines.get(i);
            var text = line.left().orElse(null);
            if (text != null && layout.collectMetadata(text)) {
                lines.remove(i);
                continue;
            }
            var body = layout.body(text != null ? text : line.right().orElseThrow());
            if (body != null) {
                lines.set(i, Either.right(new Element(body)));
            }
        }
        var footer = layout.footer(lines.size() > 1);
        if (footer != null) {
            lines.add(Either.right(new Element(footer)));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void background(RenderTooltipEvent.Color event) {
        var lines = event.getComponents();
        if (lines.isEmpty() || !(lines.getFirst() instanceof TooltipPlate plate)) {
            return;
        }
        int width = 0;
        int height = lines.size() == 1 ? -2 : 0;
        if (event instanceof RichTooltipEvent.Color) {
            // RichText has already measured its actual line breaks, spacers and inline drawables.
            width = (int) TextRenderer.SHARED.getLastWidth();
            height = (int) TextRenderer.SHARED.getLastHeight();
        } else {
            for (var line : lines) {
                width = Math.max(width, line.getWidth(event.getFont()));
                height += line.getHeight();
            }
        }
        var graphics = event.getGraphics();
        int horizontalSpace = Math.min(event.getX(), graphics.guiWidth() - event.getX() - width);
        plate.size(width, height, horizontalSpace, graphics.guiHeight() - event.getY() - height);
        // Let the normal renderer own positioning, cancellation, depth and both component passes.
        event.setBackground(0);
        event.setBorderStart(0);
        event.setBorderEnd(0);
    }
}
