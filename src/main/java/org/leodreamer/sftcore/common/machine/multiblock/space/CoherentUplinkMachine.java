package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.wireless.energy.WirelessEnergyContainer;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import com.google.common.math.LongMath;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class CoherentUplinkMachine extends ModularCoreMachine implements SpaceNetwork.Member {

    private final ModulationLink modulation = ModulationLink.attach(this);
    private @Nullable NotifiableEnergyContainer supply;

    public CoherentUplinkMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.GROUND.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        SpaceNetwork.setActive(this, network.enabled());
        supply = network.enabled() ? getTraitFromParts(NotifiableEnergyContainer.class) : null;
        if (supply == null) {
            modulation.stop();
        }
    }

    @Override
    public void onPartUnload() {
        supply = null;
        modulation.stop();
        super.onPartUnload();
    }

    boolean ready() {
        return supply != null && !supply.getMachine().isRemoved() && getModularNetwork().enabled();
    }

    boolean supports(int threshold) {
        return ready() && modulation.partner() instanceof MagnetoOpticModulatorMachine modulator &&
            modulator.strength() >= threshold;
    }

    @Nullable
    Signal signal() {
        if (!ready() || !(modulation.partner() instanceof MagnetoOpticModulatorMachine modulator)) {
            return null;
        }
        float strength = modulator.strength();
        if (strength < MagnetoOpticModulatorMachine.POWER) {
            return null;
        }
        boolean relay = strength >= MagnetoOpticModulatorMachine.LIGHT && modulator.input() != null;
        return new Signal(supply, relay ? modulator : null);
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        widgets.addFirst(modulation.display(syncManager));
        return widgets;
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
