package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.client.renderer.structure.PreviewScene;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import com.google.common.collect.Iterables;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/** One GTM layout. Actual cells are counted once, regardless of how many alternatives match them. */
final class StructureIndex {

    record Group(String family, List<PreviewPart> choices, @Nullable Component limit) {

        int indexOf(Block block) {
            for (int i = 0; i < choices.size(); i++) {
                if (choices.get(i).block() == block) {
                    return i;
                }
            }
            return -1;
        }
    }

    record Cell(BlockPos pos, PreviewPart part, List<Group> groups, @Nullable Component limit) {}

    record Material(PreviewPart part, List<BlockPos> positions, int count, @Nullable Component limit) {}

    record View(List<BlockPos> positions, List<BlockPos> context, List<Material> materials, BoundingBox bounds)
        implements PreviewScene.View {

        @Override
        public List<BlockPos> positions(Block block) {
            for (var entry : materials) {
                if (entry.part().block() == block) {
                    return entry.positions();
                }
            }
            return List.of();
        }
    }

    private record Family(String name, List<StructureText.Limit> limits, int branch) {}

    private final Map<BlockState, PreviewPart> parts = new IdentityHashMap<>();
    private final Map<MultiPredicate, List<Group>> groups = new IdentityHashMap<>();
    private final Map<BlockPos, Cell> cells = new HashMap<>();
    private final List<BlockPos> context;
    private final Map<Integer, View> views = new HashMap<>();
    private @Nullable Map<Item, Integer> orderInputs;

    final Long2ReferenceMap<BlockState> states;
    final BoundingBox bounds;
    final Block controller;
    final BlockPos origin;

    StructureIndex(StructurePlan plan, Map<BlockPos, BlockInfo> blocks, Map<BlockPos, BlockInfo> retained) {
        controller = plan.definition.getBlock();
        origin = plan.controllerPos();
        context = List.copyOf(retained.keySet());
        states = new Long2ReferenceOpenHashMap<>(blocks.size());
        retained.forEach((pos, block) -> states.put(pos.asLong(), block.getBlockState()));
        // Reference blocks provide context only. They must not appear in picks, materials or JEI transfers.
        blocks.forEach((pos, block) -> {
            if (retained.containsKey(pos)) {
                return;
            }
            var state = block.getBlockState();
            var rule = plan.ruleAt(pos);
            var choices = rule == null ? List.<Group>of() : groups.computeIfAbsent(rule, this::resolve);
            var part = parts.computeIfAbsent(state, PreviewPart::new);
            cells.put(pos, new Cell(pos, part, choices, commonLimit(choices, state.getBlock())));
            states.put(pos.asLong(), state);
        });
        bounds = BoundingBox.encapsulatingPositions(Iterables.concat(blocks.keySet(), retained.keySet())).orElseThrow();
    }

    private List<Group> resolve(MultiPredicate rule) {
        var result = new ArrayList<Group>();
        collect(rule, List.of(), result);
        return List.copyOf(result);
    }

    private void collect(MultiPredicate rule, List<StructureText.Limit> ancestors, List<Group> result) {
        var shared = new ArrayList<>(ancestors);
        StructureText.Limit.collect(shared, rule, true);
        // Merge equivalent alternatives only inside this OR. A dual hatch belongs in both relevant groups.
        var families = new LinkedHashMap<Family, List<PreviewPart>>();
        int branch = 0;
        for (var predicate : rule.predicates()) {
            var limits = new ArrayList<>(shared);
            StructureText.Limit.collect(limits, predicate, false);
            var family = new Family(predicate.getTypeName(), limits, rule.isOr() ? 0 : ++branch);
            for (var candidate : predicate.getCandidates()) {
                var state = candidate.getBlockState();
                if (!state.isAir()) {
                    families.computeIfAbsent(family, ignored -> new ArrayList<>())
                        .add(parts.computeIfAbsent(state, PreviewPart::new));
                }
            }
        }
        families.forEach(
            (family, entries) -> result.add(
                new Group(family.name, List.copyOf(entries), StructureText.limits(family.limits))
            )
        );
        for (var child : rule.children()) {
            collect(child, shared, result);
        }
    }

    @Nullable
    private static Component commonLimit(List<Group> options, Block block) {
        Component limit = null;
        for (var group : options) {
            if (group.indexOf(block) >= 0) {
                if (group.limit == null || limit != null && !limit.equals(group.limit)) {
                    return null;
                }
                limit = group.limit;
            }
        }
        return limit;
    }

    @Nullable
    Cell at(@Nullable BlockPos pos) {
        return pos == null ? null : cells.get(pos);
    }

    // Zero means the whole machine. GTM's actual coordinates can include negative Y values.
    View view(int layer) {
        return views.computeIfAbsent(layer, this::collectView);
    }

    // A slice only affects drawing. Resizing creates a new index and therefore a new bill of materials.
    Map<Item, Integer> orderInputs(boolean additions) {
        if (orderInputs == null) {
            var counts = new LinkedHashMap<Item, Integer>();
            for (var material : view(0).materials()) {
                var block = material.part().block();
                var item = block.asItem();
                // Standard builds omit sample hatches. An extension is an exact list, including dedicated ports.
                if (item != Items.AIR && (additions || block == controller || !SFTPartAbility.isPartBlock(block))) {
                    counts.merge(item, material.count(), Integer::sum);
                }
            }
            orderInputs = Collections.unmodifiableMap(counts);
        }
        return orderInputs;
    }

    private View collectView(int layer) {
        var positions = new ArrayList<BlockPos>();
        var byBlock = new IdentityHashMap<Block, List<BlockPos>>();
        for (var cell : cells.values()) {
            if (layer == 0 || cell.pos.getY() == bounds.minY() + layer - 1) {
                positions.add(cell.pos);
                byBlock.computeIfAbsent(cell.part.block(), ignored -> new ArrayList<>()).add(cell.pos);
            }
        }
        var materials = new ArrayList<Material>(byBlock.size());
        for (var locations : byBlock.values()) {
            var first = cells.get(locations.getFirst());
            var limit = first.limit;
            for (var pos : locations) {
                if (!Objects.equals(limit, cells.get(pos).limit)) {
                    limit = null;
                    break;
                }
            }
            int count = layer == 0 ? StructurePlan.materialCount(first.part.block(), locations, states) :
                locations.size();
            materials.add(new Material(first.part, locations, count, limit));
        }
        materials.sort(
            Comparator.comparing((Material m) -> m.part.block() != controller)
                .thenComparingInt(m -> -m.count())
                .thenComparing(m -> BuiltInRegistries.BLOCK.getKey(m.part.block()))
        );
        if (layer == 0) {
            return new View(positions, context, materials, bounds);
        }
        int y = bounds.minY() + layer - 1;
        var background = context.stream().filter(pos -> pos.getY() == y).toList();
        if (background.isEmpty()) {
            return new View(
                positions, background, materials, BoundingBox.encapsulatingPositions(positions).orElse(bounds)
            );
        }
        var slice = new BoundingBox(bounds.minX(), y, bounds.minZ(), bounds.maxX(), y, bounds.maxZ());
        return new View(positions, background, materials, slice);
    }

    @Nullable
    Cell initialSelection(Direction front) {
        Cell best = null;
        for (var cell : cells.values()) {
            if (cell.groups.size() <= 1 || cells.containsKey(cell.pos.relative(front))) {
                continue;
            }
            if (
                best == null || cell.groups.size() > best.groups.size() ||
                    cell.groups.size() == best.groups.size() && cell.pos.distSqr(origin) < best.pos.distSqr(origin)
            ) {
                best = cell;
            }
        }
        return best;
    }
}
