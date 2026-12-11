package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.common.cover.ProgrammableCover;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.trait.ItemHandlerProxyTrait;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import lombok.Setter;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ProgrammableCircuitHandler extends NotifiableItemStackHandler {

    public ProgrammableCircuitHandler() {
        super(1, IO.IN, IO.IN, ItemStackHandler::new);
    }

    public static void configure(ProgrammableCircuitSlotTrait circuitSlot) {
        circuitSlot.storage.setFilter(
            stack -> IntCircuitBehaviour.isIntegratedCircuit(stack) || stack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get()) &&
                !VirtualItemProviderBehavior.getVirtualItem(stack).isEmpty()
        );
        circuitSlot.storage.setOnContentsChanged(() -> {
            var stack = circuitSlot.storage.getStackInSlot(0);
            if (stack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get())) {
                var virtualItem = VirtualItemProviderBehavior.getVirtualItem(stack);
                if (!virtualItem.isEmpty()) {
                    circuitSlot.storage.setStackInSlot(0, virtualItem);
                    return;
                }
            }
            circuitSlot.notifyListeners();
        });
    }

    public static ItemHandlerProxyTrait createInput(ProgrammableCircuitSlotTrait circuitSlot) {
        return new ItemHandlerProxyTrait(IO.IN).setProxy(new CircuitInput(circuitSlot));
    }

    private record CircuitInput(ProgrammableCircuitSlotTrait circuitSlot) implements IItemHandlerModifiable {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            insertItem(slot, stack, false);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isItemValid(slot, stack)) {
                return stack;
            }
            if (!simulate) {
                circuitSlot.storage.setStackInSlot(0, VirtualItemProviderBehavior.getVirtualItem(stack));
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (
                !circuitSlot.isEnabled() || !canProgram(circuitSlot.getMachine()) ||
                    !stack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get())
            ) {
                return false;
            }
            return !VirtualItemProviderBehavior.getVirtualItem(stack).isEmpty();
        }
    }

    @Override
    public void setMachine(MetaMachine machine) {
        super.setMachine(machine);
        ((ItemStackHandler) this.storage).setMachine(this.getMachine());
    }

    @Override
    public List<Object> getContents() {
        return Collections.singletonList(this.storage.getStackInSlot(0));
    }

    @Override
    public double getTotalContentAmount() {
        return this.storage.getStackInSlot(0).getCount();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStack.EMPTY;
    }

    private static class ItemStackHandler extends CustomItemStackHandler {

        @Setter
        private MetaMachine machine;

        private ItemStackHandler(int size) {
            super(size);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!stack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get()) || !canProgram(machine)) {
                return stack;
            }
            var virtualItem = VirtualItemProviderBehavior.getVirtualItem(stack);
            if (virtualItem.isEmpty()) {
                return stack;
            }
            if (!simulate) {
                setStackInSlot(slot, virtualItem);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return simulate ? super.extractItem(slot, amount, true) : ItemStack.EMPTY;
        }
    }

    private static boolean canProgram(MetaMachine machine) {
        if (!(machine instanceof SimpleTieredMachine tieredMachine)) {
            return true;
        }
        for (var cover : tieredMachine.getCoverContainer().getCovers()) {
            if (cover instanceof ProgrammableCover) {
                return true;
            }
        }
        return false;
    }
}
