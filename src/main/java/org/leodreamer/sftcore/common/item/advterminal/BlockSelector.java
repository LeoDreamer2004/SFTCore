package org.leodreamer.sftcore.common.item.advterminal;

import org.leodreamer.sftcore.api.pattern.RelativeBlockInfo;
import org.leodreamer.sftcore.common.item.advterminal.AdvTerminalSettings.Option;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.predicates.SettingsHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class BlockSelector {

    private static final Set<Block> PART_BLOCKS = new ReferenceOpenHashSet<>();

    static {
        for (var ability : PartAbility.VALUES.values()) {
            PART_BLOCKS.addAll(ability.getAllBlocks());
        }
    }

    private final AdvTerminalSettings settings;
    private final Direction front;
    private final Direction up;
    private final boolean flipped;
    private final Map<MultiPredicate, Choices> cache = new IdentityHashMap<>();
    private final Object2IntOpenHashMap<SettingsHolder<?>> totals = new Object2IntOpenHashMap<>();

    BlockSelector(AdvTerminalSettings settings, Direction front, Direction up, boolean flipped) {
        this.settings = settings;
        this.front = front;
        this.up = up;
        this.flipped = flipped;
    }

    record Candidate(BlockState state, List<SettingsHolder<?>> limits, BlockItemStateProperties orientation) {}

    private record Choices(Map<Block, Candidate> all, List<Candidate> allowed) {}

    private Choices choices(MultiPredicate predicate) {
        return cache.computeIfAbsent(predicate, this::resolve);
    }

    private Choices resolve(MultiPredicate predicate) {
        var all = new LinkedHashMap<Block, Candidate>();
        collect(predicate, new ArrayList<>(), all);
        var allowed = new ArrayList<>(all.values());
        if (
            settings.enabled(Option.NO_HATCH) && all.keySet().stream().anyMatch(block -> !PART_BLOCKS.contains(block))
        ) {
            allowed.removeIf(candidate -> PART_BLOCKS.contains(candidate.state().getBlock()));
        }
        allowed.removeIf(candidate -> {
            var block = candidate.state().getBlock();
            var category = TierBlockCategory.of(block);
            var selected = category == null ? null : settings.selected(category);
            return selected != null && selected != block && all.containsKey(selected);
        });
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
                var orientation = info instanceof RelativeBlockInfo relative ?
                    relative.orientation(front, up, flipped) : BlockItemStateProperties.EMPTY;
                result.putIfAbsent(state.getBlock(), new Candidate(orientation.apply(state), limits, orientation));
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
        var category = TierBlockCategory.of(current);
        if (!settings.enabled(Option.REPLACE) || category == null || !matches(predicate, current)) {
            return null;
        }
        var target = settings.selected(category);
        return target == null || target == current ? null : choices(predicate).all().get(target);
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
