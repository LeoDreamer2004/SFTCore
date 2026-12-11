package org.leodreamer.sftcore.mixin.fusion;

import org.leodreamer.sftcore.client.model.FusionModelCache;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.supermartijn642.fusion.model.FusionBlockModelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Function;

@Pseudo
@Mixin(value = FusionBlockModelData.class, remap = false)
public abstract class FusionBlockModelDataMixin {

    @Shadow
    @Final
    private ResourceLocation identifier;

    @WrapMethod(method = "bake")
    private BakedModel sftcore$scopeConversions(
        ModelBaker modelBaker, Function<Material, TextureAtlasSprite> textureGetter, ModelState modelState,
        Operation<BakedModel> original
    ) {
        return FusionModelCache.duringModel(identifier, () -> original.call(modelBaker, textureGetter, modelState));
    }
}
