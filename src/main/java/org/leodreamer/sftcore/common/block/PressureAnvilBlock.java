package org.leodreamer.sftcore.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import lombok.Getter;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.VERTICAL_DIRECTION;

public final class PressureAnvilBlock extends Block {

    @Getter
    private final int tier;
    private final int[] heights;
    private final VoxelShape upright;
    private final VoxelShape inverted;

    public PressureAnvilBlock(Properties properties, int tier, int... heights) {
        super(properties.noOcclusion());
        this.tier = tier;
        this.heights = heights;
        upright = shape(false);
        inverted = shape(true);
        registerDefaultState(defaultBlockState().setValue(VERTICAL_DIRECTION, Direction.UP));
    }

    public int steps() {
        return heights.length;
    }

    public int height(int step) {
        return step == 0 ? 0 : heights[step - 1];
    }

    private VoxelShape shape(boolean invert) {
        var shape = Shapes.empty();
        for (int i = 0; i < steps(); i++) {
            int bottom = invert ? 16 - height(i + 1) : height(i);
            int top = invert ? 16 - height(i) : height(i + 1);
            shape = Shapes.or(shape, box(i, bottom, i, 16 - i, top, 16 - i));
        }
        return shape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VERTICAL_DIRECTION);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var face = context.getClickedFace();
        boolean down = face == Direction.DOWN || (face.getAxis().isHorizontal() &&
            context.getClickLocation().y - context.getClickedPos().getY() > 0.5);
        return defaultBlockState().setValue(VERTICAL_DIRECTION, down ? Direction.DOWN : Direction.UP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(VERTICAL_DIRECTION) == Direction.UP ? upright : inverted;
    }
}
