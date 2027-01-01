package org.leodreamer.sftcore.client.model;

import com.gregtechceu.gtceu.client.model.ctm.OctagonalOrientation;
import com.gregtechceu.gtceu.client.model.ctm.TextureConnections;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.block.OpticalFiberBlock.*;

@ParametersAreNonnullByDefault
public final class OpticalFiberConnections extends TextureConnections {

    @Override
    public void buildConnectionMap(BlockAndTintGetter world, BlockPos pos, BlockState state, Direction side) {
        // End pieces and middle pieces have different block states, even on the same continuous pipe.
        var axis = state.getValue(AXIS);
        for (var direction : OctagonalOrientation.VALUES) {
            var offset = direction.getOffset(side);
            int step = offset.get(axis);
            if (step != 0 && offset.distManhattan(BlockPos.ZERO) == 1) {
                setConnectedState(direction, state.getValue(step > 0 ? CONNECT_POS : CONNECT_NEG));
            }
        }
    }
}
