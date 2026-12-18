package org.leodreamer.sftcore.mixin.sophisticated;

import org.leodreamer.sftcore.client.model.BackpackShapeCache;

import net.minecraft.world.phys.shapes.VoxelShape;

import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackShapeHelper.ShapeKey;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Map;
import java.util.function.Function;

@Pseudo
@Mixin(value = BackpackDynamicModel.BackpackBakedModel.class, remap = false)
public abstract class BackpackBakedModelMixin {

    @Shadow
    @Final
    private Map<?, VoxelShape> partShapes;

    // Keep the model's own cache populated and share only the work done on a miss.
    @ModifyArg(
        method = "getShape",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"
        ),
        index = 1
    )
    private Function<ShapeKey, VoxelShape> sftcore$shareShapes(Function<ShapeKey, VoxelShape> compose) {
        return BackpackShapeCache.share(partShapes, compose);
    }
}
