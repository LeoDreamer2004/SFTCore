package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.common.block.AirlockBlock;

import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;

/** A workshop is the enclosed component of the pattern's wildcard cells, not its bounding box. */
final class HabitatVolume {

    private static final Direction[] SIDES = Direction.values();

    final LongSet cells = new LongOpenHashSet();
    private final EnumMap<Direction, Airlock> airlocks = new EnumMap<>(Direction.class);

    private static final class Airlock {

        private final LongArrayList inner = new LongArrayList();
        private final LongArrayList outer = new LongArrayList();
    }

    private HabitatVolume() {}

    static @Nullable HabitatVolume from(PatternState pattern) {
        var volume = new HabitatVolume();
        var shell = pattern.getCache();
        if (shell.isEmpty() || !volume.fill(shell.keySet())) {
            return null;
        }
        for (var entry : shell.long2ObjectEntrySet()) {
            var state = entry.getValue().getBlockState();
            if (state.getBlock() instanceof AirlockBlock) {
                var face = state.getValue(BlockStateProperties.FACING);
                var airlock = volume.airlocks.computeIfAbsent(face, key -> new Airlock());
                long pos = entry.getLongKey();
                (volume.touchesWorkshop(pos) ? airlock.inner : airlock.outer).add(pos);
            }
        }
        return volume.airlocks.isEmpty() ? null : volume;
    }

    // GT excludes any() but includes air(): the buffer between the doors stays outside the workshop.
    private boolean fill(LongSet shell) {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (long pos : shell) {
            minX = Math.min(minX, BlockPos.getX(pos));
            minY = Math.min(minY, BlockPos.getY(pos));
            minZ = Math.min(minZ, BlockPos.getZ(pos));
            maxX = Math.max(maxX, BlockPos.getX(pos));
            maxY = Math.max(maxY, BlockPos.getY(pos));
            maxZ = Math.max(maxZ, BlockPos.getZ(pos));
        }
        long seed = BlockPos.asLong((minX + maxX) >> 1, (minY + maxY) >> 1, (minZ + maxZ) >> 1);
        if (shell.contains(seed)) {
            return false;
        }
        var queue = new LongArrayFIFOQueue();
        queue.enqueue(seed);
        cells.add(seed);
        while (!queue.isEmpty()) {
            long pos = queue.dequeueLong();
            for (var side : SIDES) {
                long next = BlockPos.offset(pos, side);
                if (shell.contains(next) || !cells.add(next)) {
                    continue;
                }
                // Reaching the outside of the enclosing box means a missing wall. The blueprint,
                // not a hardcoded workshop size, determines how much room can be pressurized.
                int x = BlockPos.getX(next);
                int y = BlockPos.getY(next);
                int z = BlockPos.getZ(next);
                if (x <= minX || x >= maxX || y <= minY || y >= maxY || z <= minZ || z >= maxZ) {
                    return false;
                }
                queue.enqueue(next);
            }
        }
        return true;
    }

    private boolean touchesWorkshop(long pos) {
        for (var side : SIDES) {
            if (cells.contains(BlockPos.offset(pos, side))) {
                return true;
            }
        }
        return false;
    }

    boolean sealed(PatternState pattern) {
        // The inner door at one end and the outer door at the opposite end can be open safely.
        for (var lock : airlocks.values()) {
            if (
                lock.inner.isEmpty() || lock.inner.size() != lock.outer.size() ||
                    hasGap(pattern, lock.inner) && hasGap(pattern, lock.outer)
            ) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasGap(PatternState pattern, LongArrayList door) {
        for (long pos : door) {
            var state = pattern.getCache().getOrDefault(pos, BlockInfo.EMPTY).getBlockState();
            if (!(state.getBlock() instanceof AirlockBlock) || state.getValue(BlockStateProperties.OPEN)) {
                return true;
            }
        }
        return false;
    }
}
