package org.leodreamer.sftcore.common.block;

import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Formation can reorient the front panel without breaking the casing's connected sides. */
public class CasingPanelBlock extends Block implements IStructureChangeIgnored {

    private final Supplier<? extends Block> casing;

    public CasingPanelBlock(Properties properties, Supplier<? extends Block> casing) {
        super(properties);
        this.casing = casing;
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState getAppearance(
        BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
        @Nullable BlockState queryState, @Nullable BlockPos queryPos
    ) {
        return side == state.getValue(HORIZONTAL_FACING) ? state : casing.get().defaultBlockState();
    }
}
