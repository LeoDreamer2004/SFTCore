package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public final class AutomatedCatalystModuleMachine extends ModularUnitMachine {

    public AutomatedCatalystModuleMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }
}
