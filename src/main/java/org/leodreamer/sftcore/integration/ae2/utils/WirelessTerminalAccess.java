package org.leodreamer.sftcore.integration.ae2.utils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import appeng.api.networking.IGrid;
import appeng.helpers.WirelessTerminalMenuHost;
import appeng.integration.modules.curios.CuriosIntegration;
import appeng.items.tools.powered.WirelessTerminalItem;
import appeng.menu.locator.ItemMenuHostLocator;
import appeng.menu.locator.MenuLocators;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record WirelessTerminalAccess(WirelessTerminalMenuHost<?> host, IGrid grid, ItemMenuHostLocator locator) {

    public static boolean isPresent(Player player) {
        return find(player, Function.identity()) != null;
    }

    public static @Nullable WirelessTerminalAccess connected(ServerPlayer player) {
        return find(player, locator -> {
            var stack = locator.locateItem(player);
            if (!(stack.getItem() instanceof WirelessTerminalItem terminal)) {
                return null;
            }
            var grid = terminal.getLinkedGrid(stack, player.level(), null);
            if (grid == null) {
                return null;
            }
            var host = terminal.getMenuHost(player, locator, null);
            if (host == null || !host.getLinkStatus().connected()) {
                return null;
            }
            return new WirelessTerminalAccess(host, grid, locator);
        });
    }

    private static <T> @Nullable T find(Player player, Function<ItemMenuHostLocator, T> resolve) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).getItem() instanceof WirelessTerminalItem) {
                var result = resolve.apply(MenuLocators.forInventorySlot(slot));
                if (result != null) {
                    return result;
                }
            }
        }
        var curios = player.getCapability(CuriosIntegration.ITEM_HANDLER);
        if (curios != null) {
            for (int slot = 0; slot < curios.getSlots(); slot++) {
                if (curios.getStackInSlot(slot).getItem() instanceof WirelessTerminalItem) {
                    var result = resolve.apply(MenuLocators.forCurioSlot(slot));
                    if (result != null) {
                        return result;
                    }
                }
            }
        }
        return null;
    }
}
