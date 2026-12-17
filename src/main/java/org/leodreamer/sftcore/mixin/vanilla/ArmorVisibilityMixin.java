package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.event.ArmorVisibility;

import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({ HumanoidArmorLayer.class, CustomHeadLayer.class, ElytraLayer.class })
public abstract class ArmorVisibilityMixin {

    @WrapOperation(
        // Only the humanoid layer delegates the slot lookup to renderArmorPiece.
        method = "/^render(ArmorPiece)?$/",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private ItemStack sftcore$visibleEquipment(LivingEntity entity, EquipmentSlot slot, Operation<ItemStack> original) {
        if (entity instanceof Player player && ArmorVisibility.isHidden(player, slot)) {
            return ItemStack.EMPTY;
        }
        return original.call(entity, slot);
    }
}
