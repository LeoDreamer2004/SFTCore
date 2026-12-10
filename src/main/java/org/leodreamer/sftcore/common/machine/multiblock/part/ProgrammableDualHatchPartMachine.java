package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ProgrammableDualHatchPartMachine extends HugeDualHatchPartMachine {

    public ProgrammableDualHatchPartMachine(BlockEntityCreationInfo holder, int tier) {
        super(holder, tier, IO.IN);
    }

    @Override
    protected NotifiableItemStackHandler createInventory(IO io) {
        return super.createInventory(io).setFilter(itemStack -> !itemStack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get()));
    }

    @Override
    protected NotifiableItemStackHandler createCircuitItemHandler(IO io) {
        if (io == IO.IN) {
            return new ProgrammableCircuitHandler();
        }
        return super.createCircuitItemHandler(io);
    }
}
