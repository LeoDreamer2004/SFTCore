package org.leodreamer.sftcore.client.model;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ModelTextureCache implements ResourceProvider {

    private static final ThreadLocal<ModelTextureCache> CURRENT = new ThreadLocal<>();

    private final ResourceProvider source;
    private final Map<ResourceLocation, Optional<Resource>> textures = new HashMap<>();

    private ModelTextureCache(ResourceProvider source) {
        this.source = source;
    }

    public static void duringModelEvents(ResourceProvider source, Runnable dispatch) {
        var previous = CURRENT.get();
        CURRENT.set(new ModelTextureCache(source));
        try {
            dispatch.run();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static @Nullable ModelTextureCache current() {
        return CURRENT.get();
    }

    @Override
    public Optional<Resource> getResource(ResourceLocation id) {
        // Resource lazily retains the raw metadata. CTM and GT still decode their own sections.
        return textures.computeIfAbsent(id, source::getResource);
    }
}
