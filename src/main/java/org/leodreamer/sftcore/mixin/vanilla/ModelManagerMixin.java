package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.client.model.ModelTextureCache;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.AtlasSet;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {

    @WrapOperation(
        method = "loadModels",
        at = @At(
            value = "INVOKE",
            target = "Lnet/neoforged/neoforge/client/ClientHooks;onModifyBakingResult(Ljava/util/Map;Ljava/util/Map;Lnet/minecraft/client/resources/model/ModelBakery;)V"
        )
    )
    private void sftcore$shareTextureMetadata(
        Map<ModelResourceLocation, BakedModel> models, Map<ResourceLocation, AtlasSet.StitchResult> atlases,
        ModelBakery bakery, Operation<Void> original
    ) {
        ModelTextureCache.duringModelEvents(
            Minecraft.getInstance().getResourceManager(), () -> original.call(models, atlases, bakery)
        );
    }
}
