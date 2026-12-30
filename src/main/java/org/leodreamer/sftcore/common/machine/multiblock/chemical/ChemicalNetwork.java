package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.CHEMICAL_RESEARCH_MODULE;

/** A snapshot shared by the controllers in one connected component, never saved to disk. */
record ChemicalNetwork(
    @Nullable ChemicalControlCoreMachine core,
    Map<MultiblockMachineDefinition, Integer> modules,
    boolean conflict
) {

    static final ChemicalNetwork DISCONNECTED = new ChemicalNetwork(null, Map.of(), false);
    private static final ChemicalNetwork CONFLICT = new ChemicalNetwork(null, Map.of(), true);

    boolean powered() {
        return core != null && core.isWorkingEnabled();
    }

    boolean ready() {
        return powered() && modules.containsKey(CHEMICAL_RESEARCH_MODULE.get());
    }

    static ChemicalNetwork of(Collection<ChemicalLink> links) {
        ChemicalControlCoreMachine core = null;
        var modules = new TreeMap<MultiblockMachineDefinition, Integer>(
            Comparator.comparing(MultiblockMachineDefinition::getId)
        );
        for (var link : links) {
            var machine = link.getMachine();
            if (!machine.isFormed() || machine.isRemoved()) {
                continue;
            }
            if (machine instanceof ChemicalControlCoreMachine controller) {
                if (core != null) {
                    return CONFLICT;
                }
                core = controller;
            } else {
                modules.merge(machine.getDefinition(), 1, Integer::sum);
            }
        }
        return core == null ? DISCONNECTED : new ChemicalNetwork(core, Collections.unmodifiableMap(modules), false);
    }
}
