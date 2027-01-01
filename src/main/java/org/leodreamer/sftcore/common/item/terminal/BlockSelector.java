package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings.Option;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.predicates.SettingsHolder;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

final class BlockSelector {

    private final TerminalSettings settings;
    final PatternOrientation orientation;
    private final Map<MultiPredicate, Choices> cache = new IdentityHashMap<>();
    private final Object2IntOpenHashMap<SettingsHolder<?>> totals = new Object2IntOpenHashMap<>();

    BlockSelector(TerminalSettings settings, ControllerInfo info) {
        this.settings = settings;
        orientation = new PatternOrientation(
            info.facing(), info.upFace(), settings.enabled(Option.FLIP) != info.flipped()
        );
    }

    record Candidate(
        BlockState state, List<SettingsHolder<?>> limits, BlockItemStateProperties orientation,
        @Nullable TierBlockCategory category
    ) {}

    private record Choices(Map<Block, Candidate> all, List<Candidate> allowed) {}

    private Choices choices(MultiPredicate predicate) {
        return cache.computeIfAbsent(predicate, this::resolve);
    }

    Map<TierBlockCategory, List<Block>> options(Collection<MultiPredicate> predicates) {
        var result = new EnumMap<TierBlockCategory, List<Block>>(TierBlockCategory.class);
        for (var category : TierBlockCategory.values()) {
            var valid = new HashSet<Block>();
            for (var predicate : predicates) {
                var blocks = choices(predicate).all().values().stream()
                    .filter(candidate -> candidate.category() == category)
                    .map(candidate -> candidate.state().getBlock()).toList();
                if (blocks.size() > 1) {
                    valid.addAll(blocks);
                }
            }
            if (!valid.isEmpty()) {
                result.put(category, category.getBlocks().stream().filter(valid::contains).toList());
            }
        }
        return result;
    }

    private Choices resolve(MultiPredicate predicate) {
        var all = new LinkedHashMap<Block, Candidate>();
        collect(predicate, new ArrayList<>(), all);
        var allowed = new ArrayList<>(all.values());
        if (all.keySet().stream().anyMatch(block -> !SFTPartAbility.isPartBlock(block))) {
            allowed.removeIf(candidate -> SFTPartAbility.isPartBlock(candidate.state().getBlock()));
        }
        allowed.removeIf(candidate -> {
            var block = candidate.state().getBlock();
            var category = candidate.category();
            var selected = category == null ? null : settings.selected(category);
            return selected != null && selected != block && all.containsKey(selected);
        });
        // A casing may also match the same symbol as glass. Prefer the chosen block within each limit rank.
        allowed.sort(Comparator.comparing(candidate -> {
            var block = candidate.state().getBlock();
            var category = candidate.category();
            return category == null || settings.selected(category) != block;
        }));
        return new Choices(all, allowed);
    }

    // A limit can apply to an entire group of alternatives as well as a single predicate.
    private void collect(MultiPredicate group, List<SettingsHolder<?>> path, Map<Block, Candidate> result) {
        path.add(group);
        for (var predicate : group.predicates()) {
            path.add(predicate);
            var limits = path.stream().filter(
                p -> p.getMinCount() > 0 || p.getMinSliceCount() > 0 ||
                    p.getMaxCount() >= 0 || p.getMaxSliceCount() >= 0
            ).toList();
            for (var info : predicate.getCandidates()) {
                var state = info.getBlockState();
                if (state.isAir()) {
                    continue;
                }
                var properties = info instanceof RelativeBlockInfo relative ?
                    relative.orientation(orientation) : BlockItemStateProperties.EMPTY;
                result.putIfAbsent(
                    state.getBlock(),
                    new Candidate(properties.apply(state), limits, properties, TierBlockCategory.of(info))
                );
            }
            path.removeLast();
        }
        for (var child : group.children()) {
            collect(child, path, result);
        }
        path.removeLast();
    }

    boolean matches(MultiPredicate predicate, Block block) {
        return choices(predicate).all().containsKey(block);
    }

    @Nullable
    Candidate replacement(MultiPredicate predicate, Block current) {
        if (!settings.enabled(Option.REPLACE)) {
            return null;
        }
        var options = choices(predicate);
        var existing = options.all().get(current);
        // Older towers used untuned crystals at both ends. Only upgrade a designated end column.
        if (existing == null && current == SFTBlocks.NONLINEAR_CRYSTAL_BLOCK.get() && options.allowed().size() == 1) {
            var target = options.allowed().getFirst();
            var category = target.category();
            return category != null && category.isCrystalColumn() ? target : null;
        }
        if (existing == null || existing.category() == null) {
            return null;
        }
        var target = settings.selected(existing.category());
        return target == null || target == current ? null : options.all().get(target);
    }

    final class Layer {

        private final Object2IntOpenHashMap<SettingsHolder<?>> counts = new Object2IntOpenHashMap<>();

        void count(MultiPredicate predicate, Block block) {
            var candidate = choices(predicate).all().get(block);
            if (candidate != null) {
                for (var limit : candidate.limits()) {
                    totals.addTo(limit, 1);
                    counts.addTo(limit, 1);
                }
            }
        }

        private int priority(Candidate candidate) {
            int priority = 0;
            for (var limit : candidate.limits()) {
                int layer = counts.getInt(limit);
                int global = totals.getInt(limit);
                if (!limit.testSliceMax(layer + 1) || !limit.testGlobalMax(global + 1)) {
                    return -1;
                }
                if (!limit.testSliceMin(layer)) {
                    priority = 2;
                } else if (!limit.testGlobalMin(global)) {
                    priority = Math.max(1, priority);
                }
            }
            return priority;
        }

        void place(MultiPredicate predicate, Predicate<Candidate> tryPlace) {
            var candidates = choices(predicate).allowed();
            for (int rank = 2; rank >= 0; rank--) {
                for (var candidate : candidates) {
                    if (priority(candidate) == rank && tryPlace.test(candidate)) {
                        count(predicate, candidate.state().getBlock());
                        return;
                    }
                }
            }
        }
    }
}
