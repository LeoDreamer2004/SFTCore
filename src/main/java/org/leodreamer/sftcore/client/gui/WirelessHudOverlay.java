package org.leodreamer.sftcore.client.gui;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.util.SearchUtils;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.item.armor.ArmorUtils;
import com.gregtechceu.gtceu.api.item.component.IItemHUDProvider;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

public class WirelessHudOverlay implements LayeredDraw.Layer {

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (
            player == null || client.level == null || !client.isWindowActive() ||
                client.getDebugOverlay().showDebugScreen() || client.options.hideGui
        ) {
            return;
        }
        var stack = SearchUtils.getItemEquipped(player, SFTItems.WIRELESS_ENERGY_TERMINAL.asItem());
        if (stack.getItem() instanceof ComponentItem item) {
            var hud = new ArmorUtils.ModularHUD();
            for (var behavior : item.getComponents()) {
                if (behavior instanceof IItemHUDProvider provider) {
                    IItemHUDProvider.tryDrawHud(provider, stack, hud, graphics);
                }
            }
            hud.draw(graphics);
        }
    }
}
