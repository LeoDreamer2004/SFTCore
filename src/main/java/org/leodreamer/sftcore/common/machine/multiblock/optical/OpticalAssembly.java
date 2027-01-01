package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.jetbrains.annotations.Nullable;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.RIGHT;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.HIGH_REFLECTIVITY_MIRROR;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.OPTICAL_MONITOR;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.TURNING_MIRROR;

/** Apply the same profile as the preview only after all slices have matched. */
final class OpticalAssembly {

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private OpticalAssembly() {}

    static LongSet install(MultiblockControllerMachine machine, String name, @Nullable LongSet activeBlocks) {
        var lights = install(machine, name);
        if (activeBlocks == null) {
            return lights;
        }
        activeBlocks.addAll(lights);
        return activeBlocks;
    }

    static LongSet install(MultiblockControllerMachine machine, String name) {
        var lights = new LongOpenHashSet();
        if (
            machine.isRemote() || !machine.isFormed() ||
                !(machine.getSubstructurePattern(name) instanceof BlockPattern pattern)
        ) {
            return lights;
        }
        var front = machine.getFrontFacing();
        var up = machine.getUpwardsFacing();
        boolean flipped = machine.getPatternState(name).isFlipped();
        var presets = new Char2ObjectOpenHashMap<BlockState>();
        for (var entry : pattern.getPredicates().char2ObjectEntrySet()) {
            var options = entry.getValue().getCandidates();
            if (options.size() != 1 || options.getFirst().size() != 1) {
                continue;
            }
            var candidate = options.getFirst().getFirst();
            var state = candidate.getBlockState();
            if (state.getBlock() instanceof OpticalComponentBlock block) {
                if (machine.getDefinition() == TURNING_MIRROR.get() && state.is(HIGH_REFLECTIVITY_MIRROR.get())) {
                    state = turningMirror(block, front.getOpposite(), RIGHT.getRelativeFacing(front, up, flipped));
                } else {
                    state = state.setValue(FACING, front);
                }
                presets.put(entry.getCharKey(), state);
            } else if (candidate instanceof RelativeBlockInfo info && state.is(OPTICAL_MONITOR.getBlock())) {
                presets.put(entry.getCharKey(), info.orientation(front, up, flipped).apply(state));
            }
        }
        var directions = pattern.getDirections();
        var slice = directions[0].getRelativeFacing(front, up, flipped);
        var row = directions[1].getRelativeFacing(front, up, flipped);
        var column = directions[2].getRelativeFacing(front, up, flipped);
        var start = machine.getBlockPos().mutable();
        pattern.getOffset().apply(start, front, up, flipped);
        var pos = new BlockPos.MutableBlockPos();
        var level = machine.getLevel();
        for (var layer : pattern.getSlices()) {
            var rows = layer.getPattern();
            for (int repeat = 0; repeat < layer.getActualRepeats(); repeat++) {
                for (int y = 0; y < rows.length; y++) {
                    for (int x = 0; x < rows[y].length; x++) {
                        var preset = presets.get(rows[y][x]);
                        if (preset == null) {
                            continue;
                        }
                        pos.set(start).move(row, y).move(column, x);
                        var current = level.getBlockState(pos);
                        if (!current.is(preset.getBlock())) {
                            continue;
                        }
                        if (!(preset.getBlock() instanceof OpticalComponentBlock block)) {
                            if (level.getBlockEntity(pos) instanceof OpticalMonitorMachine monitor) {
                                monitor.setFrontFacing(preset.getValue(FACING));
                            }
                            continue;
                        }
                        var installed = preset;
                        if (block.lightsUp(preset)) {
                            lights.add(pos.asLong());
                            installed = preset.setValue(ACTIVE, current.getValue(ACTIVE));
                        }
                        if (installed != current) {
                            level.setBlock(pos, installed, FLAGS);
                        }
                    }
                }
                start.move(slice);
            }
        }
        return lights;
    }

    private static BlockState turningMirror(OpticalComponentBlock mirror, Direction incoming, Direction outgoing) {
        if (incoming.getAxis().isHorizontal() && outgoing.getAxis().isHorizontal()) {
            var profile = incoming.getClockWise() == outgoing ? Profile.XZ_POS : Profile.XZ_NEG;
            return mirror.defaultBlockState().setValue(FACING, outgoing).setValue(mirror.profile(), profile);
        }
        // Align the XY model's local +X axis with the horizontal leg of the beam.
        var horizontal = incoming.getAxis().isHorizontal() ? incoming : outgoing;
        var vertical = incoming.getAxis().isVertical() ? incoming : outgoing;
        var profile = vertical == Direction.UP ? Profile.XY_POS : Profile.XY_NEG;
        return mirror.defaultBlockState().setValue(FACING, horizontal.getClockWise())
            .setValue(mirror.profile(), profile);
    }
}
