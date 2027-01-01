package org.leodreamer.sftcore.api.machine.modular;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

/** A snapshot shared by the controllers in one connected component, never saved to disk. */
public record ModularNetwork(
    @Nullable ModularMultiblockMachine core,
    Map<MultiblockMachineDefinition, Integer> modules,
    boolean conflict,
    boolean enabled
) {

    static final ModularNetwork DISCONNECTED = new ModularNetwork(null, Map.of(), false, false);
    private static final ModularNetwork CONFLICT = new ModularNetwork(null, Map.of(), true, false);

    ModularNetwork withEnabled(boolean enabled) {
        return new ModularNetwork(core, modules, conflict, enabled);
    }

    static ModularNetwork of(Collection<ModularLink> links) {
        ModularMultiblockMachine core = null;
        var modules = new TreeMap<MultiblockMachineDefinition, Integer>(
            Comparator.comparing(MultiblockMachineDefinition::getId)
        );
        for (var link : links) {
            var machine = link.getMachine();
            if (!machine.isFormed() || machine.isRemoved()) {
                continue;
            }
            if (link.isCore()) {
                if (core != null) {
                    return CONFLICT;
                }
                core = (ModularMultiblockMachine) machine;
            } else {
                modules.merge(machine.getDefinition(), 1, Integer::sum);
            }
        }
        // A core set to stop after the current batch still runs until it enters SUSPEND.
        return core == null ? DISCONNECTED :
            new ModularNetwork(core, Collections.unmodifiableMap(modules), false, !core.getRecipeLogic().isSuspend());
    }
}
