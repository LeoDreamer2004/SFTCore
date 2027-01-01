package org.leodreamer.sftcore.common.optics;

import org.leodreamer.sftcore.api.optics.OpticalFlux;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Transient server state. Fibers share the same immutable path until the next optical device. */
public record OpticalBeam(OpticalFlux light, int remaining, Direction direction, Set<BlockPos> visited) {

    public static OpticalBeam source(OpticalFlux light, BlockPos source, Direction direction) {
        return new OpticalBeam(light, light.band().maxRange(), direction, Set.of(source.immutable()));
    }

    public @Nullable OpticalBeam advance() {
        return remaining == 0 ? null : new OpticalBeam(light, remaining - 1, direction, visited);
    }

    public @Nullable OpticalBeam relay(BlockPos station, Direction exit, int amount) {
        if (amount <= 0 || amount > light.flux()) {
            return null;
        }
        return forward(station, exit, light.withFlux(amount), remaining);
    }

    /** Restore the output band's range without clearing the path used for loop detection. */
    public @Nullable OpticalBeam reemit(BlockPos station, Direction exit, OpticalFlux result) {
        return forward(station, exit, result, result.band().maxRange());
    }

    private @Nullable OpticalBeam forward(BlockPos station, Direction exit, OpticalFlux result, int range) {
        if (visited.contains(station)) {
            return null;
        }
        return new OpticalBeam(result, range, exit, union(visited, Set.of(station.immutable())));
    }

    public @Nullable OpticalBeam merge(OpticalBeam second) {
        if (light.band() != second.light.band()) {
            return null;
        }
        int total = (int) Math.min(Integer.MAX_VALUE, (long) light.flux() + second.light.flux());
        return new OpticalBeam(
            light.withFlux(total), Math.min(remaining, second.remaining), direction, union(visited, second.visited)
        );
    }

    private static Set<BlockPos> union(Set<BlockPos> first, Set<BlockPos> second) {
        var result = new HashSet<>(first);
        result.addAll(second);
        return Set.copyOf(result);
    }
}
