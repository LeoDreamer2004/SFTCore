package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ProgrammableDualHatchPartMachine extends HugeDualHatchPartMachine {

    public ProgrammableDualHatchPartMachine(BlockEntityCreationInfo holder, int tier) {
        super(holder, tier);
        attachTrait(new ProgrammableCircuitHandler(circuitSlot, getInventory()));
    }
}
