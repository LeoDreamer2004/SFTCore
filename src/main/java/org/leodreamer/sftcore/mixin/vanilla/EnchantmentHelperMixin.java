package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.client.gui.ItemTooltipCache;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    // Each slot group visits the same effective enchantments, including levels added by NeoForge events.
    @WrapOperation(
        method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getAllEnchantments(Lnet/minecraft/core/HolderLookup$RegistryLookup;)Lnet/minecraft/world/item/enchantment/ItemEnchantments;"
        )
    )
    private static ItemEnchantments sftcore$reuseEnchantments(
        ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup, Operation<ItemEnchantments> original
    ) {
        return ItemTooltipCache.enchantments(stack, lookup, () -> original.call(stack, lookup));
    }
}
