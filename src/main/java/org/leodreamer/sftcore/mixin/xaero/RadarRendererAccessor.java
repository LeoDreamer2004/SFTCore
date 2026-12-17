package org.leodreamer.sftcore.mixin.xaero;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import xaero.hud.minimap.radar.render.element.RadarRenderer;

@Pseudo
@Mixin(value = RadarRenderer.class, remap = false)
public interface RadarRendererAccessor {

    @Accessor("maxDistanceSquared")
    double sftcore$getMaxDistanceSquared();
}
