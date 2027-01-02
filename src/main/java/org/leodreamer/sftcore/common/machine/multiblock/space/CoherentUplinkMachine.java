package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.wireless.energy.WirelessEnergyContainer;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;

import com.google.common.math.LongMath;
import org.jetbrains.annotations.Nullable;

public final class CoherentUplinkMachine extends ModularCoreMachine implements SpaceNetwork.Member {

    private @Nullable NotifiableEnergyContainer supply;

    public CoherentUplinkMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.GROUND.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        SpaceNetwork.setActive(this, network.enabled());
        supply = network.enabled() ? getTraitFromParts(NotifiableEnergyContainer.class) : null;
    }

    @Override
    public void onPartUnload() {
        supply = null;
        super.onPartUnload();
    }

    boolean supports(int threshold) {
        return supply != null && !supply.getMachine().isRemoved() && getModularNetwork().enabled() &&
            SpaceRoutes.all(this, MagnetoOpticModulatorMachine.class)
                .anyMatch(
                    modulator -> modulator.getLevel() == getLevel() &&
                        modulator.strength() >= threshold
                );
    }

    @Nullable
    Signal signal() {
        if (supply == null || supply.getMachine().isRemoved()) {
            return null;
        }
        boolean powered = false;
        for (var modulator : SpaceRoutes.all(this, MagnetoOpticModulatorMachine.class).toList()) {
            if (modulator.getLevel() != getLevel()) {
                continue;
            }
            float strength = modulator.strength();
            powered |= strength >= MagnetoOpticModulatorMachine.POWER;
            if (strength >= MagnetoOpticModulatorMachine.LIGHT && modulator.input() != null) {
                return new Signal(supply, modulator);
            }
        }
        return powered ? new Signal(supply, null) : null;
    }

    record Signal(IEnergyContainer supply, @Nullable MagnetoOpticModulatorMachine source) {

        long available(WirelessEnergyContainer grid) {
            long rated = LongMath.saturatedMultiply(supply.getInputVoltage(), supply.getInputAmperage());
            return grid.limit(Math.min(supply.getEnergyStored(), rated));
        }

        long transfer(long requested, WirelessEnergyContainer grid, OrbitalReceiverMachine receiver) {
            if (requested <= 0) {
                return 0;
            }
            // Debit the physical hatch first. An interrupted or rate-limited deposit must not consume the excess.
            long reserved = supply.removeEnergy(requested);
            long accepted = 0;
            try {
                accepted = grid.addEnergy(reserved, receiver);
                return accepted;
            } finally {
                if (reserved > accepted) {
                    supply.addEnergy(reserved - accepted);
                }
            }
        }
    }
}
