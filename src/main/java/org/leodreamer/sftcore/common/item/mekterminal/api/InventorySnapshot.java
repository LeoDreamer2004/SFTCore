package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class InventorySnapshot {

    static final InventorySnapshot UNLIMITED = new InventorySnapshot(true);

    private final Object2IntOpenHashMap<Item> counts = new Object2IntOpenHashMap<>();
    private final boolean unlimited;

    private InventorySnapshot(boolean unlimited) {
        this.unlimited = unlimited;
    }

    static InventorySnapshot of(Player player) {
        if (player.getAbilities().instabuild) {
            return UNLIMITED;
        }

        var snapshot = new InventorySnapshot(false);
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                snapshot.counts.addTo(stack.getItem(), stack.getCount());
            }
        }

        return snapshot;
    }

    boolean unlimited() {
        return unlimited;
    }

    int count(Item item) {
        return unlimited ? Integer.MAX_VALUE : counts.getInt(item);
    }

    boolean tryTake(Item item) {
        if (unlimited) {
            return true;
        }
        int count = counts.getInt(item);
        if (count <= 0) {
            return false;
        }
        counts.put(item, count - 1);
        return true;
    }
}
