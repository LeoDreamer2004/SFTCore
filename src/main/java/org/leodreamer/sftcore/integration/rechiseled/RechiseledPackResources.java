package org.leodreamer.sftcore.integration.rechiseled;

import org.leodreamer.sftcore.integration.IntegrateMods;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.resources.IoSupplier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import javax.annotation.ParametersAreNonnullByDefault;

/** Only replaces Rechiseled's own built-in pack when stairs and slabs are disabled. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class RechiseledPackResources extends PathPackResources {

    public RechiseledPackResources(PackLocationInfo location, Path root) {
        super(location, root);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, ResourceLocation id) {
        var source = super.getResource(type, id);
        return source == null ? null : filter(type, id, source);
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        super.listResources(type, namespace, path, (id, source) -> {
            var filtered = filter(type, id, source);
            if (filtered != null) {
                output.accept(id, filtered);
            }
        });
    }

    private static @Nullable IoSupplier<InputStream> filter(
        PackType type, ResourceLocation id, IoSupplier<InputStream> source
    ) {
        String path = id.getPath();
        if (!path.endsWith(".json")) {
            return source;
        }
        if (type == PackType.CLIENT_RESOURCES) {
            // Skip model files before the reload workers schedule their JSON parsing tasks.
            if (
                (path.startsWith("models/") || path.startsWith("blockstates/")) &&
                    (isShapePath(path) || "models/block/stairs_top.json".equals(path))
            ) {
                return null;
            }
            return source;
        }
        if (
            isShapePath(path) && (path.startsWith("recipe/") || path.startsWith("advancement/") ||
                path.startsWith("loot_table/"))
        ) {
            return null;
        }
        // Rechiseled contributes tags and data maps to the minecraft and neoforge namespaces as well.
        if (
            !path.startsWith("tags/") && !path.startsWith("chiseling_recipes/") &&
                !path.startsWith("data_maps/block/") && !path.startsWith("vs_mass/")
        ) {
            return source;
        }
        return () -> {
            try (var reader = new InputStreamReader(source.get(), StandardCharsets.UTF_8)) {
                var json = JsonParser.parseReader(reader);
                removeShapes(path, json);
                return new ByteArrayInputStream(json.toString().getBytes(StandardCharsets.UTF_8));
            }
        };
    }

    private static void removeShapes(String path, JsonElement json) {
        if (path.startsWith("chiseling_recipes/")) {
            for (var entry : json.getAsJsonObject().getAsJsonArray("entries")) {
                if (entry.isJsonObject()) {
                    removeVariant(entry.getAsJsonObject(), "stairs");
                    removeVariant(entry.getAsJsonObject(), "connecting_stairs");
                    removeVariant(entry.getAsJsonObject(), "slab");
                    removeVariant(entry.getAsJsonObject(), "connecting_slab");
                }
            }
        } else if (path.startsWith("tags/")) {
            json.getAsJsonObject().getAsJsonArray("values").asList()
                .removeIf(value -> isShape(value.isJsonObject() ? value.getAsJsonObject().get("id") : value));
        } else if (path.startsWith("data_maps/")) {
            json.getAsJsonObject().getAsJsonObject("values").keySet().removeIf(RechiseledPackResources::isShapeId);
        } else if (path.startsWith("vs_mass/")) {
            json.getAsJsonArray().asList().removeIf(entry -> isShape(entry.getAsJsonObject().get("block")));
        }
    }

    private static void removeVariant(JsonObject entry, String key) {
        if (isShape(entry.get(key))) {
            entry.remove(key);
            entry.remove(key + "_worth");
        }
    }

    public static boolean isShape(@Nullable JsonElement element) {
        return element != null && element.isJsonPrimitive() && isShapeId(element.getAsString());
    }

    private static boolean isShapePath(String path) {
        return path.contains("_stairs") || path.contains("_slab");
    }

    private static boolean isShapeId(String id) {
        return id.startsWith(IntegrateMods.RECHISELED + ":") &&
            (id.endsWith("_stairs") || id.endsWith("_stairs_connecting") ||
                id.endsWith("_slab") || id.endsWith("_slab_connecting"));
    }
}
