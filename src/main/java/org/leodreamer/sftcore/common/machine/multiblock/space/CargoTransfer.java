package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.integration.ae2.logic.MERecipeOutput;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;

import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** All legs complete synchronously on the server. Nothing is queued across a chunk unload. */
final class CargoTransfer {

    @FunctionalInterface
    interface Charge {

        @Nullable
        String pay();
    }

    private CargoTransfer() {}

    @Nullable
    static String dispatch(WorkableMultiblockMachine source, int capacity, Charge charge) {
        var rings = SpaceRoutes.all(source, OrbitalCaptureRingMachine.class)
            .filter(ring -> ring.accepts(OpticalBand.NUV)).toList();
        if (rings.isEmpty()) {
            return CargoLogic.NO_RING;
        }
        OrbitalCaptureRingMachine receiver = null;
        boolean hasCargo = false;
        int delivered = 0;
        for (var handler : source.getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP)) {
            if (
                !(handler instanceof NotifiableItemStackHandler bus) || bus.handlerIO != IO.IN ||
                    !bus.shouldSearchContent()
            ) {
                continue;
            }
            // A high-capacity bus may supply an entire shipment from a single slot.
            for (int slot = 0; slot < bus.getSlots();) {
                var sample = bus.extractItemInternal(slot, bus.getStackInSlot(slot).getMaxStackSize(), true);
                if (sample.isEmpty()) {
                    slot++;
                    continue;
                }
                hasCargo = true;
                if (receiver == null) {
                    receiver = rings.stream().filter(ring -> ring.reserve(sample)).findFirst().orElse(null);
                    if (receiver == null) {
                        slot++;
                        continue;
                    }
                    var reason = charge.pay();
                    if (reason != null) {
                        return reason;
                    }
                } else if (!insert(receiver, sample, true).isEmpty()) {
                    slot++;
                    continue;
                }
                var extracted = bus.extractItemInternal(slot, sample.getCount(), false);
                if (extracted.isEmpty()) {
                    slot++;
                    continue;
                }
                var remainder = insert(receiver, extracted, false);
                if (!remainder.isEmpty()) {
                    boolean accepted = remainder.getCount() < extracted.getCount();
                    restore(source, bus, slot, remainder);
                    return delivered > 0 || accepted ? null : CargoLogic.FULL;
                }
                if (++delivered == capacity) {
                    return null;
                }
            }
        }
        if (delivered > 0) {
            return null;
        }
        return hasCargo ? CargoLogic.NO_RING : CargoLogic.NO_CARGO;
    }

    private static void restore(
        WorkableMultiblockMachine source, NotifiableItemStackHandler bus, int slot, ItemStack remainder
    ) {
        // Network-backed inventories may change during a debit and need not have a writable backing slot.
        var left = slot < bus.storage.getSlots() ? bus.insertItemInternal(slot, remainder, false) : remainder;
        recover(source, left);
    }

    static void produce(MultiblockControllerMachine target, ItemStack cargo) {
        recover(target, insert(target, cargo, false));
    }

    private static void recover(MultiblockControllerMachine target, ItemStack left) {
        if (!left.isEmpty()) {
            var pos = target.getBlockPos().relative(target.getFrontFacing());
            Containers.dropItemStack(target.getLevel(), pos.getX(), pos.getY(), pos.getZ(), left);
        }
    }

    /** Insert through the controller side of an output bus, preserving all item components. */
    static ItemStack insert(MultiblockControllerMachine target, ItemStack cargo, boolean simulate) {
        var left = cargo;
        for (var bus : target.getTraitsFromParts(NotifiableItemStackHandler.class)) {
            if (bus.handlerIO != IO.OUT) {
                continue;
            }
            // The combined ME output owns a key buffer rather than physical slots.
            int slots = bus instanceof MERecipeOutput.Handler ? 1 : bus.getSlots();
            for (int slot = 0; slot < slots; slot++) {
                left = bus.insertItemInternal(slot, left, simulate);
                if (left.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }
        return left;
    }
}
