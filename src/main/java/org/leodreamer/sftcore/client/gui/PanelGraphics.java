package org.leodreamer.sftcore.client.gui;

import net.minecraft.client.gui.GuiGraphics;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public final class PanelGraphics {

    private PanelGraphics() {}

    public static void bevel(GuiGraphics g, int x, int y, int w, int h, int face, int top, int bottom) {
        g.fill(x, y, x + w, y + h, bottom);
        g.fill(x, y, x + w - 1, y + h - 1, top);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, face);
    }
}
