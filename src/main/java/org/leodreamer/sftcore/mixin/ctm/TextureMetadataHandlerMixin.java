package org.leodreamer.sftcore.mixin.ctm;

import org.leodreamer.sftcore.client.model.DependencyPredicateCache;
import org.leodreamer.sftcore.mixin.vanilla.ModelBakeryInvoker;

import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

import com.google.common.collect.Multimap;
import com.google.gson.JsonParseException;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.chisel.ctm.client.util.ResourceUtil;
import team.chisel.ctm.client.util.TextureMetadataHandler;

import java.io.IOException;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Pseudo
@Mixin(value = TextureMetadataHandler.class, remap = false)
public abstract class TextureMetadataHandlerMixin {

    @Unique
    private static final String SFTCORE_MODIFY_BAKING_RESULT = "onModelBake(Lnet/neoforged/neoforge/client/event/ModelEvent$ModifyBakingResult;)V";

    @Unique
    private static final ThreadLocal<DependencyPredicateCache<ResourceLocation, UnbakedModel>> SFTCORE_DEPENDENCIES = new ThreadLocal<>();

    @Shadow
    @Final
    private Multimap<ResourceLocation, Material> scrapedTextures;

    @WrapMethod(method = SFTCORE_MODIFY_BAKING_RESULT)
    private void sftcore$scopeDependencies(ModelEvent.ModifyBakingResult event, Operation<Void> original) {
        var previous = SFTCORE_DEPENDENCIES.get();
        var bakery = (ModelBakeryInvoker) event.getModelBakery();
        var malformed = new HashSet<ResourceLocation>();
        SFTCORE_DEPENDENCIES.set(
            new DependencyPredicateCache<>(
                bakery::sftcore$getModel, UnbakedModel::getDependencies,
                id -> sftcore$hasConnectedTexture(id, malformed)
            )
        );
        try {
            original.call(event);
        } finally {
            if (previous == null) {
                SFTCORE_DEPENDENCIES.remove();
            } else {
                SFTCORE_DEPENDENCIES.set(previous);
            }
        }
    }

    @Unique
    private boolean sftcore$hasConnectedTexture(ResourceLocation id, Set<ResourceLocation> malformed) {
        // Resolving metadata can add more textures to the multimap during this scan.
        for (var material : List.copyOf(scrapedTextures.get(id))) {
            var texture = ResourceUtil.spriteToAbsolute(material.texture());
            if (malformed.contains(texture)) {
                continue;
            }
            try {
                if (ResourceUtil.getMetadata(texture).isPresent()) {
                    return true;
                }
            } catch (IOException exception) {
                // CTM does not cache parse failures. Allow transient IO errors to be retried.
                if (exception.getCause() instanceof JsonParseException) {
                    malformed.add(texture);
                }
            }
        }
        return false;
    }

    @ModifyExpressionValue(
        method = SFTCORE_MODIFY_BAKING_RESULT,
        at = @At(
            value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/objects/Object2BooleanMap;getOrDefault(Ljava/lang/Object;Z)Z"
        )
    )
    private boolean sftcore$checkDependencies(
        boolean wrapped, @Local(name = "rootModel") UnbakedModel rootModel,
        @Local(name = "dependencies") Deque<ResourceLocation> dependencies
    ) {
        var cache = SFTCORE_DEPENDENCIES.get();
        if (wrapped || cache == null || dependencies.size() != 1) {
            return wrapped;
        }
        // CTM has just queued this variant's root. Consume it only after a successful
        // traversal so CTM retains its own wrapping, bookkeeping and error handling.
        try {
            boolean match = cache.test(dependencies.getFirst(), rootModel);
            dependencies.clear();
            return match;
        } catch (RuntimeException exception) {
            cache.invalidate();
            return false;
        }
    }

    @Inject(method = "textureScraped", at = @At("RETURN"))
    private void sftcore$invalidateDependencies(ResourceLocation modelLocation, Material material, CallbackInfo ci) {
        var cache = SFTCORE_DEPENDENCIES.get();
        if (cache != null) {
            cache.invalidate();
        }
    }
}
