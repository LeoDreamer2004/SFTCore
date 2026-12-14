package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.common.cover.ProgrammableCover;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.items.IItemHandlerModifiable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ProgrammableCircuitHandler extends MachineTrait implements IItemHandlerModifiable, ICapabilityTrait {

    private final ProgrammableCircuitSlotTrait circuit;

    public ProgrammableCircuitHandler(ProgrammableCircuitSlotTrait circuit, NotifiableItemStackHandler inventory) {
        this.circuit = circuit;
        var filter = inventory.storage.getFilter();
        inventory.setFilter(
            filter.and(
                stack -> !stack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get()) ||
                    circuit.getMachine() instanceof SimpleTieredMachine &&
                        VirtualItemProviderBehavior.getVirtualItem(stack).isEmpty()
            )
        );
    }

    @Override
    public IO getCapabilityIO() {
        return IO.IN;
    }

    private ItemStack catalyst(ItemStack stack) {
        if (
            !stack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get()) || !circuit.isEnabled() ||
                !circuit.isControllerAllowsCircuits() ||
                getMachine() instanceof SimpleTieredMachine machine && !ProgrammableCover.isInstalled(machine)
        ) {
            return ItemStack.EMPTY;
        }
        return VirtualItemProviderBehavior.getVirtualItem(stack);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return !catalyst(stack).isEmpty();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        var item = catalyst(stack);
        if (item.isEmpty()) {
            return stack;
        }
        if (!simulate) {
            circuit.storage.setStackInSlot(0, item);
        }
        return stack.copyWithCount(stack.getCount() - 1);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        insertItem(slot, stack, false);
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }
}
