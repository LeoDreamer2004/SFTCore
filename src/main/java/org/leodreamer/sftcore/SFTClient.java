package org.leodreamer.sftcore;

import org.leodreamer.sftcore.client.gui.WirelessHudOverlay;
import org.leodreamer.sftcore.client.renderer.ContainedItemRenderer;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.ponder.SFTPonderPlugin;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public class SFTClient {

    public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return ContainedItemRenderer.INSTANCE;
            }
        }, SFTItems.VIRTUAL_ITEM_PROVIDER.get(), SFTItems.ORDER.get());
    }

    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(SFTCore.id("wireless_hud"), new WirelessHudOverlay());
    }

    public static void init() {
        PonderIndex.addPlugin(new SFTPonderPlugin());
    }
}
