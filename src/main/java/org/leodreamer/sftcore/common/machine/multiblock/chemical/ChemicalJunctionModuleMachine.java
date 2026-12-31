package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.expandable.ExpansionModuleMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public final class ChemicalJunctionModuleMachine extends ExpansionModuleMachine {

    public ChemicalJunctionModuleMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }

    @Override
    protected boolean isJunction() {
        return true;
    }
}
