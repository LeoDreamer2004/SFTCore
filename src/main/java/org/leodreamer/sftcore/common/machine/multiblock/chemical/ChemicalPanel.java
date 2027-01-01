package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;

import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static org.leodreamer.sftcore.common.block.ChemicalPanelBlock.Display.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DISPLAY;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.PHOTOCHEMICAL_REACTION_MODULE;

/** One front panel in a single instrument, a short row, or the seven-part status strip. */
record ChemicalPanel(BlockPos pos, Direction front, int index) {

    static ChemicalPanel locate(PatternState pattern, BlockPos pos, Direction front) {
        var left = front.getClockWise();
        int offset = 0;
        while (hasPanel(pattern, pos.relative(left, offset + 1))) {
            offset++;
        }
        var first = pos.relative(left, offset);
        int length = 1;
        while (hasPanel(pattern, first.relative(left, -length))) {
            length++;
        }
        int index = switch (length) {
            case 1 -> 0;
            case STRIP_WIDTH -> STRIP_START + offset;
            default -> 1 + offset;
        };
        return new ChemicalPanel(pos, front, index);
    }

    private static boolean hasPanel(PatternState pattern, BlockPos pos) {
        var cell = pattern.getCache().get(pos.asLong());
        return cell != null && cell.getBlockState().is(CHEMICAL_DISPLAY.get());
    }

    private boolean lit(ModularNetwork network) {
        if (!network.enabled()) {
            return false;
        }
        return switch (index) {
            case 4 -> network.modules().containsKey(MOLECULAR_COUPLING_MODULE.get());
            case 5 -> network.modules().containsKey(MOLECULAR_CLEAVAGE_MODULE.get());
            case 6 -> network.modules().containsKey(PHOTOCHEMICAL_REACTION_MODULE.get());
            case 7 -> network.modules().containsKey(POLYMERIZATION_MODULE.get());
            case 9 -> network.modules().containsKey(GROUP_SUBSTITUTION_MODULE.get());
            case 10 -> network.modules().containsKey(MOLECULAR_CYCLIZATION_MODULE.get());
            default -> true;
        };
    }

    void update(ServerLevel level, ModularNetwork network) {
        if (!level.isLoaded(pos)) {
            return;
        }
        var state = level.getBlockState(pos);
        if (!state.is(CHEMICAL_DISPLAY.get())) {
            return;
        }
        var next = state.setValue(HORIZONTAL_FACING, front).setValue(PANEL, index).setValue(LIT, lit(network));
        if (state != next) {
            level.setBlock(pos, next, Block.UPDATE_CLIENTS);
        }
    }
}
