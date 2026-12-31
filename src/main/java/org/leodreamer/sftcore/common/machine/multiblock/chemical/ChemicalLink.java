package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.machine.expandable.ExpansionLink;
import org.leodreamer.sftcore.api.machine.expandable.ExpansionNetwork;

import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DISPLAY;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DOCKING_PORT;

final class ChemicalLink extends ExpansionLink {

    private final List<ChemicalPanel> panels = new ArrayList<>();

    ChemicalLink() {
        super(ChemicalControlCoreMachine.class, CHEMICAL_DOCKING_PORT.get());
    }

    @Override
    protected void clearStructure() {
        super.clearStructure();
        panels.clear();
    }

    @Override
    protected void onStructureBlock(PatternState pattern, long pos, BlockState state) {
        if (state.is(CHEMICAL_DISPLAY.get())) {
            panels.add(ChemicalPanel.locate(pattern, BlockPos.of(pos), getMachine().getFrontFacing()));
        }
    }

    @Override
    protected void onPortLocated(ServerLevel level, BlockPos pos, BlockState state, Direction outward) {
        if (state.getValue(HORIZONTAL_FACING) != outward) {
            level.setBlock(pos, state.setValue(HORIZONTAL_FACING, outward), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void onNetworkChanged(ServerLevel level, ExpansionNetwork network) {
        for (var panel : panels) {
            panel.update(level, network);
        }
    }
}
