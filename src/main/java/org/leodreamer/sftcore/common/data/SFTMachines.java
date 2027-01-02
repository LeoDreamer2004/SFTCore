package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.machines.GCYMMachines.*;

public final class SFTMachines {

    public static final List<MachineEntry<MultiblockMachineDefinition>> LARGE_GCYM_MACHINES = List.of(
        LARGE_ARC_SMELTER, LARGE_ASSEMBLER, LARGE_AUTOCLAVE, LARGE_BREWER, LARGE_CENTRIFUGE, LARGE_CHEMICAL_BATH,
        LARGE_CIRCUIT_ASSEMBLER, LARGE_CUTTER, LARGE_DISTILLERY, LARGE_ELECTROLYZER, LARGE_ELECTROMAGNET,
        LARGE_ENGRAVING_LASER, LARGE_EXTRACTOR, LARGE_EXTRUDER, LARGE_MACERATION_TOWER, LARGE_MATERIAL_PRESS,
        LARGE_MIXER, LARGE_PACKER, LARGE_SIFTING_FUNNEL, LARGE_SOLIDIFIER, LARGE_SPOOLER, LARGE_WELDER, LARGE_WIREMILL
    );

    public static void init() {
        SFTSingleMachines.init();
        SFTPartMachines.init();
        SFTMultiMachines.init();
        SFTChemicalMachines.init();
        SFTOpticalMachines.init();
        SFTMagneticMachines.init();
        SFTSpaceMachines.init();
    }
}
