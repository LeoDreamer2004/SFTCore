package org.leodreamer.sftcore.client.gui.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Keep advanced identifiers and mod attribution inside the plate, below the description. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class TooltipFooter implements ClientTooltipComponent {

    private static final int LINE_HEIGHT = 10;
    private final TooltipPlate plate;
    private final List<FormattedCharSequence> source;
    private final List<FormattedCharSequence> identifier;
    private final boolean hasBody;
    private final int width;
    private final int height;

    TooltipFooter(TooltipPlate plate, Font font, int limit, @Nullable String name, boolean showId, boolean hasBody) {
        this.plate = plate;
        this.hasBody = hasBody;
        // JEI may wrap the same attribution in several independently colored siblings.
        source = name == null ? List.of() :
            font.split(Component.literal(name).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC), limit);
        identifier = showId ? font.split(Component.literal(plate.style.id().toString()), limit) : List.of();
        int measured = 0;
        for (var line : source) {
            measured = Math.max(measured, font.width(line));
        }
        for (var line : identifier) {
            measured = Math.max(measured, font.width(line));
        }
        boolean stamp = plate.style.theme().hasStamp(Math.max(measured, plate.getWidth(font)));
        width = stamp ? Math.min(limit, measured + TooltipGraphics.STAMP_SIZE + 5) : measured;
        int rows = (hasBody ? 6 : 3) + LINE_HEIGHT * (source.size() + identifier.size());
        height = stamp ? Math.max(rows, TooltipGraphics.STAMP_SIZE) : rows;
    }

    @Override
    public int getWidth(Font font) {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        var graphics = new TooltipGraphics(font, matrix, buffers);
        var theme = plate.style.theme();
        if (hasBody) {
            int gap = theme.hasStamp(plate.width()) && getHeight() <= TooltipGraphics.STAMP_SIZE + 2 ?
                TooltipGraphics.STAMP_SIZE + 3 : 0;
            graphics.rect(x, y, plate.width() - gap, 1, theme.rule);
        }
        int next = y + (hasBody ? 5 : 1);
        for (var line : identifier) {
            graphics.text(line, x, next, 0xff777b82);
            next += LINE_HEIGHT;
        }
        for (var line : source) {
            graphics.text(line, x, next, -1);
            next += LINE_HEIGHT;
        }
    }
}
