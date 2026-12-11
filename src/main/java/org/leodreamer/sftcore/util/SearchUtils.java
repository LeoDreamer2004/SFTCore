package org.leodreamer.sftcore.util;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public final class SearchUtils {

    private SearchUtils() {}

    public static ItemStack getItemCuriosEquipped(Player player, Item item) {
        if (!GTCEu.Mods.isCuriosLoaded()) {
            return ItemStack.EMPTY;
        }
        return CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.findFirstCurio(item))
            .map(SlotResult::stack).orElse(ItemStack.EMPTY);
    }

    public static ItemStack getItemInventoryEquipped(Player player, Item item) {
        for (var stack : player.getInventory().items) {
            if (stack.is(item)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack getItemEquipped(Player player, Item item) {
        var stack = getItemCuriosEquipped(player, item);
        return stack.isEmpty() ? getItemInventoryEquipped(player, item) : stack;
    }
}
