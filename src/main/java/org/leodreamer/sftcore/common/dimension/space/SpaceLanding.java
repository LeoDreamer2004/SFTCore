package org.leodreamer.sftcore.common.dimension.space;

import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

public final class SpaceLanding {

    /** First-arrival floor shared by the three destinations. */
    public static final BlockPos ANCHOR = new BlockPos(0, PlanetTerrain.LANDING_Y, 0);

    private SpaceLanding() {}

    public static boolean isAnchorFloor(Level level, BlockPos pos) {
        if (Math.abs(pos.getX() - ANCHOR.getX()) > 4 || Math.abs(pos.getZ() - ANCHOR.getZ()) > 4) {
            return false;
        }
        return Math.abs(pos.getY() - ANCHOR.getY()) <= 3 ||
            level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).equals(pos.above());
    }

    /** The main cabin of both core blueprints is 7 × 3 × 7. Gravity always points down in world space. */
    public static @Nullable Vec3 insideCore(ServerLevel level, BlockPos baseCenter, Direction up) {
        var axis = up.getAxis();
        var center = baseCenter.relative(up, 2);
        var feet = center.below(axis.isVertical() ? 1 : 3);
        int radiusX = axis == Direction.Axis.X ? 1 : 3;
        int radiusZ = axis == Direction.Axis.Z ? 1 : 3;
        for (var pos : BlockPos.withinManhattan(feet, radiusX, 0, radiusZ)) {
            var safe = safePosition(level, pos);
            if (safe != null) {
                return safe;
            }
        }
        return null;
    }

    public static @Nullable Vec3 atAnchor(ServerLevel level) {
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
