package org.leodreamer.sftcore.integration.ftbquests;

import net.minecraft.MethodsReturnNonnullByDefault;

import appeng.api.networking.IGrid;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CraftingReceipts {

    private static final int MAX_KEYS = 1024;
    private static final int LIFETIME = 200;

    private final KeyCounter peaks = new KeyCounter();
    private final Object2LongLinkedOpenHashMap<AEKey> expiry = new Object2LongLinkedOpenHashMap<>();

    @Nullable
    public static QuestDetectorBlockEntity find(@Nullable IGrid grid) {
        if (grid == null) {
            return null;
        }
        var nodes = grid.getMachineNodes(QuestDetectorBlockEntity.class).iterator();
        if (!nodes.hasNext()) {
            return null;
        }
        var node = nodes.next();
        return !nodes.hasNext() && node.isActive() ? (QuestDetectorBlockEntity) node.getOwner() : null;
    }

    void record(AEKey key, long amount, long now) {
        if (!(key instanceof AEItemKey || key instanceof AEFluidKey) || amount <= 0) {
            return;
        }
        if (expiry.getLong(key) > now && peaks.get(key) > amount) {
            return;
        }
        peaks.set(key, amount);
        expiry.putAndMoveToLast(key, now + LIFETIME);
        if (expiry.size() > MAX_KEYS) {
            removeFirst();
        }
    }

    KeyCounter recent(long now) {
        while (!expiry.isEmpty() && expiry.getLong(expiry.firstKey()) <= now) {
            removeFirst();
        }
        return peaks;
    }

    private void removeFirst() {
        peaks.remove(expiry.firstKey());
        expiry.removeFirstLong();
    }
}
