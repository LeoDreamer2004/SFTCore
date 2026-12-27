package org.leodreamer.sftcore.api.feature;

import net.minecraft.core.BlockPos;

public interface IMultiblockUpdateCache {

    boolean sftcore$beginStructureCheck(BlockPos controllerPos, long version);
}
