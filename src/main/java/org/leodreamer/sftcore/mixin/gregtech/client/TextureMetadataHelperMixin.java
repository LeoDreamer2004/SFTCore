package org.leodreamer.sftcore.mixin.gregtech.client;

import com.gregtechceu.gtceu.client.util.TextureMetadataHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = TextureMetadataHelper.class, remap = false)
public class TextureMetadataHelperMixin {

    @Unique
    private static final Map<ResourceLocation, ResourceLocation> sftcore$absoluteTextures = new ConcurrentHashMap<>();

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
