package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.GTWirelessControllerMachine;
import org.leodreamer.sftcore.common.machine.OreReplicatorMachine;
import org.leodreamer.sftcore.common.machine.WirelessMonitorMachine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public final class SFTSingleMachines {

    public static final MachineEntry<MachineDefinition> ORE_REPLICATOR = REGISTRATE
        .machine("ore_replicator", OreReplicatorMachine::new)
        .transform(
            SFTMachineBuilders.tooltips(
                tip -> tip.tip("Place it under an ore block and it will generate ores")
            )
        )
        .langValue("Ore Replicator")
        .rotationState(RotationState.NONE)
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_CONTROLLER = REGISTRATE
        .machine("wireless_controller", GTWirelessControllerMachine::new)
        .transform(
            SFTMachineBuilders.tooltips(
                tip -> tip.intro(
                    "Select a team network from an ME part in the same dimension",
                    "After moving the controller, select its saved network to restore all bindings",
                    "Cables take priority over wireless links",
                    "Different names on one grid or one name on separate grids suspend wireless links"
                )
            )
        )
        .langValue("Wireless Controller")
        .rotationState(RotationState.ALL)
        .tier(GTValues.IV)
        .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_buffer_hatch_proxy"))
        .register();

    public static void init() {}

    public static final MachineEntry<MachineDefinition> WIRELESS_CWU_MONITOR = REGISTRATE
        .machine("wireless_cwu_monitor", holder -> new WirelessMonitorMachine(holder, true))
        .transform(
            SFTMachineBuilders
                .tooltips(tips -> tips.tip("Monitors available computation and usage on the team network"))
        )
        .langValue("Team Wireless Computation Monitor")
        .rotationState(RotationState.NON_Y_AXIS)
        .workableTieredHullModel(SFTCore.id("block/machines/wireless_monitor"))
        .tier(GTValues.ZPM)
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_ENERGY_MONITOR = REGISTRATE
        .machine("wireless_energy_monitor", holder -> new WirelessMonitorMachine(holder, false))
        .transform(SFTMachineBuilders.tooltips(tips -> tips.tip("You can monitor the total energy and usage")))
        .langValue("Wireless Energy Monitor")
        .rotationState(RotationState.NON_Y_AXIS)
        .workableTieredHullModel(SFTCore.id("block/machines/wireless_monitor"))
        .tier(GTValues.IV)
        .register();
}
