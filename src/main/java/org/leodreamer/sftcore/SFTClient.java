package org.leodreamer.sftcore;

import org.leodreamer.sftcore.client.gui.WirelessHudOverlay;
import org.leodreamer.sftcore.integration.ponder.SFTPonderPlugin;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

public class SFTClient {

    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(SFTCore.id("wireless_hud"), new WirelessHudOverlay());
    }

    public static void init() {
        PonderIndex.addPlugin(new SFTPonderPlugin());
    }
}
