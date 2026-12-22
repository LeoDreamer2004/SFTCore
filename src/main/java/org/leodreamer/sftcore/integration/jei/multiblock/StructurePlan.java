package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.mixin.gregtech.xei.BlockPatternHelperAccessor;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.mui.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.ExpandablePattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.AbstractStructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.ints.IntIntPair;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;

/** An isolated set of dimensions for GTM's default pattern. No terminal or world preferences are changed. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class StructurePlan {

    record Parameter(int index, RelativeDirection direction, Direction.Axis axis, int min, int max) {}

    final Direction front;
    final List<Parameter> parameters;
    private final Direction up;
    private final MultiblockSchemaInfo info;
    private final IBlockPattern pattern;
    private final AbstractStructureHelper helper;

    @Nullable
    static StructurePlan create(MultiblockMachineDefinition definition) {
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

    private StructurePlan(MultiblockMachineDefinition definition, IBlockPattern pattern, List<IntIntPair> bounds) {
        this.pattern = pattern;
        var rotation = definition.getRotationState();
        front = rotation.defaultDirection;
        up = rotation == RotationState.Y_AXIS ? Direction.NORTH : Direction.UP;
        info = new MultiblockSchemaInfo(definition);
        var adjustable = new ArrayList<Parameter>();
        if (pattern instanceof BlockPattern fixed) {
            var slices = fixed.getSlices();
            var direction = fixed.getDirections()[0];
            for (int i = 0; i < slices.length; i++) {
                var slice = slices[i];
                info.getUserSliceRepeats().put(i, slice.getMinRepeats());
                add(adjustable, i, direction, slice.getMinRepeats(), slice.getMaxRepeats());
            }
            helper = AbstractStructureHelper.blockPattern(info.getUserSliceRepeats());
        } else {
            for (int i = 0; i < bounds.size(); i++) {
                var direction = RelativeDirection.VALUES[i];
                var bound = StructureExamples.bounds(definition, direction, bounds.get(i));
                info.getUserDimensions().add(bound.leftInt());
                add(adjustable, i, direction, bound.leftInt(), bound.rightInt());
            }
            helper = AbstractStructureHelper.expandable(info.getUserDimensions());
        }
        parameters = List.copyOf(adjustable);
    }

    private void add(List<Parameter> parameters, int index, RelativeDirection direction, int min, int max) {
        if (min < max) {
            parameters.add(new Parameter(index, direction, direction.getRelativeFacing(front, up).getAxis(), min, max));
        }
    }

    int value(Parameter parameter) {
        return pattern instanceof BlockPattern ? info.getUserSliceRepeats().get(parameter.index) :
            info.getUserDimensions().getInt(parameter.index);
    }

    boolean adjust(Parameter parameter, int delta) {
        int value = value(parameter);
        int next = Math.clamp((long) value + delta, parameter.min, parameter.max);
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
    static Map<Block, Integer> minimumMaterials(MultiblockMachineDefinition definition) {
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

    MultiblockSchemaInfo populate() {
        var blocks = info.getStructureBlocks();
        blocks.clear();
        helper.populate(info, blocks, pattern, info.getUserGlobalBlockPreferences(), front, up, false);
        StructureExamples.complete(this, info);
        blocks.values().removeIf(block -> block.getBlockState().isAir());
        return info;
    }

    @Nullable
    MultiPredicate ruleAt(BlockPos pos) {
        if (helper instanceof BlockPatternHelperAccessor accessor) {
            var symbols = accessor.sftcore$placedSymbols();
            return pattern.getPredicates().get(symbols[pos.getX()][pos.getY()][pos.getZ()]);
        }
        return helper.getPredicateFromPos(pattern, pos, front, up, false);
    }
}
