package org.leodreamer.sftcore.client.model;

import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;

import com.gregtechceu.gtceu.client.model.ctm.OctagonalOrientation;
import com.gregtechceu.gtceu.client.model.ctm.TextureConnections;
import com.gregtechceu.gtceu.core.util.extensions.BakedQuadExt;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.client.model.ctm.OctagonalOrientation.LEFT;
import static com.gregtechceu.gtceu.client.model.ctm.OctagonalOrientation.RIGHT;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine.LIGHT;

@ParametersAreNonnullByDefault
public final class OpticalMonitorConnections extends TextureConnections {

    private final int light;

    public OpticalMonitorConnections(OpticalMonitorMachine monitor) {
        light = monitor.getRenderState().getValue(LIGHT);
    }

    public static boolean isPanel(BakedQuad quad) {
        String key = ((BakedQuadExt) quad).gtceu$getTextureKey();
        return "#panel".equals(key) || "#lamp".equals(key);
    }

    @Override
    public void buildConnectionMap(BlockAndTintGetter world, BlockPos pos, BlockState state, Direction side) {
        setConnectedState(LEFT, matches(world, pos, side, LEFT));
        setConnectedState(RIGHT, matches(world, pos, side, RIGHT));
    }

    private boolean matches(BlockAndTintGetter world, BlockPos pos, Direction side, OctagonalOrientation direction) {
        return world.getBlockEntity(direction.applyConnection(pos, side)) instanceof OpticalMonitorMachine other &&
            other.getFrontFacing() == side && other.getRenderState().getValue(LIGHT) == light;
    }
}
