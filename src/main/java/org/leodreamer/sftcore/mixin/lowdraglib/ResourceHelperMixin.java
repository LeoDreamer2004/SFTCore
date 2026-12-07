package org.leodreamer.sftcore.mixin.lowdraglib;

import net.minecraft.resources.ResourceLocation;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.lowdragmc.lowdraglib.utils.ResourceHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ResourceHelper.class, remap = false)
public class ResourceHelperMixin {

    @Unique
    private static final Cache<ResourceLocation, Boolean> sftcore$classpathResources = CacheBuilder.newBuilder()
        .maximumSize(16_384).build();

    @WrapMethod(method = "isResourceExistRaw")
    private static boolean sftcore$cacheClasspathLookup(ResourceLocation resource, Operation<Boolean> original) {
        var cached = sftcore$classpathResources.getIfPresent(resource);
        if (cached != null) {
            return cached;
        }
        boolean exists = original.call(resource);
        sftcore$classpathResources.put(resource, exists);
        return exists;
    }
}
