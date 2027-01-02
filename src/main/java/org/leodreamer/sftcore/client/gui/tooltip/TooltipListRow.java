package org.leodreamer.sftcore.client.gui.tooltip;

import org.leodreamer.sftcore.client.gui.ChineseLineWrap;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.ComponentCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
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

/** Descriptions use the full row. Labels, notes and their continuations share a marker column. */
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
        if (content.marker == null || body == null) {
            // Leave short, unmarked lines to the host, including any mod-specific text renderers.
            if (!content.multiline && font.width(text) <= limit) {
                return null;
            }
            return wrap(text, font, limit, FormattedCharSequence.EMPTY, 0);
        }
        int indent = font.width(BULLET);
        int available = Math.max(1, limit - indent);
        int measured = font.width(body);
        if (measured <= available && !content.multiline) {
            var line = Language.getInstance().getVisualOrder(body);
            return new TooltipListRow(content.marker, List.of(line), indent, indent + measured);
        }
        return wrap(body, font, available, content.marker, indent);
    }

    private static TooltipListRow wrap(
        FormattedText body, Font font, int available, FormattedCharSequence marker, int indent
    ) {
        var lines = body.getString().codePoints().anyMatch(Character::isIdeographic) ?
            Language.getInstance().getVisualOrder(ChineseLineWrap.split(font.getSplitter(), body, available)) :
            font.split(body, available);
        int width = 0;
        for (var line : lines) {
            width = Math.max(width, font.width(line));
        }
        return new TooltipListRow(marker, lines, indent, indent + width);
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
        private boolean started;
        private boolean multiline;

        @Override
        public Optional<Unit> accept(Style style, String text) {
            if (text.isEmpty()) {
                return Optional.empty();
            }
            multiline |= text.indexOf('\n') >= 0;
            if (!started) {
                started = true;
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
                }
            }
            if (marker != null && !text.isEmpty()) {
                body.append(FormattedText.of(text, style));
            }
            return Optional.empty();
        }
    }
}
