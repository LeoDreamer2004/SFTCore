package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.client.model.FusionModelCache;

import net.minecraft.client.resources.model.ModelBakery;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {

    @WrapMethod(method = "bakeModels")
    private void sftcore$scopeFusionCaches(ModelBakery.TextureGetter textures, Operation<Void> original) {
        // Discard all source-model references even when baking fails. Later dynamic
        // baking and every resource reload must start without cached conversions.
        FusionModelCache.duringBake(() -> original.call(textures));
    }
}
