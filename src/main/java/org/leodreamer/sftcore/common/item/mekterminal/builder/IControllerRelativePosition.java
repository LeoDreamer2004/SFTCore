package org.leodreamer.sftcore.common.item.mekterminal.builder;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildContext;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.RelativeBuildPos;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * For multiblocks whose build anchor is the clicked controller.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IControllerRelativePosition extends IMekMultiblockBuilder {

    /**
     * The controller block used both for click validation and GUI preview.
     */
    Block controllerBlock();

    /**
     * Controller builders always start from their controller.
     */
    @Override
    default Block clickAt() {
        return controllerBlock();
    }

    /**
     * Controller position inside the dimension-space structure.
     */
    RelativeBuildPos controllerInDimension(
        BuildContext ctx,
        MekTerminalData data,
        BuildDimensions dimensions
    );

    @Override
    default BlockPos origin(BuildContext ctx, MekTerminalData data, BuildDimensions dimensions) {
        return controllerInDimension(ctx, data, dimensions).minusTo(ctx.clicked());
    }
}
