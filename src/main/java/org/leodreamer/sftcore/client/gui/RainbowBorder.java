package org.leodreamer.sftcore.client.gui;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class RainbowBorder {

    private static final int CYCLE_MILLIS = 4000;

    private RainbowBorder() {}

    public static void draw(GuiGraphics graphics, int x, int y, int width, int height) {
        float hue = Math.floorMod(Util.getMillis(), CYCLE_MILLIS) / (float) CYCLE_MILLIS;
        int topLeft = color(hue);
        int topRight = color(hue + 0.25f);
        int bottomRight = color(hue + 0.5f);
        int bottomLeft = color(hue + 0.75f);

        var vertices = graphics.bufferSource().getBuffer(RenderType.guiOverlay());
        var pose = graphics.pose().last().pose();
        int right = x + width;
        int bottom = y + height;
        edge(vertices, pose, x, y, right, y, topLeft, topRight);
        edge(vertices, pose, right, y, right, bottom, topRight, bottomRight);
        edge(vertices, pose, right, bottom, x, bottom, bottomRight, bottomLeft);
        edge(vertices, pose, x, bottom, x, y, bottomLeft, topLeft);
    }

    private static int color(float hue) {
        return Mth.hsvToArgb(hue % 1.0f, 0.8f, 1.0f, 255);
    }

    private static void edge(
        VertexConsumer vertices, Matrix4f pose, int x1, int y1, int x2, int y2, int startColor, int endColor
    ) {
        // Clockwise edges extend one pixel inward, leaving the item icon untouched.
        int insetX = Integer.signum(y1 - y2);
        int insetY = Integer.signum(x2 - x1);
        vertices.addVertex(pose, x1, y1, 0).setColor(startColor);
        vertices.addVertex(pose, x1 + insetX, y1 + insetY, 0).setColor(startColor);
        vertices.addVertex(pose, x2 + insetX, y2 + insetY, 0).setColor(endColor);
        vertices.addVertex(pose, x2, y2, 0).setColor(endColor);
    }
}
