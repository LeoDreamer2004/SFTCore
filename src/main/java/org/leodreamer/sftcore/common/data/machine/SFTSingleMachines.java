package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.simple.GTWirelessControllerMachine;
import org.leodreamer.sftcore.common.machine.simple.OreReplicatorMachine;
import org.leodreamer.sftcore.common.machine.simple.WirelessMonitorMachine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

public final class SFTSingleMachines {

    public static final MachineEntry<MachineDefinition> ORE_REPLICATOR = REGISTRATE
        .machine("ore_replicator", OreReplicatorMachine::new)
        .tooltips(
            tips -> tips
                .entry(SKY, "Place the ore block to copy directly above the machine")
                .entry(MINT, "The output slot automatically refills with copies of that ore")
        )
        .lang("Ore Replicator")
        .rotationState(RotationState.NONE)
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_CONTROLLER = REGISTRATE
        .machine("wireless_controller", GTWirelessControllerMachine::new)
        .tooltips(
            tips -> tips
                .tip("Connects ME parts to your team's network without cables")
                .entry(TEAL, "Select the team network on an ME part in the same dimension")
                .entry(SKY, "After moving the controller, reselect the saved network to reconnect")
                .entry(SAND, "Wired connections take priority")
                .entry(
                    ROSE, "Wireless links pause if a grid has several names or grids share a name"
                )
        )
        .lang("Wireless Controller")
        .rotationState(RotationState.ALL)
        .tier(GTValues.IV)
        .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_buffer_hatch_proxy"))
        .register();

    public static void init() {}

    public static final MachineEntry<MachineDefinition> WIRELESS_CWU_MONITOR = REGISTRATE
        .machine("wireless_cwu_monitor", holder -> new WirelessMonitorMachine(holder, true))
        .tooltips(
            tips -> tips.entry(TEAL, "Shows available team computation and usage by hatch")
        )
        .lang("Team Wireless Computation Monitor")
        .rotationState(RotationState.NON_Y_AXIS)
        .workableTieredHullModel(SFTCore.id("block/machines/wireless_monitor"))
        .tier(GTValues.ZPM)
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_ENERGY_MONITOR = REGISTRATE
        .machine("wireless_energy_monitor", holder -> new WirelessMonitorMachine(holder, false))
        .tooltips(
            tips -> tips.entry(SKY, "Shows stored energy and power flow on the wireless grid")
        )
        .lang("Wireless Energy Monitor")
        .rotationState(RotationState.NON_Y_AXIS)
        .workableTieredHullModel(SFTCore.id("block/machines/wireless_monitor"))
        .tier(GTValues.IV)
        .register();
}
