package org.leodreamer.sftcore.client.model;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackShapeHelper.ShapeKey;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Shares identical part geometry across backpack models for one client shape rebuild. */
public final class BackpackShapeCache {

    private static final ThreadLocal<BackpackShapeCache> CURRENT = new ThreadLocal<>();

    private final Map<Map<?, VoxelShape>, Map<ShapeKey, VoxelShape>> models = new IdentityHashMap<>();
    private final Map<Map<?, List<AABB>>, Map<ShapeKey, VoxelShape>> groups = new HashMap<>();

    private BackpackShapeCache() {}

    public static void duringRebuild(Runnable rebuild) {
        var previous = CURRENT.get();
        CURRENT.set(new BackpackShapeCache());
        try {
            rebuild.run();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static Function<ShapeKey, VoxelShape> share(
        Map<?, VoxelShape> parts, Function<ShapeKey, VoxelShape> compose
    ) {
        var cache = CURRENT.get();
        if (cache == null) {
            return compose;
        }
        var shapes = cache.models.computeIfAbsent(parts, cache::group);
        return key -> shapes.computeIfAbsent(key, compose);
    }

    private Map<ShapeKey, VoxelShape> group(Map<?, VoxelShape> parts) {
        // A resource pack can change the geometry of any part. Compare the full box lists
        // once per model, retaining the part keys so left and right cannot be exchanged.
        var geometry = new HashMap<Object, List<AABB>>();
        parts.forEach((part, shape) -> geometry.put(part, shape.toAabbs()));
        return groups.computeIfAbsent(geometry, ignored -> new HashMap<>());
    }
}
