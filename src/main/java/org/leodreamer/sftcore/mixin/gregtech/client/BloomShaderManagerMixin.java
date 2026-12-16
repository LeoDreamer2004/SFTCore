package org.leodreamer.sftcore.mixin.gregtech.client;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.client.renderer.UnrealBloomChain;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.client.bloom.BloomShaderManager;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.IOException;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = BloomShaderManager.class, remap = false)
public abstract class BloomShaderManagerMixin {

    @WrapOperation(
        method = "initPostShaders", at = @At(value = "NEW", target = "net/minecraft/client/renderer/PostChain")
    )
    private static PostChain sftcore$createBloomChain(
        TextureManager textureManager, ResourceProvider resourceProvider, RenderTarget screenTarget,
        ResourceLocation resourceLocation, Operation<PostChain> original
    ) {
        if (GTCEu.id("shaders/post/bloom_unreal.json").equals(resourceLocation)) {
            try {
                return new UnrealBloomChain(textureManager, resourceProvider, screenTarget);
            } catch (IOException | RuntimeException e) {
                SFTCore.LOGGER.warn("Could not load optimized bloom, using GTM's original shader chain", e);
            }
        }
        return original.call(textureManager, resourceProvider, screenTarget, resourceLocation);
    }
}
