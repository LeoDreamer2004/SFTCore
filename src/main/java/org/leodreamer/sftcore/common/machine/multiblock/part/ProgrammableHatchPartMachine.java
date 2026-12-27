package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DualHatchPartMachine;

public class ProgrammableHatchPartMachine extends DualHatchPartMachine {

    public ProgrammableHatchPartMachine(BlockEntityCreationInfo holder, int tier) {
        super(holder, tier, IO.IN);
        attachTrait(new ProgrammableCircuitHandler(circuitSlot, getInventory()));
    }
}
