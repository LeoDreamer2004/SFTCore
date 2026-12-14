package org.leodreamer.sftcore.common.item.mekterminal.builder;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildContext;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * A rectangular box with no controller.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface ISimpleRelativePosition extends IMekMultiblockBuilder {

    @Override
    default BlockPos origin(BuildContext ctx, MekTerminalData data, BuildDimensions dimensions) {
        // The origin is exactly at the clicked block
        return ctx.clicked();
    }
}
