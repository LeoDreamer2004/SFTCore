package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.UPWARDS_FACING;

/** One placement pass. Preview and construction use the same coordinates, constraints and tier selection. */
final class TerminalLayout {

    record Cell(BlockPos pos, MultiPredicate predicate, BlockSelector.Layer layer) {}

    final List<Cell> cells = new ArrayList<>();
    final BlockSelector selector;
    private final Int2ObjectOpenHashMap<BlockSelector.Layer> layers = new Int2ObjectOpenHashMap<>();

    static int level(ExpandablePattern pattern, TerminalSettings settings) {
        return settings.dimensions().isEmpty() ? 1 :
            Math.clamp(settings.dimensions().getFirst(), 1, pattern.getLevels().size());
    }

    static BlockPattern selected(BlockPattern base, TerminalSettings settings) {
        return base instanceof ExpandablePattern expandable ?
            expandable.getLevels().get(level(expandable, settings) - 1) : base;
    }

    static void configure(StructurePlan plan, TerminalSettings settings) {
        for (int i = 0; i < Math.min(plan.parameters.size(), settings.dimensions().size()); i++) {
            var parameter = plan.parameters.get(i);
            plan.adjust(parameter, settings.dimensions().get(i) - plan.value(parameter));
        }
    }

    static CompletableFuture<TerminalLayout> atController(
        StructurePlan plan, ControllerInfo info, TerminalSettings settings, boolean preview
    ) {
        var origin = info.pos().pos();
        if (preview) {
            configure(plan, settings);
            return CompletableFuture.completedFuture(new TerminalLayout(plan, info, settings, origin));
        }
        return prepare(plan, settings, snapshot -> new TerminalLayout(snapshot, info, settings, origin));
    }

    // Only fixed patterns can be expanded without touching the shared schema world.
    static <T> CompletableFuture<T> prepare(
        StructurePlan plan, TerminalSettings settings, Function<StructurePlan, T> factory
    ) {
        configure(plan, settings);
        if (plan.pattern instanceof BlockPattern base && plan.large(selected(base, settings))) {
            var snapshot = plan.fixedSnapshot();
            return CompletableFuture.supplyAsync(() -> factory.apply(snapshot), Util.backgroundExecutor());
        }
        return CompletableFuture.completedFuture(factory.apply(plan));
    }

    TerminalLayout(StructurePlan plan, ControllerInfo info, TerminalSettings settings, BlockPos origin) {
        selector = new BlockSelector(settings, info);
        if (plan.pattern instanceof BlockPattern base) {
            var pattern = selected(base, settings);
            StructurePlan.forEachCell(
                pattern, origin, selector.orientation,
                i -> pattern == base ? plan.repeats(i) : pattern.getSlices()[i].getMinRepeats(),
                (pos, symbol, layer) -> {
                    if (!pos.equals(origin)) {
                        addCell(pos, pattern.getPredicates().get(symbol), layer);
                    }
                }
            );
        } else {
            expandable(plan, origin);
        }
    }

    private void addCell(BlockPos pos, MultiPredicate rule, int layer) {
        if (!rule.isAny() && !rule.isAir() && !rule.isController()) {
            cells.add(new Cell(pos.immutable(), rule, layers.computeIfAbsent(layer, ignored -> selector.new Layer())));
        }
    }

    private void expandable(StructurePlan plan, BlockPos origin) {
        var schema = plan.populate();
        var blocks = schema.getStructureBlocks();
        var anchor = plan.controllerPos();
        if (!blocks.containsKey(anchor) || !blocks.get(anchor).getBlockState().is(schema.getDefinition().getBlock())) {
            return;
        }
        for (var pos : blocks.keySet()) {
            var rule = plan.ruleAt(pos);
            if (!pos.equals(anchor) && rule != null) {
                var target = StructureHelper.reorientPos(
                    pos, anchor, schema.getOrientation(), origin, selector.orientation
                );
                addCell(target, rule, pos.getY());
            }
        }
    }

    Map<BlockPos, BlockState> preview(ControllerInfo info) {
        var result = new LinkedHashMap<BlockPos, BlockState>();
        var state = info.definition().getBlock().defaultBlockState();
        var rotation = info.definition().getRotationState();
        if (rotation != RotationState.NONE && rotation.test(info.facing())) {
            state = state.setValue(rotation.property, info.facing());
        }
        if (state.hasProperty(UPWARDS_FACING)) {
            state = state.setValue(UPWARDS_FACING, selector.orientation.upwards());
        }
        result.put(BlockPos.ZERO, state);
        for (var cell : cells) {
            cell.layer().place(cell.predicate(), candidate -> {
                result.put(cell.pos(), candidate.state());
                return true;
            });
        }
        return result;
    }
}
