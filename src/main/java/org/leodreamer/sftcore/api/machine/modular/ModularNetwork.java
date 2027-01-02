package org.leodreamer.sftcore.api.machine.modular;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A snapshot shared by the controllers in one connected component, never saved to disk. */
public record ModularNetwork(
    @Nullable ModularCoreMachine core,
    Map<MultiblockMachineDefinition, Integer> modules,
    List<MultiblockControllerMachine> members,
    boolean conflict,
    boolean enabled
) {

    static final ModularNetwork DISCONNECTED = new ModularNetwork(null, Map.of(), List.of(), false, false);
    private static final ModularNetwork CONFLICT = new ModularNetwork(null, Map.of(), List.of(), true, false);

    ModularNetwork withEnabled(boolean enabled) {
        return new ModularNetwork(core, modules, members, conflict, enabled);
    }

    static ModularNetwork of(Collection<ModularLink> links) {
        ModularCoreMachine core = null;
        var members = new ArrayList<MultiblockControllerMachine>(links.size());
        var modules = new TreeMap<MultiblockMachineDefinition, Integer>(
            Comparator.comparing(MultiblockMachineDefinition::getId)
        );
        for (var link : links) {
            var machine = link.getMachine();
            if (!machine.isFormed() || machine.isRemoved()) {
                continue;
            }
            members.add(machine);
            if (machine instanceof ModularCoreMachine controller) {
                if (core != null) {
                    return CONFLICT;
                }
                core = controller;
            } else {
                modules.merge(machine.getDefinition(), 1, Integer::sum);
            }
        }
        return core == null ? DISCONNECTED :
            new ModularNetwork(
                core, Collections.unmodifiableMap(modules), List.copyOf(members), false, core.isWorkingEnabled()
            );
    }
}
