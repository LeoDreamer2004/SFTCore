package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.modular.ModularMultiblockMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public class ChemicalProcessMachine extends ModularMultiblockMachine {

    public ChemicalProcessMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }
}
