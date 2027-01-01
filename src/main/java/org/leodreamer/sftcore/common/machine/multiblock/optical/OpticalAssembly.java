package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;
import org.leodreamer.sftcore.common.optics.OpticalDevice;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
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

    static <M extends WorkableMultiblockMachine & OpticalDevice> LongSet install(M machine, String name) {
        var lights = install(machine, name, machine.getActiveBlocks());
        var ports = machine.getOpticalPorts();
        ports.refresh(machine);
        ports.indicate(machine.getRecipeLogic().isWorking());
        return lights;
    }

    static LongSet install(MultiblockControllerMachine machine, String name, @Nullable LongSet activeBlocks) {
        var lights = activeBlocks == null ? new LongOpenHashSet() : activeBlocks;
        if (
            machine.isRemote() || !machine.isFormed() ||
                !(machine.getSubstructurePattern(name) instanceof BlockPattern pattern)
        ) {
            return lights;
        }
        var orientation = PatternOrientation.of(machine, machine.getPatternState(name).isFlipped());
        var presets = presets(pattern, orientation, machine.getDefinition() == TURNING_MIRROR.get());
        var level = machine.getLevel();
        StructurePlan.forEachCell(
            pattern, machine.getBlockPos(), orientation, pattern::getRepetitionCount,
            (pos, symbol, layer) -> {
                var preset = presets.get(symbol);
                if (preset != null) {
                    installAt(level, pos, preset, lights);
                }
            }
        );
        return lights;
    }

    private static Char2ObjectOpenHashMap<BlockState> presets(
        BlockPattern pattern, PatternOrientation orientation, boolean turning
    ) {
        var presets = new Char2ObjectOpenHashMap<BlockState>();
        for (var entry : pattern.getPredicates().char2ObjectEntrySet()) {
            var rule = entry.getValue();
            if (!rule.isSingle()) {
                continue;
            }
            var options = rule.predicates().getFirst().getCandidates();
            if (options.size() != 1) {
                continue;
            }
            var candidate = options.getFirst();
            var state = candidate.getBlockState();
            if (state.getBlock() instanceof OpticalComponentBlock block) {
                state = turning && state.is(HIGH_REFLECTIVITY_MIRROR.get()) ?
                    turningMirror(block, orientation.front().getOpposite(), orientation.absolute(RIGHT)) :
                    state.setValue(FACING, orientation.front());
                presets.put(entry.getCharKey(), state);
            } else if (candidate instanceof RelativeBlockInfo info && state.is(OPTICAL_MONITOR.getBlock())) {
                presets.put(entry.getCharKey(), info.orientation(orientation).apply(state));
            }
        }
        return presets;
    }

    private static void installAt(Level level, BlockPos pos, BlockState preset, LongSet lights) {
        if (!(preset.getBlock() instanceof OpticalComponentBlock block)) {
            if (level.getBlockEntity(pos) instanceof OpticalMonitorMachine monitor) {
                monitor.setFrontFacing(preset.getValue(FACING));
            }
            return;
        }
        var current = level.getBlockState(pos);
        if (!current.is(block)) {
            return;
        }
        if (block.lightsUp(preset)) {
            lights.add(pos.asLong());
            preset = preset.setValue(ACTIVE, current.getValue(ACTIVE));
        }
        if (preset != current) {
            level.setBlock(pos, preset, FLAGS);
        }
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
