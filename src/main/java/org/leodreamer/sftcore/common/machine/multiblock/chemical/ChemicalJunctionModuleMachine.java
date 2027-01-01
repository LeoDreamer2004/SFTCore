package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public final class ChemicalJunctionModuleMachine extends ModularUnitMachine {

    public ChemicalJunctionModuleMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }

    @Override
    protected boolean isJunction() {
        return true;
    }
}
