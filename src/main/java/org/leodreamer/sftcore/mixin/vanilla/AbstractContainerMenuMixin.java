package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.integration.vanilla.SlotSnapshot;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Supplier;

// Wrap the vanilla comparison inside GeckoLib's additional animation ID checks.
@Mixin(value = AbstractContainerMenu.class, priority = 900)
public abstract class AbstractContainerMenuMixin {

    @Redirect(
        method = "broadcastChanges",
        at = @At(
            value = "INVOKE",
            target = "Lcom/google/common/base/Suppliers;memoize(Lcom/google/common/base/Supplier;)Lcom/google/common/base/Supplier;",
            remap = false
        )
    )
    private com.google.common.base.Supplier<ItemStack> sftcore$slotSnapshot(
        com.google.common.base.Supplier<ItemStack> copy
    ) {
        return new SlotSnapshot(copy);
    }

    @WrapOperation(
        method = "triggerSlotListeners",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private boolean sftcore$rememberSlotMatch(
        ItemStack previous, ItemStack stack, Operation<Boolean> original,
        int index, ItemStack current, Supplier<ItemStack> copy
    ) {
        boolean matches = original.call(previous, stack);
        if (matches && copy instanceof SlotSnapshot slot) {
            slot.recordMatch(previous, stack);
        }
        return matches;
    }

    @WrapOperation(
        method = "synchronizeSlotToRemote",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private boolean sftcore$reuseSlotMatch(
        ItemStack previous, ItemStack stack, Operation<Boolean> original,
        int index, ItemStack current, Supplier<ItemStack> copy
    ) {
        return (copy instanceof SlotSnapshot slot && slot.alreadyMatched(previous, stack)) ||
            original.call(previous, stack);
    }
}
