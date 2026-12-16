package org.leodreamer.sftcore.client.gui;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.config.SFTClientConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class WirelessHudOverlay implements LayeredDraw.Layer {

    private static List<Component> lines = List.of();

    public static void update(List<Component> snapshot) {
        lines = snapshot;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        lines = List.of();
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (
            lines.isEmpty() || player == null || client.level == null || !client.isWindowActive() ||
                client.getDebugOverlay().showDebugScreen() || client.options.hideGui
        ) {
            return;
        }
        int width = 0;
        for (var line : lines) {
            width = Math.max(width, client.font.width(line));
        }
        var location = SFTClientConfig.HUD_LOCATION.get();
        int offsetY = SFTClientConfig.HUD_OFFSET_Y.getAsInt();
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int x = switch (location) {
            case LEFT_UPPER, LEFT_LOWER -> 1;
            case RIGHT_UPPER, RIGHT_LOWER -> screenWidth - width - 1;
            case MIDDLE_UPPER, MIDDLE_LOWER -> (screenWidth - width) / 2 + 1;
        } + SFTClientConfig.HUD_OFFSET_X.getAsInt();
        int y = switch (location) {
            case LEFT_UPPER, RIGHT_UPPER, MIDDLE_UPPER -> 1 + offsetY;
            case LEFT_LOWER, RIGHT_LOWER, MIDDLE_LOWER -> screenHeight - client.font.lineHeight * lines.size() - 1 -
                offsetY;
        };
        for (var line : lines) {
            graphics.drawString(client.font, line, x, y, 0xFFFFFF, false);
            y += client.font.lineHeight;
        }
    }
}
