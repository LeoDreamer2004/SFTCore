package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DualHatchPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ProgrammableHatchPartMachine extends DualHatchPartMachine {

    public ProgrammableHatchPartMachine(BlockEntityCreationInfo holder, int tier) {
        super(holder, tier, IO.IN);
        getInventory()
            .setFilter(itemStack -> !itemStack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get()) && matchesFilter(itemStack));
        ProgrammableCircuitHandler.configure(circuitSlot);
    }
}
