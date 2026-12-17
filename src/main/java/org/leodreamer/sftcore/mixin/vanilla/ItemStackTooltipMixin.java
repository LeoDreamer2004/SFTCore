package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.client.gui.ItemTooltipCache;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {

    @WrapMethod(method = "getTooltipLines")
    private List<Component> sftcore$buildTooltip(
        Item.TooltipContext tooltipContext, @Nullable Player player, TooltipFlag tooltipFlag,
        Operation<List<Component>> original
    ) {
        return ItemTooltipCache.duringTooltip(
            (ItemStack) (Object) this, player, () -> original.call(tooltipContext, player, tooltipFlag)
        );
    }

    // Only the modifier list is shared. Slot filtering and enchantments still run for each group.
    @WrapOperation(
        method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getAttributeModifiers()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"
        )
    )
    private ItemAttributeModifiers sftcore$reuseModifiers(ItemStack stack, Operation<ItemAttributeModifiers> original) {
        return ItemTooltipCache.modifiers(stack, () -> original.call(stack));
    }
}
