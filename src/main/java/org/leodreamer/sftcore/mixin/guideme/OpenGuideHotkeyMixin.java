package org.leodreamer.sftcore.mixin.guideme;

import org.leodreamer.sftcore.integration.jei.DeferredTooltipSearch;

import guideme.internal.hotkey.OpenGuideHotkey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = OpenGuideHotkey.class, remap = false)
public abstract class OpenGuideHotkeyMixin {

    // GuideME reuses the first hovered stack's guide pages for the rest of the tick.
    @Inject(method = "handleTooltip", at = @At("HEAD"), cancellable = true)
    private static void sftcore$skipSearchHotkey(CallbackInfo ci) {
        if (DeferredTooltipSearch.isIndexing()) {
            ci.cancel();
        }
    }
}
