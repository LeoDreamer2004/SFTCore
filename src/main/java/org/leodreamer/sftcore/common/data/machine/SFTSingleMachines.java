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
import static org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder.POINT;

public final class SFTSingleMachines {

    public static final MachineEntry<MachineDefinition> ORE_REPLICATOR = REGISTRATE
        .machine("ore_replicator", OreReplicatorMachine::new)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips.tip(POINT + "Place an §eore block §7directly above to keep the output stocked with copies")
            )
        )
        .langValue("Ore Replicator")
        .rotationState(RotationState.NONE)
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_CONTROLLER = REGISTRATE
        .machine("wireless_controller", GTWirelessControllerMachine::new)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips.intro(
                    POINT + "Select your §bteam network §7on an ME part in the §esame dimension",
                    POINT + "After moving the controller, reselect the saved network to restore its links",
                    POINT + "§eWired connections §7take priority over wireless links",
                    POINT + "Wireless links pause if one grid has multiple names or multiple grids share a name"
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
            SFTMachineBuilders.tooltips(
                tips -> tips.tip(POINT + "Check §bavailable computation §7and usage per hatch on the team network")
            )
        )
        .langValue("Team Wireless Computation Monitor")
        .rotationState(RotationState.NON_Y_AXIS)
        .workableTieredHullModel(SFTCore.id("block/machines/wireless_monitor"))
        .tier(GTValues.ZPM)
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_ENERGY_MONITOR = REGISTRATE
        .machine("wireless_energy_monitor", holder -> new WirelessMonitorMachine(holder, false))
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips.tip(POINT + "Check §estored energy §7and power flow on the wireless grid")
            )
        )
        .langValue("Wireless Energy Monitor")
        .rotationState(RotationState.NON_Y_AXIS)
        .workableTieredHullModel(SFTCore.id("block/machines/wireless_monitor"))
        .tier(GTValues.IV)
        .register();
}
