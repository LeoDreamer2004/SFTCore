package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.machine.trait.MEInputBuffer;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IDistinctPart;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.multiblock.IMEStockingPart;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

import appeng.api.config.Actionable;
import appeng.api.networking.storage.IStorageService;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.function.Predicate;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEStockingInputPartMachine extends MEInputPartMachine implements IMEStockingPart {

    @SaveField
    @SyncToClient
    @Getter
    private boolean autoPull;

    @SaveField
    @Getter
    private int minStackSize = 1;

    @SaveField
    @Getter
    private int ticksPerCycle = ConfigHolder.INSTANCE.compat.ae2.updateIntervals;

    @Setter
    private Predicate<GenericStack> autoPullTest = stack -> false;

    public MEStockingInputPartMachine(BlockEntityCreationInfo info) {
        super(info);
        buffer.useNetworkStock(this::extract);
        setOffsetBound(ticksPerCycle);
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String name) {
        super.addedToController(controller, name);
        IMEStockingPart.super.addedToController(controller, name);
        updateInventorySubscription();
    }

    @Override
    public void removedFromController(MultiblockControllerMachine controller) {
        super.removedFromController(controller);
        if (!isFormed()) {
            IMEStockingPart.super.removedFromController(controller);
            updateInventorySubscription();
        }
    }

    @Override
    public void setDistinct(boolean distinct) {
        super.setDistinct(distinct);
        if (!isRemote() && !distinct) {
            validateConfig();
        }
    }

    @Override
    public boolean testConfiguredInOtherPart(@Nullable GenericStack stack) {
        if (stack == null || isDistinct() || !isFormed()) {
            return false;
        }
        // getControllers() copies the whole set. Auto-pull may test many keys in one cycle.
        synchronized (controllers) {
            for (var controller : controllers) {
                for (var part : controller.getParts()) {
                    if (
                        part == this || !(part instanceof IMEStockingPart stocking) ||
                            part instanceof IDistinctPart distinct && distinct.isDistinct()
                    ) {
                        continue;
                    }
                    if (stocking.getSlotList().hasStackInConfig(stack, false)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void configure(int index, @Nullable GenericStack stack) {
        if (stack != null && (buffer.hasStackInConfig(stack, false) || testConfiguredInOtherPart(stack))) {
            return;
        }
        super.configure(index, stack);
    }

    @Override
    protected boolean shouldSubscribe() {
        return (!autoPull || isFormed()) && super.shouldSubscribe();
    }

    @Override
    public boolean shouldSyncME() {
        return getOffsetTimer() % Math.max(1, ticksPerCycle) == 0;
    }

    private long extract(AEKey key, int amount, boolean simulate) {
        var grid = getMainNode().getGrid();
        if (grid == null || !isOnline() || !isWorkingEnabled()) {
            return 0;
        }
        return grid.getStorageService().getInventory().extract(
            key, amount, simulate ? Actionable.SIMULATE : Actionable.MODULATE, actionSource
        );
    }

    @Override
    protected void syncME(IStorageService service) {
        if (autoPull) {
            refreshList(service);
            return;
        }
        validateConfig();
        for (var slot : buffer.getInventory()) {
            var config = slot.getConfig();
            if (config == null) {
                continue;
            }
            long available = service.getInventory()
                .extract(config.what(), Long.MAX_VALUE, Actionable.SIMULATE, actionSource);
            slot.setStock(available >= minStackSize ? new GenericStack(config.what(), available) : null);
        }
    }

    // Compare items with buckets instead of letting every 1,000 mB outrank 999 items.
    private static double units(GenericStack stack) {
        return (double) stack.amount() / stack.what().getAmountPerUnit();
    }

    private void refreshList(IStorageService service) {
        var best = new PriorityQueue<>(
            MEInputBuffer.SIZE, Comparator.comparingDouble(MEStockingInputPartMachine::units)
        );
        for (var entry : service.getCachedInventory()) {
            var key = entry.getKey();
            long amount = entry.getLongValue();
            if (amount < minStackSize || !(key instanceof AEItemKey || key instanceof AEFluidKey)) {
                continue;
            }
            var smallest = best.peek();
            if (
                best.size() == MEInputBuffer.SIZE && smallest != null &&
                    (double) amount / key.getAmountPerUnit() <= units(smallest)
            ) {
                continue;
            }
            if (!autoPullTest.test(new GenericStack(key, 1))) {
                continue;
            }
            long available = service.getInventory().extract(key, amount, Actionable.SIMULATE, actionSource);
            if (available >= minStackSize) {
                best.add(new GenericStack(key, available));
                if (best.size() > MEInputBuffer.SIZE) {
                    best.remove();
                }
            }
        }
        buffer.clearInventory(best.size());
        while (!best.isEmpty()) {
            var stack = best.remove();
            var slot = buffer.getConfigurableSlot(best.size());
            slot.setConfig(new GenericStack(stack.what(), 1));
            slot.setStock(stack);
        }
    }

    @Override
    public void setAutoPull(boolean enabled) {
        if (autoPull == enabled) {
            return;
        }
        autoPull = enabled;
        if (!isRemote()) {
            syncDataHolder.markClientSyncFieldDirty("autoPull");
            buffer.clearInventory(0);
            var grid = getMainNode().getGrid();
            if (enabled && isFormed() && grid != null && isOnline() && isWorkingEnabled()) {
                refreshList(grid.getStorageService());
            }
            updateInventorySubscription();
            setChanged();
        }
    }

    @Override
    public void setMinStackSize(int size) {
        minStackSize = Math.max(1, size);
        setChanged();
    }

    @Override
    public void setTicksPerCycle(int interval) {
        ticksPerCycle = Math.clamp(interval, 1, 200);
        setOffsetBound(ticksPerCycle);
        setChanged();
    }

    @Override
    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        if (!isRemote()) {
            setAutoPull(!autoPull);
            context.getPlayer().sendSystemMessage(
                Component.translatable(
                    autoPull ? "gui.gtceu.machine.me_stocking.auto_pull.enabled" :
                        "gui.gtceu.machine.me_stocking.auto_pull.disabled"
                )
            );
        }
        return InteractionResult.sidedSuccess(isRemote());
    }
}
