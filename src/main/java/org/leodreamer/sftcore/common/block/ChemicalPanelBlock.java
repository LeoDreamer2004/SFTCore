package org.leodreamer.sftcore.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static org.leodreamer.sftcore.common.data.SFTBlocks.NAQUADAH_ALLOY_CASING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.THREE_PROOF_COMPUTER_CASING;

public final class ChemicalPanelBlock extends CasingPanelBlock {

    public ChemicalPanelBlock(Properties properties) {
        super(properties, NAQUADAH_ALLOY_CASING);
    }

    public static final class Display extends CasingPanelBlock {

        public static final int STRIP_START = 4;
        public static final int STRIP_WIDTH = 7;
        public static final IntegerProperty PANEL = IntegerProperty.create("panel", 0, STRIP_START + STRIP_WIDTH - 1);

        public Display(Properties properties) {
            super(properties, THREE_PROOF_COMPUTER_CASING);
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
    }
}
