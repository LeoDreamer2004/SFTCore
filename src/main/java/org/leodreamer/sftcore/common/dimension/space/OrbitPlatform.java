package org.leodreamer.sftcore.common.dimension.space;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

public final class OrbitPlatform {

    public static final int RADIUS = 6;

    private OrbitPlatform() {}

    static boolean intersects(ChunkPos chunk) {
        return chunk.getMinBlockX() <= RADIUS && chunk.getMaxBlockX() >= -RADIUS &&
            chunk.getMinBlockZ() <= RADIUS && chunk.getMaxBlockZ() >= -RADIUS;
    }

    static int fill(int x, int z, BlockState[] column) {
        var block = tile(x, z);
        if (block == Blocks.AIR) {
            return -1;
        }
        Arrays.fill(column, 0, PlanetTerrain.LANDING_Y, Blocks.AIR.defaultBlockState());
        column[PlanetTerrain.LANDING_Y] = block.defaultBlockState();
        return PlanetTerrain.LANDING_Y;
    }

    public static Block tile(int x, int z) {
        int outer = Math.max(Math.abs(x), Math.abs(z));
        int inner = Math.min(Math.abs(x), Math.abs(z));
        if (outer > RADIUS || outer + inner > 2 * RADIUS - 2) {
            return Blocks.AIR;
        }
        if (outer == RADIUS || outer + inner == 2 * RADIUS - 2) {
            return inner == 0 || inner == 4 ? Blocks.SEA_LANTERN : Blocks.GRAY_CONCRETE;
        }
        if (outer == RADIUS - 1) {
            return inner % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE;
        }
        if (outer == 0) {
            return Blocks.CYAN_CONCRETE;
        }
        if (outer == 2 || inner == 0) {
            return Blocks.WHITE_CONCRETE;
        }
        return Blocks.SMOOTH_STONE;
    }
}
