package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.block.SpacePanelBlock.FlightDisplay;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo.orientedBlock;

/** Geometry in the file's coordinates, shared by placement, previews and formed machines. */
public final class SpaceLayout extends BlockPattern {

    private static final PatternOrientation BLUEPRINT = new PatternOrientation(Direction.SOUTH, Direction.UP, false);

    private static final int PRIVATE_USE_START = 0xE000;

    private record Mount(BlockState state, RelativeDirection side) {}

    private final Map<BlockPos, Mount> mounts = new HashMap<>();
    private final BlockPos baseCenter;
    private @Nullable BlockPos returnDisplay;

    SpaceLayout(BlockPattern pattern, Map<Character, Block> fittings) {
        super(
            pattern.getSlices(), pattern.getSliceStrategy(), pattern.getDimensions(), pattern.getDirections(),
            pattern.getOffset(), null, pattern.getPredicates()
        );
        var start = BlockPos.ZERO.mutable();
        var used = new CharOpenHashSet();
        var variants = new HashMap<Mount, Character>();
        getOffset().apply(start, BLUEPRINT.front(), BLUEPRINT.upwards(), false);
        baseCenter = start.offset(dimensions[2] / 2, 0, dimensions[0] / 2);
        StructurePlan.forEachCell(this, BlockPos.ZERO, BLUEPRINT, i -> 1, (pos, symbol, z) -> {
            int x = pos.getX() - start.getX();
            int y = pos.getY() - start.getY();
            var side = switch (symbol) {
                case 'P', 'p', 'q', 'o' -> outward(x, y, z);
                case 'm' -> mirror(x, z);
                // Vanilla door panels sit against the edge opposite their facing.
                case 'v', '<', 's', 'y', 'z' -> FRONT;
                case 'X' -> LEFT;
                case 'Y', 'l', 'i' -> BACK;
                case 'Z' -> RIGHT;
                default -> null;
            };
            if (side != null) {
                var state = fittings.get(symbol).defaultBlockState();
                if (symbol == '<') {
                    returnDisplay = pos.immutable();
                    state = state.setValue(FlightDisplay.BACK, true);
                } else if (state.getBlock() instanceof DoorBlock) {
                    var half = symbol == 'i' || symbol == 'z' ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER;
                    state = state.setValue(DoorBlock.HALF, half);
                }
                var mount = new Mount(state, side);
                mounts.put(pos.immutable(), mount);
                // GTM's preview and the terminal both resolve candidates by character. Keep the first
                // orientation under the file symbol and give other faces private in-memory aliases.
                char key = variants.computeIfAbsent(mount, part -> {
                    char alias = used.contains(symbol) ? (char) (PRIVATE_USE_START + variants.size()) : symbol;
                    getPredicates().put(alias, orientedBlock(part.state(), part.side()));
                    return alias;
                });
                slices[z].getPattern()[y][x] = key;
                used.add(key);
            } else {
                used.add(symbol);
            }
        });
        getPredicates().keySet().retainAll(used);
    }

    private RelativeDirection outward(int x, int y, int z) {
        if (z == 0 || z == dimensions[0] - 1) {
            return z == 0 ? BACK : FRONT;
        }
        if (x == 0 || x == dimensions[2] - 1) {
            return x == 0 ? RIGHT : LEFT;
        }
        if (y == 0 || y == dimensions[1] - 1) {
            return y == 0 ? DOWN : UP;
        }
        throw new IllegalArgumentException("Port does not lie on a blueprint face: " + x + ", " + y + ", " + z);
    }

    private RelativeDirection mirror(int x, int z) {
        int dx = x - dimensions[2] / 2;
        int dz = z - dimensions[0] / 2;
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx < 0 ? RIGHT : LEFT;
        }
        return dz < 0 ? BACK : FRONT;
    }

    @Nullable
    private static SpaceLayout activeLayout(MultiblockControllerMachine machine) {
        var pattern = machine.getDefaultStructurePattern();
        if (
            machine instanceof ExpandableMultiblockMachine controller &&
                pattern instanceof ExpandablePattern expandable
        ) {
            int tier = Math.max(1, controller.getExpansionTier());
            pattern = expandable.getLevels().get(tier - 1);
        }
        return pattern instanceof SpaceLayout layout ? layout : null;
    }

    /** Local (0, 0, 0) in the authored drawings, also available before formation and on the client. */
    public static BlockPos baseCenter(MultiblockControllerMachine machine) {
        var layout = activeLayout(machine);
        if (layout == null) {
            throw new IllegalArgumentException("Not a space layout: " + machine.getDefinition().getName());
        }
        return worldPosition(machine, layout.baseCenter);
    }

    public static @Nullable BlockPos returnDisplay(MultiblockControllerMachine machine) {
        var layout = activeLayout(machine);
        return layout == null || layout.returnDisplay == null ? null : worldPosition(machine, layout.returnDisplay);
    }

    private static BlockPos worldPosition(MultiblockControllerMachine machine, BlockPos offset) {
        return machine.getBlockPos().offset(BLUEPRINT.transformOffset(offset, PatternOrientation.of(machine)));
    }

    /** Apply the matched orientation only after GTM has accepted the entire layout. */
    public static void align(MultiblockControllerMachine machine) {
        if (!machine.isFormed() || !(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        var layout = activeLayout(machine);
        if (layout == null) {
            return;
        }
        var orientation = PatternOrientation.of(machine);
        var cache = machine.getDefaultPatternState().getCache();
        for (var entry : layout.mounts.entrySet()) {
            var pos = machine.getBlockPos().offset(BLUEPRINT.transformOffset(entry.getKey(), orientation));
            var mount = entry.getValue();
            var info = cache.getOrDefault(pos.asLong(), BlockInfo.EMPTY);
            if (info == BlockInfo.EMPTY || !level.isLoaded(pos)) {
                continue;
            }
            var state = level.getBlockState(pos);
            var side = orientation.absolute(mount.side());
            if (!state.is(mount.state().getBlock())) {
                continue;
            }
            if (info.getBlockEntity() instanceof OpticalPortMachine port) {
                if (port.getFrontFacing() != side) {
                    // A machine rotation notifies GTM synchronously, unlike the passive panels.
                    // Exclude just this port while its block entity updates the optical network.
                    cache.remove(pos.asLong());
                    try {
                        port.setFrontFacing(side);
                    } finally {
                        cache.put(pos.asLong(), info.withBlockState(level.getBlockState(pos)));
                    }
                }
                continue;
            }
            var facing = state.hasProperty(HORIZONTAL_FACING) ? HORIZONTAL_FACING : FACING;
            var aligned = state.setValue(facing, side);
            if (aligned != state && level.setBlock(pos, aligned, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE)) {
                cache.put(pos.asLong(), info.withBlockState(aligned));
            }
        }
    }
}
