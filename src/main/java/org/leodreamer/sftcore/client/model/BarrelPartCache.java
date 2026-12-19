package org.leodreamer.sftcore.client.model;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;

import com.google.common.collect.ImmutableMap;
import com.mojang.math.Transformation;
import net.p3pp3rf1y.sophisticatedstorage.client.render.BarrelDynamicModelBase.BarrelModelPartDefinition;
import net.p3pp3rf1y.sophisticatedstorage.client.render.BarrelModelPart;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class BarrelPartCache {

    private static final ThreadLocal<Map<Key, BakedModel>> CURRENT = new ThreadLocal<>();

    private BarrelPartCache() {}

    public static void duringBake(Runnable bake) {
        var previous = CURRENT.get();
        CURRENT.set(new HashMap<>());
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

    public static Map<String, Map<BarrelModelPart, BakedModel>> bake(
        ModelState state, Map<String, Map<BarrelModelPart, BarrelModelPartDefinition>> definitions,
        Function<Map<String, Map<BarrelModelPart, BarrelModelPartDefinition>>, Map<String, Map<BarrelModelPart, BakedModel>>> original
    ) {
        var cache = CURRENT.get();
        if (cache == null) {
            return original.apply(definitions);
        }
        var result = ImmutableMap.<String, Map<BarrelModelPart, BakedModel>>builder();
        definitions.forEach((wood, parts) -> {
            var models = ImmutableMap.<BarrelModelPart, BakedModel>builder();
            parts.forEach((part, definition) -> {
                var location = definition.modelLocation();
                if (location.isEmpty()) {
                    return;
                }
                var key = new Key(location.get(), part, definition.textures(), state.getRotation(), state.isUvLocked());
                var model = cache.get(key);
                if (model == null) {
                    // Let Storage resolve parents and populate its own baked cache only on a miss.
                    model = original.apply(Map.of(wood, Map.of(part, definition))).get(wood).get(part);
                    if (model == null) {
                        return;
                    }
                    cache.put(key.snapshot(), model);
                }
                models.put(part, model);
            });
            result.put(wood, models.build());
        });
        return result.build();
    }

    private record Key(
        ResourceLocation location, BarrelModelPart part, Map<String, Material> textures,
        Transformation rotation, boolean uvLocked
    ) {

        // Storage mutates the partitioned texture maps between calls. Only snapshot retained keys.
        private Key snapshot() {
            return new Key(location, part, Map.copyOf(textures), rotation, uvLocked);
        }
    }
}
