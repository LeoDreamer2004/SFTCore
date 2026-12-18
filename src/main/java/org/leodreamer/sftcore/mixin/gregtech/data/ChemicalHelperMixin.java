package org.leodreamer.sftcore.mixin.gregtech.data;

import org.leodreamer.sftcore.integration.gregtech.FluidMaterialLookupCache;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ChemicalHelper.class, remap = false)
public class ChemicalHelperMixin {

    // Let GTM populate its own cache on misses, including tag, material and table fallbacks.
    @Inject(
        method = "getItem(Lcom/gregtechceu/gtceu/api/data/chemical/material/stack/MaterialEntry;)Lnet/minecraft/world/item/Item;",
        at = @At("HEAD"), cancellable = true
    )
    private static void sftcore$firstItem(MaterialEntry materialEntry, CallbackInfoReturnable<Item> cir) {
        var items = ItemMaterialData.MATERIAL_ENTRY_ITEM_MAP.get(materialEntry);
        if (items != null) {
            cir.setReturnValue(items.isEmpty() ? null : items.getFirst().get().asItem());
        }
    }

    @Inject(
        method = "get(Lcom/gregtechceu/gtceu/api/data/chemical/material/stack/MaterialEntry;I)Lnet/minecraft/world/item/ItemStack;",
        at = @At("HEAD"), cancellable = true
    )
    private static void sftcore$firstStack(
        MaterialEntry materialEntry, int size, CallbackInfoReturnable<ItemStack> cir
    ) {
        var items = ItemMaterialData.MATERIAL_ENTRY_ITEM_MAP.get(materialEntry);
        if (items == null) {
            return;
        }
        if (items.isEmpty()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        var stack = items.getFirst().get().asItem().getDefaultInstance();
        stack.setCount(size);
        cir.setReturnValue(stack);
    }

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
