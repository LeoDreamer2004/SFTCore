package org.leodreamer.sftcore.client.gui;

import org.leodreamer.sftcore.common.config.WirelessConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class WirelessHudLayout {

    private final List<Component> lines = new ArrayList<>();

    private int width;

    public void newString(Component text) {
        lines.add(text);
        width = Math.max(width, Minecraft.getInstance().font.width(text));
    }

    public void draw(GuiGraphics graphics) {
        var client = Minecraft.getInstance();
        var config = WirelessConfig.INSTANCE.hud;
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int x = switch (config.hudLocation) {
            case LEFT_UPPER, LEFT_LOWER -> 1;
            case RIGHT_UPPER, RIGHT_LOWER -> screenWidth - width + 1;
            case MIDDLE_UPPER, MIDDLE_LOWER -> (screenWidth - width) / 2 + 1;
        } + config.hudOffsetX;
        int y = switch (config.hudLocation) {
            case LEFT_UPPER, RIGHT_UPPER, MIDDLE_UPPER -> 1 + config.hudOffsetY;
            case LEFT_LOWER, RIGHT_LOWER, MIDDLE_LOWER -> screenHeight - client.font.lineHeight * lines.size() - 1 -
                config.hudOffsetY;
        };
        for (var line : lines) {
            graphics.drawString(client.font, line, x, y, 0xFFFFFF, false);
            y += client.font.lineHeight;
        }
    }

    public void reset() {
        lines.clear();
        width = 0;
    }
}
