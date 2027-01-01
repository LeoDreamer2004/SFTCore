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
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static org.leodreamer.sftcore.common.data.SFTBlocks.THREE_PROOF_COMPUTER_CASING;

/** Port and panel orientation is a visual result of formation, not a formation requirement. */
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

        public static final int STRIP_START = 4;
        public static final int STRIP_WIDTH = 7;
        public static final IntegerProperty PANEL = IntegerProperty.create("panel", 0, STRIP_START + STRIP_WIDTH - 1);

        public Display(Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(PANEL, 0));
        }

        public static String textureSuffix(int panel, boolean lit) {
            return (lit ? "_" : "_idle_") + (panel == 0 ? "single" : panel - 1);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(LIT, PANEL);
        }

        @Override
        public BlockState getAppearance(
            BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
            @Nullable BlockState queryState, @Nullable BlockPos queryPos
        ) {
            // Only the screen face depends on the panel index and module status.
            return side == state.getValue(HORIZONTAL_FACING) ? state : THREE_PROOF_COMPUTER_CASING.getDefaultState();
        }
    }
}
