package org.leodreamer.sftcore.mixin.xaero;

import net.minecraft.world.entity.Entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import xaero.hud.minimap.element.render.MinimapElementRenderInfo;
import xaero.hud.minimap.element.render.MinimapElementRenderLocation;
import xaero.hud.minimap.element.render.MinimapElementRenderer;
import xaero.hud.minimap.element.render.MinimapElementRendererHandler;

@Pseudo
@Mixin(value = MinimapElementRendererHandler.class, remap = false)
public abstract class MinimapElementRendererHandlerMixin {

    // Apply RadarRenderer's axis checks before interpolation, transforms and the pose stack push.
    @ModifyExpressionValue(
        method = "renderForRenderer", at = @At(
            value = "INVOKE",
            target = "Lxaero/hud/minimap/element/render/MinimapElementRenderProvider;setupContextAndGetNext(Lxaero/hud/minimap/element/render/MinimapElementRenderLocation;Ljava/lang/Object;)Ljava/lang/Object;"
        )
    )
    private Object sftcore$cullRadar(
        Object element, @Local(argsOnly = true) MinimapElementRenderer<?, ?> renderer,
        @Local(argsOnly = true) MinimapElementRenderInfo info
    ) {
        if (
            info.location != MinimapElementRenderLocation.IN_MINIMAP ||
                !(renderer instanceof RadarRendererAccessor radar) || !(element instanceof Entity entity)
        ) {
            return element;
        }
        double dx = entity.getX() - info.renderEntityPos.x;
        double dz = entity.getZ() - info.renderEntityPos.z;
        double limit = radar.sftcore$getMaxDistanceSquared();
        return dx * dx > limit || dz * dz > limit ? null : element;
    }
}
