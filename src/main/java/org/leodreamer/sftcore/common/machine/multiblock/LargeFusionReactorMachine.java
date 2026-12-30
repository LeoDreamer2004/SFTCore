package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.machine.modular.ModularMultiblockMachine;
import org.leodreamer.sftcore.common.block.MirrorMonitorBlock;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.FUSION_MONITOR_PANEL;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class LargeFusionReactorMachine extends ModularMultiblockMachine {

    public LargeFusionReactorMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    protected void onModuleTierChanged(int tier) {
        if (!(getLevel() instanceof ServerLevel level)) {
            return;
        }
        var front = getFrontFacing();
        var center = getBlockPos().above();
        for (int i = 0; i < 5; i++) {
            var pos = center.relative(front.getCounterClockWise(), i - 2);
            var state = level.getBlockState(pos);
            if (state.is(FUSION_MONITOR_PANEL.get())) {
                var panel = state.setValue(HORIZONTAL_FACING, front)
                    .setValue(MirrorMonitorBlock.PANEL, i).setValue(MirrorMonitorBlock.TIER, tier);
                if (state != panel && level.setBlock(pos, panel, Block.UPDATE_CLIENTS)) {
                    // A purely visual change must not look like a rebuilt structure on the next recheck.
                    getDefaultPatternState().getCache().replace(pos.asLong(), BlockInfo.fromBlockState(panel));
                }
            }
        }
    }
}
