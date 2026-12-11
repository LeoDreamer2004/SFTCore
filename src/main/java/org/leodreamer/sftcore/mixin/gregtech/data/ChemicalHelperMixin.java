package org.leodreamer.sftcore.mixin.gregtech.data;

import org.leodreamer.sftcore.integration.gregtech.FluidMaterialLookupCache;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.material.Fluid;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ChemicalHelper.class, remap = false)
public class ChemicalHelperMixin {

    @WrapMethod(method = "getMaterial")
    private static @Nullable Material sftcore$rememberEmptyFluidLookup(Fluid fluid, Operation<Material> original) {
        long generation = FluidMaterialLookupCache.generation();
        if (ItemMaterialData.FLUID_MATERIAL.isEmpty() && FluidMaterialLookupCache.isKnownEmpty(generation)) {
            return null;
        }

        var material = original.call(fluid);
        // An empty completed lookup is not an uninitialized lookup. Tags may not be bound yet.
        if (ItemMaterialData.FLUID_MATERIAL.isEmpty()) {
            FluidMaterialLookupCache.recordEmpty(generation);
        }
        return material;
    }
}
