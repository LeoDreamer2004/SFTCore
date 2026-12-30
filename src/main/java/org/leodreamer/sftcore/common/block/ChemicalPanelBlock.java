package org.leodreamer.sftcore.common.block;

import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** Port and panel orientation is a visual result of formation, not a formation requirement. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ChemicalPanelBlock extends Block implements IStructureChangeIgnored {

    public ChemicalPanelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    public static final class Display extends ChemicalPanelBlock {

        public static final IntegerProperty PANEL = IntegerProperty.create("panel", 0, 10);

        public Display(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(PANEL, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(LIT, PANEL);
        }
    }
}
