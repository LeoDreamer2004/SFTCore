package org.leodreamer.sftcore.client.gui.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.ComponentCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Unit;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder.*;

/** A shared marker column keeps labels, notes and wrapped lines aligned across fonts. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record TooltipListRow(FormattedCharSequence marker, List<FormattedCharSequence> lines, int indent, int width)
    implements ClientTooltipComponent {

    private static final int LINE_HEIGHT = 10;

    @Nullable
    static TooltipListRow create(FormattedText text, Font font, int limit) {
        var content = new Content();
        text.visit(content, Style.EMPTY);
        var body = content.body.getResult();
        if (body == null || content.marker == null) {
            return null;
        }
        int indent = font.width(BULLET);
        var lines = font.split(body, Math.max(1, limit - indent));
        int width = 0;
        for (var line : lines) {
            width = Math.max(width, font.width(line));
        }
        return new TooltipListRow(content.marker, lines, indent, indent + width);
    }

    @Override
    public int getWidth(Font font) {
        return width;
    }

    @Override
    public int getHeight() {
        return lines.size() * LINE_HEIGHT;
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        var graphics = new TooltipGraphics(font, matrix, buffers);
        graphics.text(marker, x, y, -1);
        for (var line : lines) {
            graphics.text(line, x + indent, y, -1);
            y += LINE_HEIGHT;
        }
    }

    /** Strip only the leading marker, keeping the original styling of translated arguments and siblings. */
    private static final class Content implements FormattedText.StyledContentConsumer<Unit> {

        private final ComponentCollector body = new ComponentCollector();
        private @Nullable FormattedCharSequence marker;

        @Override
        public Optional<Unit> accept(Style style, String text) {
            if (text.isEmpty()) {
                return Optional.empty();
            }
            if (marker == null) {
                if (text.startsWith(BULLET)) {
                    marker = FormattedCharSequence.forward(BULLET, style);
                    text = text.substring(BULLET.length());
                } else if (text.startsWith(INDENT)) {
                    marker = FormattedCharSequence.EMPTY;
                    text = text.substring(INDENT.length());
                } else if (text.startsWith(POINT) || text.startsWith(DETAIL)) {
                    // Older GTM translations encode both colors inline.
                    boolean point = text.startsWith(POINT);
                    marker = point ? FormattedCharSequence.forward(BULLET, style.applyFormat(ChatFormatting.GOLD)) :
                        FormattedCharSequence.EMPTY;
                    text = text.substring(point ? POINT.length() : DETAIL.length());
                    style = style.applyFormat(ChatFormatting.GRAY);
                } else {
                    return FormattedText.STOP_ITERATION;
                }
            }
            if (!text.isEmpty()) {
                body.append(FormattedText.of(text, style));
            }
            return Optional.empty();
        }
    }
}
