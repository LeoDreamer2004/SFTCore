package org.leodreamer.sftcore.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class EngineBellBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.or(
        box(4, 10, 4, 12, 16, 12), box(2, 5, 2, 14, 10, 14), box(0, 0, 0, 16, 5, 16)
    );

    public EngineBellBlock(Properties properties) {
        super(properties.noOcclusion());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
