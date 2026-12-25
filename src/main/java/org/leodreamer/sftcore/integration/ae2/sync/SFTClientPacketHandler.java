package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.integration.ae2.feature.IGTTransferPanel;
import org.leodreamer.sftcore.integration.ae2.feature.IReceivePrompt;
import org.leodreamer.sftcore.integration.jei.JeiMeCache;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import appeng.client.gui.me.items.PatternEncodingTermScreen;

final class SFTClientPacketHandler {

    private SFTClientPacketHandler() {}

    static void handle(JeiNetwork.Reply packet) {
        JeiMeCache.receive(packet);
    }

    static void handle(AvailableGTMachinesPacket packet) {
        var current = Minecraft.getInstance().screen;
        if (
            current instanceof PatternEncodingTermScreen<?> screen &&
                screen.getMenu().containerId == packet.containerId()
        ) {
            ((IGTTransferPanel) screen).sftcore$gtPanel().setRows(packet.rows());
        }
    }

    static void handle(PromptSyncPacket packet) {
        var current = Minecraft.getInstance().screen;
        if (
            current instanceof AbstractContainerScreen<?> screen &&
                screen.getMenu().containerId == packet.containerId() && current instanceof IReceivePrompt receiver
        ) {
            receiver.sftcore$onReceive(packet.prompt());
        }
    }
}
