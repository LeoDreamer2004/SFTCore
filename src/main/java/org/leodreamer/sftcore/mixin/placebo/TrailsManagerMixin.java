package org.leodreamer.sftcore.mixin.placebo;

import dev.shadowsoffire.placebo.patreon.TrailsManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = TrailsManager.class, remap = false)
public abstract class TrailsManagerMixin {

    @Inject(method = { "init", "clientTick" }, at = @At("HEAD"), cancellable = true)
    private static void sftcore$disableRemoteTrails(CallbackInfo ci) {
        ci.cancel();
    }
}
