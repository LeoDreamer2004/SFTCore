package org.leodreamer.sftcore.api.machine.pattern;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.ExpandablePattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.multiblock.util.BlockPatternStructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;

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
    public final PatternOrientation orientation;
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
        return oriented(new PatternOrientation(direction, Direction.UP, false));
    }

    public StructurePlan oriented(PatternOrientation orientation) {
        return new StructurePlan(definition, pattern, List.of(), orientation);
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
            helper = new FixedLayout(info.getUserSliceRepeats());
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

    public boolean large() {
        return pattern instanceof BlockPattern fixed && large(fixed);
    }

    public boolean large(BlockPattern fixed) {
        var size = fixed.getDimensions();
        int depth = 0;
        var slices = fixed.getSlices();
        for (int i = 0; i < slices.length; i++) {
            depth += fixed == pattern ? repeats(i) : slices[i].getMinRepeats();
        }
        return (long) depth * size[1] * size[2] >= 2048;
    }

    /** Detach the repeat counts from the live dimension controls before dispatching a fixed pattern. */
    public StructurePlan fixedSnapshot() {
        var copy = new StructurePlan(definition, pattern, List.of(), orientation);
        copy.info.getUserSliceRepeats().putAll(info.getUserSliceRepeats());
        return copy;
    }

    public int repeats(int index) {
        return info.getUserSliceRepeats().get(index);
    }

    @FunctionalInterface
    public interface CellVisitor {

        /** The cursor is reused. Copy it before storing a position. */
        void visit(BlockPos pos, char symbol, int layer);
    }

    /** Walk a fixed pattern with either the terminal's selected repeats or the machine's matched repeats. */
    public static void forEachCell(
        BlockPattern pattern, BlockPos origin, PatternOrientation orientation,
        IntUnaryOperator repeats, CellVisitor visitor
    ) {
        var start = origin.mutable();
        pattern.getOffset().apply(start, orientation.front(), orientation.upwards(), orientation.flipped());
        var directions = orientation.absolute(pattern.getDirections());
        var pos = new BlockPos.MutableBlockPos();
        var slices = pattern.getSlices();
        int layer = 0;
        for (int i = 0; i < slices.length; i++) {
            int count = repeats.applyAsInt(i);
            for (int repeat = 0; repeat < count; repeat++) {
                int y = 0;
                for (var row : slices[i].getPattern()) {
                    pos.set(start).move(directions[1], y++);
                    for (char symbol : row) {
                        visitor.visit(pos, symbol, layer);
                        pos.move(directions[2]);
                    }
                }
                start.move(directions[0]);
                layer++;
            }
        }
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

    public static boolean isUpperDoor(BlockState state) {
        return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER;
    }

    /** Both halves are rendered and selectable, but a single door item places them together. */
    public static int materialCount(Block block, List<BlockPos> positions, Long2ReferenceMap<BlockState> states) {
        if (!(block instanceof DoorBlock)) {
            return positions.size();
        }
        return (int) positions.stream().filter(pos -> !isUpperDoor(states.get(pos.asLong()))).count();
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
            var state = block.getBlockState();
            if (!isUpperDoor(state)) {
                counts.merge(state.getBlock(), 1, Integer::sum);
            }
        }
        return Map.copyOf(counts);
    }

    public MultiblockSchemaInfo populate() {
        var blocks = info.getStructureBlocks();
        blocks.clear();
        helper.populate(info, blocks, pattern, info.getUserGlobalBlockPreferences(), orientation);
        return finish();
    }

    public CompletableFuture<MultiblockSchemaInfo> populateAsync(Executor client) {
        if (!(helper instanceof FixedLayout fixed) || !large() || !info.getBlockPreferences().isEmpty()) {
            return CompletableFuture.completedFuture(populate());
        }
        return CompletableFuture.runAsync(() -> fixed.place(info, pattern, orientation), Util.backgroundExecutor())
            .thenApplyAsync(ignored -> {
                fixed.orient(info, orientation);
                return finish();
            }, client);
    }

    // Split GTM's populate at the point where rotation creates BlockInfo and touches its shared fake level.
    private static final class FixedLayout extends BlockPatternStructureHelper {

        FixedLayout(Int2IntMap repeats) {
            super(repeats);
        }

        void place(MultiblockSchemaInfo info, StructurePattern pattern, PatternOrientation orientation) {
            var blocks = info.getStructureBlocks();
            blocks.clear();
            setup(pattern, orientation, info.isIgnorePreviewCount());
            var predicates = pattern.getPredicates();
            var preferences = info.getUserGlobalBlockPreferences();
            if (!preferences.isEmpty()) {
                populateWithUserBlockPreferences(info, blocks, pattern, predicates, preferences, orientation);
            }
            populateFromPattern(info, blocks, pattern, predicates, orientation);
        }

        void orient(MultiblockSchemaInfo info, PatternOrientation orientation) {
            fixRotationsAndFacing(info.getStructureBlocks(), orientation, controllerBlock, false);
        }
    }

    private MultiblockSchemaInfo finish() {
        var blocks = info.getStructureBlocks();
        StructureExamples.complete(this, info);
        blocks.values().removeIf(block -> block.getBlockState().isAir());
        // GTM rotates machine parts, but leaves directional casing candidates in their north-facing pose.
        if (front != Direction.NORTH || orientation.upwards() != Direction.UP || orientation.flipped()) {
            blocks.replaceAll(
                (pos, block) -> block instanceof RelativeBlockInfo relative ?
                    block.withBlockState(relative.orientation(orientation).apply(block.getBlockState())) : block
            );
        }
        return info;
    }

    @Nullable
    public MultiPredicate ruleAt(BlockPos pos) {
        var symbol = symbolAt(pos);
        return symbol == null ? null : pattern.getPredicates().get(symbol.charValue());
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
