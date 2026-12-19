package org.leodreamer.sftcore.mixin.ponder;

import org.leodreamer.sftcore.integration.jei.DeferredTooltipSearch;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.PonderTooltipHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = PonderTooltipHandler.class, remap = false)
public abstract class PonderTooltipHandlerMixin {

    @Shadow
    public static boolean enable;

    @Shadow
    private static Component makeProgressBar(float progress) {
        throw new AssertionError();
    }

    // Preserve the searchable hint without changing the hovered stack or advancing the key hold.
    @Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
    private static void sftcore$indexHint(List<Component> toolTip, ItemStack stack, CallbackInfo ci) {
        if (!DeferredTooltipSearch.isIndexing()) {
            return;
        }
        ci.cancel();
        if (
            enable && !stack.isEmpty() && PonderIndex.getSceneAccess().doScenesExistForId(
                RegisteredObjectsHelper.getKeyOrThrow(stack.getItem())
            )
        ) {
            toolTip.add(toolTip.size() < 2 ? toolTip.size() : 1, makeProgressBar(0));
        }
    }
}
