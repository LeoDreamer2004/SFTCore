package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

/** Straight corridors and branching trusses relay connections without drawing power or heat. */
public final class SpaceJunctionMachine extends ModularUnitMachine {

    public SpaceJunctionMachine(BlockEntityCreationInfo info, SpaceNetwork network) {
        super(info, network.link());
    }

    @Override
    protected boolean isJunction() {
        return true;
    }
}
