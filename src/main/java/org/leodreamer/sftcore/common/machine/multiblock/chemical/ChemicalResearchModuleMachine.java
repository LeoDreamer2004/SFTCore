package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.expandable.ExpansionModuleMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public final class ChemicalResearchModuleMachine extends ExpansionModuleMachine {

    public ChemicalResearchModuleMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }
}
