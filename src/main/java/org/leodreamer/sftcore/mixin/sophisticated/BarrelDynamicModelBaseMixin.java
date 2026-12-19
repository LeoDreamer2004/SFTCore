package org.leodreamer.sftcore.mixin.sophisticated;

import org.leodreamer.sftcore.client.model.BarrelPartCache;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.p3pp3rf1y.sophisticatedstorage.client.render.BarrelDynamicModelBase;
import net.p3pp3rf1y.sophisticatedstorage.client.render.BarrelDynamicModelBase.BarrelModelPartDefinition;
import net.p3pp3rf1y.sophisticatedstorage.client.render.BarrelModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Map;
import java.util.function.Function;

@Pseudo
@Mixin(value = BarrelDynamicModelBase.class, remap = false)
public abstract class BarrelDynamicModelBaseMixin {

    @WrapMethod(method = "bakeWoodModelParts")
    private Map<String, Map<BarrelModelPart, BakedModel>> sftcore$reuseParts(
        ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelTransform,
        Map<String, Map<BarrelModelPart, BarrelModelPartDefinition>> definitions,
        Operation<Map<String, Map<BarrelModelPart, BakedModel>>> original
    ) {
        return BarrelPartCache
            .bake(modelTransform, definitions, parts -> original.call(baker, spriteGetter, modelTransform, parts));
    }
}
