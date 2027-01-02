package org.leodreamer.sftcore.common.dimension.space;

import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

public final class SpaceLanding {

    /** The station center and the two planetary landing sites share the same floor coordinates. */
    public static final BlockPos ANCHOR = new BlockPos(0, PlanetTerrain.LANDING_Y, 0);

    private SpaceLanding() {}

    @Nullable
    public static Vec3 find(ServerLevel level) {
        if (!SFTDimensions.isVacuum(level)) {
            return null;
        }
        for (var pos : BlockPos.withinManhattan(ANCHOR.above(), 4, 2, 4)) {
            var safe = safePosition(level, pos);
            if (safe != null) {
                return safe;
            }
        }
        // A station or outpost may now occupy the original landing site.
        for (var pos : BlockPos.withinManhattan(ANCHOR, 4, 0, 4)) {
            var surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
            if (surface.getY() > level.getMinBuildHeight()) {
                var safe = safePosition(level, surface);
                if (safe != null) {
                    return safe;
                }
            }
        }
        if (level.dimension() == SFTDimensions.LOW_EARTH_ORBIT && level.isEmptyBlock(ANCHOR)) {
            // Repair an entirely dismantled landing pad without clearing player builds.
            for (var pos : BlockPos.betweenClosed(ANCHOR.offset(-2, 0, -2), ANCHOR.offset(2, 0, 2))) {
                if (level.isEmptyBlock(pos)) {
                    int dx = Math.abs(pos.getX());
                    int dz = Math.abs(pos.getZ());
                    level.setBlockAndUpdate(
                        pos, OrbitPlatform.tile(Math.max(dx, dz), Math.min(dx, dz)).defaultBlockState()
                    );
                }
            }
            return safePosition(level, ANCHOR.above());
        }
        return null;
    }

    @Nullable
    public static Vec3 safePosition(ServerLevel level, BlockPos pos) {
        if (
            !level.getWorldBorder().isWithinBounds(pos) ||
                !level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.above()).isEmpty()
        ) {
            return null;
        }
        return DismountHelper.findSafeDismountLocation(EntityType.PLAYER, level, pos, true);
    }
}
