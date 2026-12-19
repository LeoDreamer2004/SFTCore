package org.leodreamer.sftcore.client.gui.tooltip;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import org.joml.Matrix4f;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.tooltip.TooltipTheme.GREGTECH;
import static org.leodreamer.sftcore.client.gui.tooltip.TooltipTheme.mix;

/** The first line owns this draw's layout. Nested and pinned tooltips never share a current stack. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class TooltipPlate implements ClientTooltipComponent {

    private static final int BORDER_X = 7;
    private static final int BORDER_Y = 5;
    private static final int STRIPES = 20;
    private static final int ICON_WIDTH = 12;
    private static final int LINE_HEIGHT = 10;

    final TooltipStyle style;
    private final List<FormattedCharSequence> title;
    private final int leading;
    private final int trailing;
    private final int titleWidth;
    private int width;
    private int height;
    private int horizontalPadding;
    private int bottomPadding;

    TooltipPlate(TooltipStyle style, FormattedText name, Font font, int limit) {
        this.style = style;
        leading = style.icon() == null ? 2 : ICON_WIDTH + 2;
        trailing = style.tier().isEmpty() ? STRIPES : Math.max(22, font.width(style.tier()) + 7) + 4;
        title = font.split(name, Math.max(1, limit - leading - trailing));
        int measured = style.theme() == GREGTECH ? Math.min(70, limit) : leading + trailing;
        for (var line : title) {
            measured = Math.max(measured, leading + font.width(line) + trailing);
        }
        titleWidth = measured;
        width = titleWidth;
    }

    @Override
    public int getWidth(Font font) {
        return titleWidth;
    }

    @Override
    public int getHeight() {
        return Math.max(1, title.size()) * LINE_HEIGHT + 6;
    }

    int width() {
        return width;
    }

    /** Called after all other mods have inserted and wrapped their lines. Use their actual bounds. */
    void size(int w, int h, int horizontalSpace, int bottomSpace) {
        width = w;
        height = h;
        // A positioner near a screen edge may only leave room for the vanilla border.
        horizontalPadding = Math.clamp(horizontalSpace, 4, BORDER_X);
        bottomPadding = Math.clamp(bottomSpace, 3, BORDER_Y);
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        var graphics = new TooltipGraphics(font, matrix, buffers);
        var theme = style.theme();
        if (height > 0) {
            drawPanel(graphics, theme, x, y);
        }
        int tint = style.tint();
        if (style.icon() != null) {
            graphics.icon(style.icon(), x + 2, y, tint);
        }
        if (!style.tier().isEmpty()) {
            graphics.tier(x + width, y - 2, style.tier(), tint);
        } else {
            graphics.stripes(x + width - trailing + 4, y + 1, mix(theme.background, style.accent(), .65f));
        }
        int ink = mix(tint, -1, .62f);
        for (int i = 0; i < title.size(); i++) {
            graphics.text(title.get(i), x + leading, y + 1 + LINE_HEIGHT * i, ink);
        }
    }

    private void drawPanel(TooltipGraphics graphics, TooltipTheme theme, int x, int y) {
        int header = getHeight() + 3;
        int panelHeight = height <= getHeight() + 2 ? header : height + BORDER_Y + bottomPadding;
        graphics.panel(
            x - horizontalPadding, y - BORDER_Y, width + 2 * horizontalPadding, panelHeight, header, style
        );
        if (theme.hasStamp(width) && height - getHeight() >= TooltipGraphics.STAMP_SIZE) {
            // Anchor to the frame, independent of the host's extra gap after the title.
            int inset = Math.min(horizontalPadding, panelHeight - header - TooltipGraphics.STAMP_SIZE);
            graphics.stamp(x + width, y - BORDER_Y + panelHeight - inset, theme);
        }
    }
}
