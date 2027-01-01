package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public final class ChemicalResearchModuleMachine extends ModularUnitMachine {

    public ChemicalResearchModuleMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }
}
