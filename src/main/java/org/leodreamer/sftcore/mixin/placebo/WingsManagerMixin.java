package org.leodreamer.sftcore.mixin.placebo;

import dev.shadowsoffire.placebo.patreon.WingsManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = WingsManager.class, remap = false)
public abstract class WingsManagerMixin {

    // Keep the local setup work queued before the download thread.
    @Inject(method = "init", at = @At(value = "NEW", target = "java/lang/Thread"), cancellable = true)
    private static void sftcore$skipWingDownload(CallbackInfo ci) {
        ci.cancel();
    }
}
