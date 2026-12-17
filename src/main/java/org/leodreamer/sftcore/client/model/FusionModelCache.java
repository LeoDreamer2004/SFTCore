package org.leodreamer.sftcore.client.model;

import org.leodreamer.sftcore.integration.IntegrateMods;

import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;

import com.supermartijn642.fusion.api.model.custom.ModelMaterial;
import com.supermartijn642.fusion.api.model.custom.geometry.ModelGeometry;
import com.supermartijn642.fusion.api.util.Either;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class FusionModelCache {

    private static final ThreadLocal<FusionModelCache> CURRENT = new ThreadLocal<>();

    private final Map<BlockModel, @Nullable ModelGeometry> geometries = new IdentityHashMap<>();
    private final Map<BlockModel, Map<String, Either<String, ModelMaterial>>> materials = new IdentityHashMap<>();
    private boolean active;

    private FusionModelCache() {}

    public static void duringBake(Runnable bake) {
        var previous = CURRENT.get();
        CURRENT.set(new FusionModelCache());
        try {
            bake.run();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static BakedModel duringModel(ResourceLocation id, Supplier<BakedModel> bake) {
        var cache = CURRENT.get();
        if (cache == null) {
            return bake.get();
        }
        boolean previous = cache.active;
        cache.active = IntegrateMods.RECHISELED.equals(id.getNamespace());
        try {
            return bake.get();
        } finally {
            cache.active = previous;
        }
    }

    public static @Nullable ModelGeometry geometry(BlockModel model, Supplier<@Nullable ModelGeometry> convert) {
        var cache = current(model);
        if (cache == null) {
            return convert.get();
        }
        var geometry = cache.geometries.get(model);
        if (geometry == null && !cache.geometries.containsKey(model)) {
            geometry = convert.get();
            // A null geometry means this template delegates to its parent.
            cache.geometries.put(model, geometry);
        }
        return geometry;
    }

    public static Map<String, Either<String, ModelMaterial>> materials(
        BlockModel model, Supplier<Map<String, Either<String, ModelMaterial>>> convert
    ) {
        var cache = current(model);
        if (cache == null || model.textureMap.isEmpty()) {
            return convert.get();
        }
        return cache.materials.computeIfAbsent(model, ignored -> convert.get());
    }

    @Nullable
    private static FusionModelCache current(BlockModel model) {
        var cache = CURRENT.get();
        // Only ordinary, resolved vanilla templates are immutable during this bake.
        // Custom geometry and BlockModel subclasses retain their original behavior.
        return cache != null && cache.active && model.getClass() == BlockModel.class &&
            model.customData.getCustomGeometry() == null ? cache : null;
    }
}
