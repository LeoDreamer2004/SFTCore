package org.leodreamer.sftcore.api.machine.expandable;

import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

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
    private final boolean rebuildable;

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
        return new ExpandablePattern(patterns[0], List.of(patterns), false);
    }

    /** Complete, independent layouts. A higher tier may replace or remove parts of the lower tiers. */
    public static ExpandablePattern rebuildable(List<BlockPattern> layouts) {
        if (layouts.size() < 2) {
            throw new IllegalArgumentException("A rebuildable structure needs at least two layouts");
        }
        layouts.forEach(ExpandablePattern::retainLayoutPredicates);
        return new ExpandablePattern(layouts.getFirst(), List.copyOf(layouts), true);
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

    private ExpandablePattern(BlockPattern base, List<BlockPattern> levels, boolean rebuildable) {
        super(
            base.getSlices(), base.getSliceStrategy(), base.getDimensions(), base.getDirections(),
            base.getOffset(), null, base.getPredicates()
        );
        this.levels = levels;
        this.rebuildable = rebuildable;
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
        // A fresh replacement check already tried every larger layout in descending order.
        if (tier == levels.size() || (rebuildable && main.getState() == PatternState.CheckState.VALID_UNCACHED)) {
            return tier;
        }
        var pos = controller.getBlockPos();
        var probe = new PatternState();
        probe.setController(controller, pos);
        for (int i = tier; i < levels.size(); i++) {
            probe.getCache().clear();
            var extension = levels.get(i);
            if (
                !extension.checkPatternAt(
                    level, probe, pos, controller.getFrontFacing(), controller.getUpwardsFacing(), main.isFlipped()
                )
            ) {
                if (rebuildable) {
                    continue;
                }
                break;
            }
            main.getCache().clear();
            main.getCache().putAll(probe.getCache());
            tier = i + 1;
        }
        return tier;
    }

    @Override
    public boolean checkPatternAt(
        Level level, PatternState state, BlockPos origin, Direction front, Direction up, boolean flipped
    ) {
        // A failed layout must keep watching the blocks that would repair it, but must never
        // contribute hatches to a successful layout (including GTM's second, mirrored attempt).
        var failed = new Long2ObjectOpenHashMap<BlockInfo>();
        if (flipped) {
            failed.putAll(state.getCache());
        }
        for (int tier = rebuildable ? levels.size() : 1; tier > 0; tier--) {
            state.getCache().clear();
            if (levels.get(tier - 1).checkPatternAt(level, state, origin, front, up, flipped)) {
                if (
                    state.getController() instanceof ExpandableMultiblockMachine machine &&
                        state == machine.getDefaultPatternState()
                ) {
                    machine.matchedTier = tier;
                }
                return true;
            }
            if (tier > 1) {
                failed.putAll(state.getCache());
            }
        }
        state.getCache().putAll(failed);
        return false;
    }
}
