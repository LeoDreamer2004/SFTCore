package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public final class ChemicalControlCoreMachine extends ModularCoreMachine {

    public ChemicalControlCoreMachine(BlockEntityCreationInfo info) {
        super(info, new ChemicalLink());
    }
}
