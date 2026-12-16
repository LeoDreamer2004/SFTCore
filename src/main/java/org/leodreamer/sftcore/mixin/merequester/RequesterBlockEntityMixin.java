package org.leodreamer.sftcore.mixin.merequester;

import appeng.api.networking.ticking.TickingRequest;
import com.almostreliable.merequester.requester.RequesterBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = RequesterBlockEntity.class, remap = false)
public abstract class RequesterBlockEntityMixin {

    @Inject(method = "getTickingRequest", at = @At("HEAD"), cancellable = true)
    private void sftcore$slowRestocking(CallbackInfoReturnable<TickingRequest> cir) {
        cir.setReturnValue(new TickingRequest(20, 100, false, 20));
    }
}
