package org.leodreamer.sftcore.mixin.fusion;

import org.leodreamer.sftcore.client.model.FusionModelCache;

import net.minecraft.client.renderer.block.model.BlockModel;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.supermartijn642.fusion.api.model.custom.ModelMaterial;
import com.supermartijn642.fusion.api.model.custom.geometry.ModelGeometry;
import com.supermartijn642.fusion.api.util.Either;
import com.supermartijn642.fusion.model.types.cuboid.CuboidModelType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Map;

@Pseudo
@Mixin(value = CuboidModelType.class, remap = false)
public abstract class CuboidModelTypeMixin {

    @WrapMethod(
        method = "getGeometry(Lnet/minecraft/client/renderer/block/model/BlockModel;)Lcom/supermartijn642/fusion/api/model/custom/geometry/ModelGeometry;"
    )
    private @Nullable ModelGeometry sftcore$cacheGeometry(
        BlockModel model, Operation<@Nullable ModelGeometry> original
    ) {
        return FusionModelCache.geometry(model, () -> original.call(model));
    }

    @WrapMethod(method = "getMaterials(Lnet/minecraft/client/renderer/block/model/BlockModel;)Ljava/util/Map;")
    private Map<String, Either<String, ModelMaterial>> sftcore$cacheMaterials(
        BlockModel data, Operation<Map<String, Either<String, ModelMaterial>>> original
    ) {
        return FusionModelCache.materials(data, () -> original.call(data));
    }
}
