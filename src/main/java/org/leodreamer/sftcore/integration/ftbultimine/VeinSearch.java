package org.leodreamer.sftcore.integration.ftbultimine;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dev.ftb.mods.ftbultimine.api.shape.ShapeContext;
import dev.ftb.mods.ftbultimine.utils.EntityDistanceComparator;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Function;

public final class VeinSearch {

    private final ResourceKey<Level> dimension;
    private final long time;
    private final int limit;
    private final LongArrayList positions = new LongArrayList();
    private final List<BlockState> states = new ArrayList<>();
    private final IdentityHashMap<BlockState, Boolean> matches = new IdentityHashMap<>();
    @Getter
    private final List<BlockPos> blocks;

    public VeinSearch(ShapeContext context) {
        var level = context.player().serverLevel();
        dimension = level.dimension();
        time = level.getGameTime();
        limit = context.maxBlocks();
        var seen = new LongOpenHashSet();
        // Keep Ultimine's iteration order for ties when a tool breaks mid-vein.
        var selected = new HashSet<BlockPos>();
        var cursor = new BlockPos.MutableBlockPos();
        Function<BlockState, Boolean> matcher = state -> context.matcher().check(context.origState(), state);
        long origin = context.origPos().asLong();
        positions.add(origin);
        seen.add(origin);
        for (int i = 0; i < positions.size(); i++) {
            long pos = positions.getLong(i);
            var state = read(level, cursor.set(pos));
            states.add(state);
            if (state == null || !matches.computeIfAbsent(state, matcher)) {
                continue;
            }
            selected.add(cursor.immutable());
            if (selected.size() == limit) {
                break;
            }
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        long next = BlockPos.offset(pos, x, y, z);
                        if (seen.add(next)) {
                            positions.add(next);
                        }
                    }
                }
            }
        }
        blocks = new ArrayList<>(selected);
        blocks.sort(new EntityDistanceComparator(context.origPos()));
    }

    public boolean validFor(ShapeContext context) {
        var level = context.player().serverLevel();
        if (
            level.dimension() != dimension || context.origPos().asLong() != positions.getLong(0) ||
                limit != context.maxBlocks() || level.getGameTime() - time > 100
        ) {
            return false;
        }
        // Validate the frontier as well as selected blocks: a new bridge can join two veins.
        var cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i < states.size(); i++) {
            if (states.get(i) != read(level, cursor.set(positions.getLong(i)))) {
                return false;
            }
        }
        for (var entry : matches.entrySet()) {
            if (context.matcher().check(context.origState(), entry.getKey()) != entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private static BlockState read(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk == null ? null : chunk.getBlockState(pos);
    }
}
