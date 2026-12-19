package org.leodreamer.sftcore.mixin.gregtech.client;

import org.leodreamer.sftcore.client.model.ModelTextureCache;

import com.gregtechceu.gtceu.client.util.TextureMetadataHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = TextureMetadataHelper.class, remap = false)
public class TextureMetadataHelperMixin {

    @Unique
    private static final Map<ResourceLocation, ResourceLocation> sftcore$absoluteTextures = new ConcurrentHashMap<>();

    @WrapOperation(
        method = "lambda$getMetadata$0",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/packs/resources/ResourceManager;getResource(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;"
        )
    )
    private static Optional<Resource> sftcore$findTexture(
        ResourceManager manager, ResourceLocation id, Operation<Optional<Resource>> original
    ) {
        var cache = ModelTextureCache.current();
        return cache == null ? original.call(manager, id) : cache.getResource(id);
    }

    @WrapMethod(method = "spriteToAbsolute")
    private static ResourceLocation sftcore$cacheAbsoluteTexture(
        ResourceLocation sprite, Operation<ResourceLocation> original
    ) {
        return sftcore$absoluteTextures.computeIfAbsent(sprite, original::call);
    }

    @Inject(method = "invalidateCaches", at = @At("TAIL"))
    private static void sftcore$clearAbsoluteTextures(CallbackInfo ci) {
        sftcore$absoluteTextures.clear();
    }
}
