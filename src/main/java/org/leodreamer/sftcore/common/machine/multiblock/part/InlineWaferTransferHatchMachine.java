package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;

import org.jetbrains.annotations.Nullable;

public final class InlineWaferTransferHatchMachine extends MultiblockPartMachine {

    public InlineWaferTransferHatchMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    /** Optional process bonus hook. A pair must connect two distinct, formed controllers. */
    public @Nullable InlineWaferTransferHatchMachine partner() {
        var level = getLevel();
        var face = getFrontFacing();
        var pos = getBlockPos().relative(face);
        if (
            level == null || !isFormed() || !level.isLoaded(pos) ||
                !(level.getBlockEntity(pos) instanceof InlineWaferTransferHatchMachine other) ||
                other.getFrontFacing() != face.getOpposite() || !other.isFormed()
        ) {
            return null;
        }
        return getControllers().stream().anyMatch(controller -> other.hasController(controller.getBlockPos())) ? null :
            other;
    }
}
