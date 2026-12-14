package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.client.resource.TitlePanorama;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.io.IOException;
import java.io.InputStream;

@Mixin(targets = "net.minecraft.client.renderer.texture.SimpleTexture$TextureImage")
public abstract class PanoramaTextureMixin {

    @WrapOperation(
        method = "load",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/NativeImage;read(Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage;"
        )
    )
    private static NativeImage sftcore$loadPanorama(
        InputStream input, Operation<NativeImage> original, @Local(argsOnly = true) ResourceManager manager,
        @Local(argsOnly = true) ResourceLocation location, @Local Resource resource
    ) {
        // A resource pack overriding the original PNG always takes precedence.
        if (resource.source() instanceof VanillaPackResources) {
            var jpeg = TitlePanorama.texture(location);
            if (jpeg != null) {
                try (var stream = manager.open(jpeg)) {
                    return sftcore$decodeJpeg(stream);
                } catch (IOException e) {
                    SFTCore.LOGGER.warn("Failed to load panorama {}, using vanilla texture", jpeg, e);
                }
            }
        }
        return original.call(input);
    }

    @Unique
    private static NativeImage sftcore$decodeJpeg(InputStream stream) throws IOException {
        var data = TextureUtil.readResource(stream);
        try (var stack = MemoryStack.stackPush()) {
            var width = stack.mallocInt(1);
            var height = stack.mallocInt(1);
            var format = NativeImage.Format.RGBA;
            var pixels = STBImage
                .stbi_load_from_memory(data.flip(), width, height, stack.mallocInt(1), format.components());
            if (pixels == null) {
                throw new IOException(STBImage.stbi_failure_reason());
            }
            // NativeImage takes ownership of the STB allocation.
            return NativeImageInvoker
                .sftcore$create(format, width.get(0), height.get(0), true, MemoryUtil.memAddress(pixels));
        } finally {
            MemoryUtil.memFree(data);
        }
    }
}
