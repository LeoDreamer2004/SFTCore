package org.leodreamer.sftcore.client.gui.tooltip;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;

import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

/** Give the existing molecule renderer a centered drawing surface, without rebuilding its geometry. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record StructurePanel(TooltipPlate plate, ClientTooltipComponent diagram, int limit) implements ClientTooltipComponent {

    private static final int PADDING = 4;

    @Override
    public int getWidth(Font font) {
        return Math.min(limit, diagram.getWidth(font) + 2 * PADDING);
    }

    @Override
    public int getHeight() {
        return diagram.getHeight() + 2 * PADDING + 2;
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        var graphics = new TooltipGraphics(font, matrix, buffers);
        graphics.rect(x, y + 1, plate.width(), getHeight() - 3, 0xff111e2c);
        for (int row = PADDING; row < getHeight() - PADDING; row += 6) {
            graphics.gridRow(x + PADDING, x + plate.width() - PADDING, y + row);
        }
        diagram.renderText(font, x + (plate.width() - diagram.getWidth(font)) / 2, y + PADDING + 1, matrix, buffers);
    }
}
