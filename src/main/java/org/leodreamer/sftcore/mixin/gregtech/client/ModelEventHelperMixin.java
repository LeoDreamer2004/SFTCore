package org.leodreamer.sftcore.mixin.gregtech.client;

import org.leodreamer.sftcore.client.model.CtmModelReplacer;

import com.gregtechceu.gtceu.client.util.AssetEventListener;
import com.gregtechceu.gtceu.client.util.ModelEventHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ModelEventHelper.class, remap = false)
public abstract class ModelEventHelperMixin {

    @Shadow
    @Final
    private static Multimap<ResourceLocation, Material> SCRAPED_TEXTURES;

    @Shadow
    @Final
    private static Object2BooleanMap<ModelResourceLocation> WRAPPED_MODELS;

    @ModifyArg(
        method = "initInternalAssetReloadListeners",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/client/util/ModelEventHelper;registerBakeEventListener(ZLcom/gregtechceu/gtceu/client/util/AssetEventListener$BakedModelReplacement;)V"
        ),
        index = 1
    )
    private static AssetEventListener.BakedModelReplacement sftcore$cacheCtmDependencies(
        AssetEventListener.BakedModelReplacement listener
    ) {
        return new CtmModelReplacer(listener, WRAPPED_MODELS);
    }

    @WrapMethod(method = "onModifyBakingResult")
    private static void sftcore$scopeDependencies(ModelEvent.ModifyBakingResult event, Operation<Void> original) {
        CtmModelReplacer.duringBake(event.getModelBakery(), SCRAPED_TEXTURES, () -> original.call(event));
    }

    @Inject(method = "markTextureUsedForModel", at = @At("TAIL"))
    private static void sftcore$invalidateDependencies(
        ResourceLocation modelLocation, Material material, CallbackInfo ci
    ) {
        CtmModelReplacer.invalidate();
    }
}
