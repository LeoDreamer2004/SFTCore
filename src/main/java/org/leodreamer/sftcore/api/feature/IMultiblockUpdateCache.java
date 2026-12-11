package org.leodreamer.sftcore.api.feature;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IMultiblockUpdateCache {

    boolean sftcore$beginStructureCheck(BlockPos controllerPos, long version);
}
