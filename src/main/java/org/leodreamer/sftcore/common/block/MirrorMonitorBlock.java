package org.leodreamer.sftcore.common.block;

import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import org.jetbrains.annotations.Nullable;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Each monitor is one fifth of the display above the fusion controller. */
public final class MirrorMonitorBlock extends Block implements IStructureChangeIgnored {

    public static final IntegerProperty PANEL = IntegerProperty.create("panel", 0, 4);
    public static final IntegerProperty TIER = IntegerProperty.create("tier", 0, 3);

    public MirrorMonitorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PANEL, 2).setValue(TIER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING, PANEL, TIER);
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
        // GTM compares appearance states for CTM. Only the display face depends on the panel index and tier.
        var facing = state.getValue(HORIZONTAL_FACING);
        return side == facing ? state : defaultBlockState().setValue(HORIZONTAL_FACING, facing);
    }
}
