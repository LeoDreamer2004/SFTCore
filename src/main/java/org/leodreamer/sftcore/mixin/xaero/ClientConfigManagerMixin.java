package org.leodreamer.sftcore.mixin.xaero;

import org.leodreamer.sftcore.integration.xaero.XaeroHudCache;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// XaeroLib ships nested in both map jars. Cache only the profile, not redirects or server-enforced values.
@Pseudo
@Mixin(targets = "xaero.lib.client.config.ClientConfigManager", remap = false)
public abstract class ClientConfigManagerMixin {

    @Inject(method = "getCurrentProfile", at = @At("HEAD"), cancellable = true)
    private void sftcore$reuseProfile(CallbackInfoReturnable<Object> cir) {
        var profile = XaeroHudCache.get(this);
        if (profile != null) {
            cir.setReturnValue(profile);
        }
    }

    @Inject(method = "getCurrentProfile", at = @At("RETURN"))
    private void sftcore$rememberProfile(CallbackInfoReturnable<Object> cir) {
        XaeroHudCache.put(this, cir.getReturnValue());
    }
}
