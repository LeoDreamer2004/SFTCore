package org.leodreamer.sftcore.mixin.travelanchors;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;

import com.deos.travel_anchors.EventListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(value = EventListener.class, remap = false)
public class EventListenerMixin {

    @Redirect(
        method = "onRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"
        )
    )
    private static void sftcore$skipCooldown(ItemCooldowns cooldowns, Item item, int ticks) {
        // Disable the Travel Staff's short-teleport cooldown.
    }
}
