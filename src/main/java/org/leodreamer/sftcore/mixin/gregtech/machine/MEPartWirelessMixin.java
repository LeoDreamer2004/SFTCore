package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.simple.me.WirelessGridHolder;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEHatchPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = { MEBusPartMachine.class, MEHatchPartMachine.class }, remap = false)
public abstract class MEPartWirelessMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sftcore$attachWireless(CallbackInfo ci) {
        WirelessGridHolder.attach((MetaMachine) (Object) this);
    }
}
