package org.leodreamer.sftcore.api.machine.pattern;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.ExpandablePattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.ints.IntIntPair;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;

/** An isolated set of dimensions for GTM's default pattern. No terminal or world preferences are changed. */
public final class StructurePlan {

    public record Parameter(int index, RelativeDirection direction, Direction.Axis axis, IntSupplier minimum, int max) {

        public int min() {
            return minimum.getAsInt();
        }
    }

    public final MultiblockMachineDefinition definition;
    public final Direction front;
    public final List<Parameter> parameters;
    private final PatternOrientation orientation;
    private final MultiblockSchemaInfo info;
    public final StructurePattern pattern;
    private final StructureHelper helper;

    @Nullable
    public static StructurePlan create(MultiblockMachineDefinition definition) {
        var lookup = definition.getStructurePatterns().get(DEFAULT_STRUCTURE);
        if (lookup == null) {
            return null;
        }
        var pattern = lookup.get();
        if (pattern instanceof BlockPattern) {
            return new StructurePlan(definition, pattern, List.of());
        }
        if (pattern instanceof ExpandablePattern variable) {
            var provider = variable.getBoundsConstraints();
            if (provider != null) {
                return new StructurePlan(definition, pattern, provider.apply());
            }
        }
        return null;
    }

    public StructurePlan(MultiblockMachineDefinition definition, StructurePattern pattern, List<IntIntPair> bounds) {
        this(definition, pattern, bounds, PatternOrientation.of(definition, false));
    }

    public StructurePlan facing(Direction direction) {
        return new StructurePlan(
            definition, pattern, List.of(), new PatternOrientation(direction, Direction.UP, false)
        );
    }

    private StructurePlan(
        MultiblockMachineDefinition definition,
        StructurePattern pattern,
        List<IntIntPair> bounds,
        PatternOrientation orientation
    ) {
        this.definition = definition;
        this.pattern = pattern;
        info = new MultiblockSchemaInfo(definition);
        this.orientation = orientation;
        front = orientation.front();
        var adjustable = new ArrayList<Parameter>();
        if (pattern instanceof BlockPattern fixed) {
            var slices = fixed.getSlices();
            var direction = fixed.getDirections()[0];
            for (int i = 0; i < slices.length; i++) {
                var slice = slices[i];
                info.getUserSliceRepeats().put(i, slice.getMinRepeats());
                add(adjustable, i, direction, slice.getMinRepeats(), slice.getMaxRepeats());
            }
            helper = StructureHelper.blockPattern(info.getUserSliceRepeats());
        } else {
            for (int i = 0; i < bounds.size(); i++) {
                var direction = RelativeDirection.VALUES[i];
                var bound = StructureExamples.bounds(definition, direction, bounds.get(i));
                info.getUserDimensions().add(bound.leftInt());
                add(adjustable, i, direction, bound.leftInt(), bound.rightInt());
            }
            // Evaluate coupled lower bounds only after all six directions are present.
            for (var parameter : adjustable) {
                info.getUserDimensions().set(parameter.index, parameter.min());
            }
            helper = StructureHelper.expandable(info.getUserDimensions());
        }
        parameters = List.copyOf(adjustable);
    }

    private void add(List<Parameter> parameters, int index, RelativeDirection direction, int min, int max) {
        if (min < max) {
            parameters.add(
                new Parameter(
                    index, direction, orientation.absolute(direction).getAxis(),
                    () -> StructureExamples.minimum(info, direction, min), max
                )
            );
        }
    }

    public int repeats(int index) {
        return info.getUserSliceRepeats().get(index);
    }

    public int value(Parameter parameter) {
        return pattern instanceof BlockPattern ? info.getUserSliceRepeats().get(parameter.index) :
            info.getUserDimensions().getInt(parameter.index);
    }

    public boolean adjust(Parameter parameter, int delta) {
        int value = value(parameter);
        int next = Math.clamp((long) value + delta, parameter.min(), parameter.max);
        if (next == value) {
            return false;
        }
        if (pattern instanceof BlockPattern) {
            info.getUserSliceRepeats().put(parameter.index, next);
        } else {
            info.getUserDimensions().set(parameter.index, next);
        }
        return true;
    }

    /** Only JEI's ingredient index needs counts for the minimum layout, independent of the displayed size. */
    public static Map<Block, Integer> minimumMaterials(MultiblockMachineDefinition definition) {
        var plan = create(definition);
        if (plan == null) {
            return Map.of();
        }
        var info = plan.populate();
        var counts = info.getBlockCounts();
        for (var block : info.getStructureBlocks().values()) {
            counts.merge(block.getBlockState().getBlock(), 1, Integer::sum);
        }
        return Map.copyOf(counts);
    }

    public MultiblockSchemaInfo populate() {
        var blocks = info.getStructureBlocks();
        blocks.clear();
        helper.populate(info, blocks, pattern, info.getUserGlobalBlockPreferences(), orientation);
        StructureExamples.complete(this, info);
        blocks.values().removeIf(block -> block.getBlockState().isAir());
        return info;
    }

    @Nullable
    public MultiPredicate ruleAt(BlockPos pos) {
        return helper.getPredicateFromPos(pattern, pos, orientation);
    }

    public BlockPos controllerPos() {
        var pos = helper.findControllerPos(info.getStructureBlocks());
        return pos == null ? BlockPos.ZERO : pos;
    }

    @Nullable
    public Character symbolAt(BlockPos pos) {
        return helper.getPredicateCharFromPos(pattern, pos, orientation);
    }
}
