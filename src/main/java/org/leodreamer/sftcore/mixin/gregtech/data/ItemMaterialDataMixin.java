package org.leodreamer.sftcore.mixin.gregtech.data;

import org.leodreamer.sftcore.integration.gregtech.FluidMaterialLookupCache;

import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ItemMaterialData.class, remap = false)
public class ItemMaterialDataMixin {

    @Inject(method = "reinitializeMaterialData", at = @At("HEAD"))
    private static void sftcore$invalidateFluidLookup(CallbackInfo ci) {
        FluidMaterialLookupCache.invalidate();
    }
}
