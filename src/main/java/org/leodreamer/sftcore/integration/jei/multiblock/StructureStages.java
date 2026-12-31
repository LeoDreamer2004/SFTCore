package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.machine.modular.ModularPattern;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.core.BlockPos;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A JEI page compares a fixed pair of layouts, never the last two clicks. */
final class StructureStages {

    private final StructurePlan entry;
    private final List<BlockPattern> levels;
    @Nullable
    private final DockingPreview docking;

    StructureStages(StructurePlan entry) {
        this.entry = entry;
        levels = entry.pattern instanceof ModularPattern pattern ? pattern.getModules() : List.of();
        docking = DockingPreview.find(entry.definition);
    }

    int size() {
        return docking == null ? Math.max(1, levels.size()) : docking.machines().size();
    }

    int initial() {
        return docking == null ? 0 : docking.machines().indexOf(entry.definition);
    }

    MultiblockMachineDefinition machine(int index) {
        return docking == null ? entry.definition : docking.machines().get(index);
    }

    boolean numbered() {
        return !levels.isEmpty();
    }

    private StructurePlan level(int index) {
        return new StructurePlan(entry.definition, levels.get(index), List.of());
    }

    StructureIndex build(int index) {
        if (docking != null) {
            return docking.build(index);
        }
        if (index == 0) {
            return new StructureIndex(entry, entry.populate().getStructureBlocks(), Map.of());
        }
        var current = level(index);
        var sample = current.populate();
        var blocks = sample.getStructureBlocks();
        var preferences = sample.getUserGlobalBlockPreferences();
        var previous = level(index - 1);
        var before = previous.populate().getStructureBlocks();
        var offset = current.controllerPos().subtract(previous.controllerPos());
        var retained = new HashMap<BlockPos, BlockInfo>();
        before.forEach((oldPos, oldBlock) -> {
            var pos = oldPos.offset(offset);
            var block = blocks.get(pos);
            if (block == null) {
                return;
            }
            var original = oldBlock.getBlockState().getBlock();
            if (block.getBlockState().is(original)) {
                retained.put(pos, oldBlock);
                return;
            }
            // GTM may move a sample hatch to an earlier slice of the larger layout. Reserve its
            // original position before counting additions, using the candidate's unrotated state.
            var symbol = previous.symbolAt(oldPos);
            var rule = current.ruleAt(pos);
            if (rule != null && symbol != null && symbol.equals(current.symbolAt(pos))) {
                rule.getCandidates().stream().flatMap(List::stream)
                    .filter(candidate -> candidate.getBlockState().is(original)).findFirst()
                    .ifPresent(candidate -> {
                        preferences.put(pos, candidate);
                        retained.put(pos, oldBlock);
                    });
            }
        });
        if (!preferences.isEmpty()) {
            current.populate();
        }
        return new StructureIndex(current, blocks, retained);
    }
}
