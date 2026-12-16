package org.leodreamer.sftcore.mixin.inventoryessentials;

import net.minecraft.world.inventory.Slot;

import net.blay09.mods.inventoryessentials.client.InventoryEssentialsClient;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = InventoryEssentialsClient.class, remap = false)
public abstract class InventoryEssentialsClientMixin {

    @Shadow
    @Nullable
    private static Slot lastDragHoverSlot;

    @Inject(method = "initialize", at = @At("RETURN"))
    private static void sftcore$clearInterruptedDrag(CallbackInfo ci) {
        // Closing a menu mid-drag skips the normal mouse release.
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Closing event) -> lastDragHoverSlot = null);
    }
}
