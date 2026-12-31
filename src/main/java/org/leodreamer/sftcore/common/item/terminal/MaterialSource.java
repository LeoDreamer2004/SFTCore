package org.leodreamer.sftcore.common.item.terminal;

import com.gregtechceu.gtceu.api.multiblock.util.AutobuildHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import appeng.items.tools.powered.WirelessTerminalItem;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Predicate;

final class MaterialSource {

    private final Player player;
    private final IActionSource source;
    @Nullable
    private final MEStorage network;
    @Nullable
    private final IItemHandler inventory;

    MaterialSource(Player player, ItemStack tool, boolean useAE) {
        this.player = player;
        source = IActionSource.ofPlayer(player);
        inventory = player.getCapability(Capabilities.ItemHandler.ENTITY);
        var grid = useAE ? AutobuildHelper.AEWrapper.getLinkedGrid(tool, player.level()) : null;
        network = grid != null ? grid.getStorageService().getInventory() :
            useAE && inventory != null ? findNetwork(inventory) : null;
    }

    @Nullable
    private MEStorage findNetwork(IItemHandler handler) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            var stack = handler.getStackInSlot(slot);
            if (stack.getItem() instanceof WirelessTerminalItem terminal) {
                var grid = terminal.getLinkedGrid(stack, player.level(), player::sendSystemMessage);
                if (grid != null) {
                    return grid.getStorageService().getInventory();
                }
            }
        }
        return null;
    }

    boolean useItem(BlockItem item, Predicate<ItemStack> place) {
        if (player.isCreative()) {
            return place.test(item.getDefaultInstance());
        }
        var key = AEItemKey.of(item);
        if (network != null && network.extract(key, 1, Actionable.MODULATE, source) == 1) {
            return placeOrReturn(key.toStack(), place, this::store);
        }
        return inventory != null && useFromInventory(inventory, item, place, 0);
    }

    private boolean useFromInventory(IItemHandler handler, BlockItem item, Predicate<ItemStack> place, int depth) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            var stack = handler.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(item)) {
                var extracted = handler.extractItem(slot, 1, false);
                if (!extracted.isEmpty()) {
                    int originalSlot = slot;
                    return placeOrReturn(
                        extracted, place, refund -> givePlayer(handler.insertItem(originalSlot, refund, false))
                    );
                }
            } else if (depth < 8) {
                var nested = stack.getCapability(Capabilities.ItemHandler.ITEM);
                if (nested != null && nested != handler && useFromInventory(nested, item, place, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean placeOrReturn(
        ItemStack stack, Predicate<ItemStack> place,
        Consumer<ItemStack> refund
    ) {
        boolean placed = false;
        try {
            placed = place.test(stack.copy());
            return placed;
        } finally {
            if (!placed) {
                refund.accept(stack);
            }
        }
    }

    boolean placeFluid(BlockPos pos, BlockState state) {
        if (player.isCreative()) {
            return player.level().setBlock(pos, state, Block.UPDATE_ALL);
        }
        var key = AEFluidKey.of(state.getFluidState().getType());
        int amount = FluidType.BUCKET_VOLUME;
        if (network == null || network.extract(key, amount, Actionable.SIMULATE, source) != amount) {
            return false;
        }
        long extracted = network.extract(key, amount, Actionable.MODULATE, source);
        boolean placed = false;
        try {
            placed = extracted == amount && player.level().setBlock(pos, state, Block.UPDATE_ALL);
            return placed;
        } finally {
            if (!placed && extracted > 0) {
                network.insert(key, extracted, Actionable.MODULATE, source);
            }
        }
    }

    void store(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (network != null) {
            long inserted = network.insert(AEItemKey.of(stack), stack.getCount(), Actionable.MODULATE, source);
            stack.shrink((int) inserted);
        }
        givePlayer(stack);
    }

    private void givePlayer(ItemStack stack) {
        if (!stack.isEmpty() && !player.addItem(stack)) {
            player.drop(stack, false);
        }
    }
}
