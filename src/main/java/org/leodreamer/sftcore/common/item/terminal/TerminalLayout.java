package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.modular.ModularPattern;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings.Option;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/** One placement pass. Preview and construction use the same coordinates, constraints and tier selection. */
final class TerminalLayout {

    record Cell(BlockPos pos, MultiPredicate predicate, BlockSelector.Layer layer) {}

    final List<Cell> cells = new ArrayList<>();
    final BlockSelector selector;

    static int level(ModularPattern pattern, TerminalSettings settings) {
        return settings.dimensions().isEmpty() ? 1 :
            Math.clamp(settings.dimensions().getFirst(), 1, pattern.getModules().size());
    }

    static BlockPattern selected(BlockPattern base, TerminalSettings settings) {
        return base instanceof ModularPattern modular ? modular.getModules().get(level(modular, settings) - 1) : base;
    }

    static void configure(StructurePlan plan, TerminalSettings settings) {
        for (int i = 0; i < Math.min(plan.parameters.size(), settings.dimensions().size()); i++) {
            var parameter = plan.parameters.get(i);
            plan.adjust(parameter, settings.dimensions().get(i) - plan.value(parameter));
        }
    }

    TerminalLayout(StructurePlan plan, ControllerInfo info, TerminalSettings settings, BlockPos origin) {
        var front = info.facing();
        var up = info.upFace();
        boolean flipped = settings.enabled(Option.FLIP) != info.flipped();
        selector = new BlockSelector(settings, front, up, flipped);
        configure(plan, settings);
        if (plan.pattern instanceof BlockPattern base) {
            fixed(plan, selected(base, settings), origin, front, up, flipped);
        } else {
            expandable(plan, origin, new PatternOrientation(front, up, flipped));
        }
    }

    private void expandable(StructurePlan plan, BlockPos origin, PatternOrientation orientation) {
        var schema = plan.populate();
        var blocks = schema.getStructureBlocks();
        var anchor = plan.controllerPos();
        if (!blocks.containsKey(anchor) || !blocks.get(anchor).getBlockState().is(schema.getDefinition().getBlock())) {
            return;
        }
        var layers = new HashMap<Integer, BlockSelector.Layer>();
        for (var pos : blocks.keySet()) {
            var rule = plan.ruleAt(pos);
            if (pos.equals(anchor) || rule == null || rule.isAny() || rule.isAir() || rule.isController()) {
                continue;
            }
            var target = StructureHelper.reorientPos(pos, anchor, schema.getOrientation(), origin, orientation);
            cells.add(new Cell(target, rule, layers.computeIfAbsent(pos.getY(), ignored -> selector.new Layer())));
        }
    }

    private void fixed(
        StructurePlan plan, BlockPattern pattern, BlockPos origin, Direction front, Direction up, boolean flipped
    ) {
        var start = origin.mutable();
        pattern.getOffset().apply(start, front, up, flipped);
        var directions = pattern.getDirections();
        var depth = directions[0].getRelativeFacing(front, up, flipped);
        var vertical = directions[1].getRelativeFacing(front, up, flipped);
        var horizontal = directions[2].getRelativeFacing(front, up, flipped);
        int index = 0;
        for (var slice : pattern.getSlices()) {
            int repeats = plan.pattern == pattern ? plan.repeats(index++) : slice.getMinRepeats();
            for (int repeat = 0; repeat < repeats; repeat++) {
                var layer = selector.new Layer();
                var rowStart = start.mutable();
                for (var row : slice.getPattern()) {
                    var pos = rowStart.mutable();
                    for (char symbol : row) {
                        var predicate = pattern.getPredicates().get(symbol);
                        if (
                            !predicate.isAir() && !predicate.isAny() && !predicate.isController() &&
                                !pos.equals(origin)
                        ) {
                            cells.add(new Cell(pos.immutable(), predicate, layer));
                        }
                        pos.move(horizontal);
                    }
                    rowStart.move(vertical);
                }
                start.move(depth);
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
