package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.client.resource.ResourceReloadCache;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.resources.IoSupplier;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.io.InputStream;
import java.util.Set;

@Mixin({ FilePackResources.class, PathPackResources.class })
public class StaticPackResourcesMixin {

    @Unique
    private final ResourceReloadCache.Pack sftcore$cache = new ResourceReloadCache.Pack();

    @WrapMethod(
        method = "getResource(Lnet/minecraft/server/packs/PackType;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/server/packs/resources/IoSupplier;"
    )
    private @Nullable IoSupplier<InputStream> sftcore$cacheResource(
        PackType type, ResourceLocation id, Operation<IoSupplier<InputStream>> original
    ) {
        return sftcore$cache.resource(type, id, () -> original.call(type, id));
    }

    @WrapMethod(method = "listResources")
    private void sftcore$cacheListedResources(
        PackType type, String namespace, String path, PackResources.ResourceOutput output, Operation<Void> original
    ) {
        original.call(type, namespace, path, sftcore$cache.output(type, output));
    }

    @WrapMethod(method = "getNamespaces")
    private Set<String> sftcore$cacheNamespaces(PackType type, Operation<Set<String>> original) {
        return sftcore$cache.namespaces(type, () -> original.call(type));
    }
}
