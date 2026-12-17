package org.leodreamer.sftcore.mixin.xaero;

import org.leodreamer.sftcore.integration.xaero.XaeroHudCache;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import xaero.map.world.MapDimension;
import xaero.map.world.MapWorld;

@Pseudo
@Mixin(value = MapWorld.class, remap = false)
public abstract class MapWorldMixin {

    @WrapMethod(method = "getDimension")
    private MapDimension sftcore$reuseDimension(ResourceKey<Level> dimId, Operation<MapDimension> original) {
        if (XaeroHudCache.get(this) instanceof MapDimension dimension && dimension.getDimId() == dimId) {
            return dimension;
        }
        var result = original.call(dimId);
        XaeroHudCache.put(this, result);
        return result;
    }
}
