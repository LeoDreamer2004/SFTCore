package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public class ChemicalProcessMachine extends ExpandableMultiblockMachine {

    public ChemicalProcessMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }
}
