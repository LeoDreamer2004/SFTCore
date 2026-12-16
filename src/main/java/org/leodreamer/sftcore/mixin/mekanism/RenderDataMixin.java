package org.leodreamer.sftcore.mixin.mekanism;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mekanism.client.render.data.RenderData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderData.class, remap = false)
public abstract class RenderDataMixin {

    // RenderData.equals compares dimensions, with subclasses adding their material and valve data.
    // The world offset is applied by the pose stack and must not split equal local-space models.
    @ModifyExpressionValue(
        method = "hashCode", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;hashCode()I")
    )
    private int sftcore$ignorePosition(int positionHash) {
        return 1;
    }
}
