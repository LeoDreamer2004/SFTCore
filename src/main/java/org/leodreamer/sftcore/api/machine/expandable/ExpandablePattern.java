package org.leodreamer.sftcore.api.machine.expandable;

import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import lombok.Getter;

import java.util.List;
import java.util.function.Consumer;

/**
 * Each level is a complete layout around the same controller, so GTM applies hatch limits
 * across the entire machine rather than requiring another set of hatches per extension.
 */
public final class ExpandablePattern extends BlockPattern {

    /** Complete layouts in build order, starting with the base. */
    @Getter
    private final List<BlockPattern> levels;

    /** The base uses the machine ID. Each expansion adds a numbered file, e.g. _2.mbp. */
    public static ExpandablePattern fromFiles(
        MultiblockMachineDefinition definition, int levels, Consumer<MultiblockPatternBuilder> palette
    ) {
        if (levels < 2) {
            throw new IllegalArgumentException("An expandable structure needs a base and at least one extension");
        }
        var patterns = new BlockPattern[levels];
        for (int i = 0; i < levels; i++) {
            String suffix = i == 0 ? "" : "_" + (i + 1);
            var builder = MultiblockFileReader.start(definition.getName() + suffix);
            palette.accept(builder);
            patterns[i] = (BlockPattern) builder.build();
            retainLayoutPredicates(patterns[i]);
        }
        return new ExpandablePattern(patterns[0], List.of(patterns));
    }

    // GTM checks global minima for every registered symbol, including those used only by later levels.
    private static void retainLayoutPredicates(BlockPattern layout) {
        var used = new CharOpenHashSet();
        for (var slice : layout.getSlices()) {
            for (var row : slice.getPattern()) {
                for (char symbol : row) {
                    used.add(symbol);
                }
            }
        }
        layout.getPredicates().keySet().retainAll(used);
    }

    private ExpandablePattern(BlockPattern base, List<BlockPattern> levels) {
        super(
            base.getSlices(), base.getSliceStrategy(), base.getDimensions(), base.getDirections(),
            base.getOffset(), null, base.getPredicates()
        );
        this.levels = levels;
    }

    /** Read a fixed layout on either side without scanning the world or duplicating its coordinates. */
    public char symbolAt(ExpandableMultiblockMachine controller, BlockPos pos) {
        int tier = controller.getExpansionTier();
        if (tier == 0) {
            return ' ';
        }
        var pattern = levels.get(tier - 1);
        var offset = pos.subtract(controller.getBlockPos());
        int slice = indexOf(pattern, controller, offset, 0);
        int row = indexOf(pattern, controller, offset, 1);
        int column = indexOf(pattern, controller, offset, 2);
        var size = pattern.getDimensions();
        if (slice < 0 || row < 0 || column < 0 || slice >= size[0] || row >= size[1] || column >= size[2]) {
            return ' ';
        }
        return pattern.getSlices()[slice].charAt(row, column);
    }

    private static int indexOf(
        BlockPattern pattern, ExpandableMultiblockMachine controller, BlockPos offset, int axis
    ) {
        var direction = pattern.getDirections()[axis];
        var project = direction.getPosSorter(
            controller.getFrontFacing(), controller.getUpwardsFacing(), controller.isFlipped()
        );
        return project.applyAsInt(offset) - pattern.getOffset().get(direction);
    }

    /** Probe each addition in isolation. Partial expansions must never claim hatches or leak errors. */
    int matchExtensions(Level level, ExpandableMultiblockMachine controller, int tier) {
        var main = controller.getDefaultPatternState();
        if (tier == levels.size()) {
            return tier;
        }
        var pos = controller.getBlockPos();
        var probe = new PatternState();
        probe.setController(controller, pos);
        while (tier < levels.size()) {
            probe.getCache().clear();
            var extension = levels.get(tier);
            if (
                !extension.checkPatternAt(
                    level, probe, pos, controller.getFrontFacing(), controller.getUpwardsFacing(), main.isFlipped()
                )
            ) {
                break;
            }
            main.getCache().clear();
            main.getCache().putAll(probe.getCache());
            tier++;
        }
        return tier;
    }

    @Override
    public boolean checkPatternAt(
        Level level, PatternState state, BlockPos origin, Direction front, Direction up, boolean flipped
    ) {
        if (!flipped) {
            return super.checkPatternAt(level, state, origin, front, up, false);
        }
        // GTM keeps the failed normal match when trying the mirror. Watch both only if neither forms:
        // otherwise a hatch at the failed position would become part of the mirrored machine.
        var normal = new Long2ObjectOpenHashMap<>(state.getCache());
        state.getCache().clear();
        if (super.checkPatternAt(level, state, origin, front, up, true)) {
            return true;
        }
        state.getCache().putAll(normal);
        return false;
    }
}
