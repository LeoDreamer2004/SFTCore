package org.leodreamer.sftcore.client.gui;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import javax.annotation.ParametersAreNonnullByDefault;

/** A measured label that scales down only when it exceeds its available width. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record FittedText(FormattedCharSequence text, int width) {

    public static FittedText of(Component component) {
        var text = component.getVisualOrderText();
        return new FittedText(text, Minecraft.getInstance().font.width(text));
    }

    public static FittedText of(String text) {
        return of(Component.literal(text));
    }

    public void draw(GuiGraphics graphics, int x, int y, int color, int available) {
        if (available <= 0) {
            return;
        }
        var font = Minecraft.getInstance().font;
        if (width <= available) {
            graphics.drawString(font, text, x, y, color, false);
        } else {
            float scale = (float) available / width;
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(x, y + (1 - scale) * 4, 0);
            pose.scale(scale, scale, 1);
            graphics.drawString(font, text, 0, 0, color, false);
            pose.popPose();
        }
    }
}
