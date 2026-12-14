package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.common.data.SFTDataComponents;

import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEOutputBuffer extends KeyStorage {

    public long insert(@Nullable AEKey key, long amount, boolean simulate) {
        if (key == null || amount <= 0) {
            return 0;
        }
        long stored = storage.getLong(key);
        long accepted = Math.min(Long.MAX_VALUE - stored, amount);
        if (!simulate && accepted > 0) {
            storage.put(key, stored + accepted);
            onChanged();
        }
        return accepted;
    }

    public void flush(IGridConnectedMachine machine, IActionSource source) {
        var grid = machine.getMainNode().getGrid();
        if (grid != null && !isEmpty() && machine.updateMEStatus()) {
            insertInventory(grid.getStorageService().getInventory(), source);
        }
    }

    public void saveToItem(ItemStack stack) {
        if (!isEmpty()) {
            stack.set(
                SFTDataComponents.ME_OUTPUT_BUFFER, storage.object2LongEntrySet().stream()
                    .map(entry -> new GenericStack(entry.getKey(), entry.getLongValue())).toList()
            );
        }
    }

    public void restore(List<GenericStack> contents, Predicate<AEKey> accepts) {
        for (var stack : contents) {
            if (stack.amount() > 0 && accepts.test(stack.what())) {
                storage.put(stack.what(), stack.amount());
            }
        }
    }
}
