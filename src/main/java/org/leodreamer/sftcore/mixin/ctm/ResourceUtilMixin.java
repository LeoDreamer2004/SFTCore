package org.leodreamer.sftcore.mixin.ctm;

import org.leodreamer.sftcore.client.model.ModelTextureCache;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import team.chisel.ctm.client.util.ResourceUtil;

import java.io.FileNotFoundException;

@Pseudo
@Mixin(value = ResourceUtil.class, remap = false)
public abstract class ResourceUtilMixin {

    @WrapOperation(
        method = "getMetadata(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
        at = @At(
            value = "INVOKE",
            target = "Lteam/chisel/ctm/client/util/ResourceUtil;getResource(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/server/packs/resources/Resource;"
        )
    )
    private static Resource sftcore$findTexture(ResourceLocation res, Operation<Resource> original)
        throws FileNotFoundException {
        var cache = ModelTextureCache.current();
        return cache == null ? original.call(res) : cache.getResourceOrThrow(res);
    }
}
