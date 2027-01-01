package org.leodreamer.sftcore.common.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

public class NonlinearCrystalBlock extends TransparentBlock {

    public NonlinearCrystalBlock(Properties properties) {
        super(properties.noOcclusion());
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
        // Hide interior panes across bands. GT's CTM still joins the outer frame only within one band.
        return neighbor.getBlock() instanceof NonlinearCrystalBlock;
    }
}
