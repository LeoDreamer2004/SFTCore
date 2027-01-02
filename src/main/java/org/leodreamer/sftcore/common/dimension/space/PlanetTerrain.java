package org.leodreamer.sftcore.common.dimension.space;

import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
interface PlanetTerrain {

    int LANDING_Y = 80;

    /** Fill every entry from Y = 0 to the returned top Y, inclusive. Empty columns return -1. */
    int fill(int x, int z, BlockState[] column);
}
