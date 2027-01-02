package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.client.renderer.structure.PreviewCache;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** A JEI page compares a fixed pair of layouts, never the last two clicks. */
final class StructureStages {

    private record Key(MultiblockMachineDefinition machine, int stage, List<Integer> dimensions) {}

    private static final PreviewCache<Key, StructureIndex> INDICES = new PreviewCache<>(
        24, index -> 8192L + 256L * index.states.size()
    );

    static void clear() {
        INDICES.clear();
    }

    private final StructurePlan entry;
    private final List<BlockPattern> levels;
    @Nullable
    private final DockingPreview docking;

    StructureStages(StructurePlan entry) {
        this.entry = entry;
        levels = entry.pattern instanceof ExpandablePattern pattern ? pattern.getLevels() : List.of();
        // The outpost page shows where the plume tower docks. Its own page shows both expansion tiers.
        docking = levels.isEmpty() ? DockingPreview.find(entry.definition) : null;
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

    CompletableFuture<StructureIndex> build(int index) {
        var key = new Key(machine(index), index, entry.parameters.stream().map(entry::value).toList());
        return INDICES.request(key, () -> create(index));
    }

    private CompletableFuture<StructureIndex> create(int index) {
        if (docking != null) {
            return CompletableFuture.completedFuture(docking.build(index));
        }
        var client = Minecraft.getInstance();
        if (index == 0) {
            var base = entry.large() ? entry.fixedSnapshot() : entry;
            return base.populateAsync(client)
                .thenApply(info -> new StructureIndex(base, info.getStructureBlocks(), Map.of()));
        }
        var current = level(index);
        var previous = level(index - 1);
        var sample = current.populateAsync(client);
        var before = previous.populateAsync(client);
        return sample.thenCombineAsync(
            before, (next, old) -> compare(current, next, previous, old),
            current.large() ? Util.backgroundExecutor() : client
        )
            .thenComposeAsync(retained -> {
                var finalLayout = sample.resultNow().getUserGlobalBlockPreferences().isEmpty() ?
                    sample : current.populateAsync(client);
                return finalLayout.thenApply(info -> new StructureIndex(current, info.getStructureBlocks(), retained));
            }, client);
    }

    private static Map<BlockPos, BlockInfo> compare(
        StructurePlan current, MultiblockSchemaInfo sample, StructurePlan previous, MultiblockSchemaInfo old
    ) {
        var blocks = sample.getStructureBlocks();
        var preferences = sample.getUserGlobalBlockPreferences();
        var before = old.getStructureBlocks();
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
        return retained;
    }
}
