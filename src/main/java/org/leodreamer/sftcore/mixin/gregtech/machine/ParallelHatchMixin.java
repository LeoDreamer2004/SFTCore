package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ParallelHatchPartMachine.class, remap = false)
public abstract class ParallelHatchMixin {

    @ModifyReturnValue(method = "getMaxParallel", at = @At("RETURN"))
    private static int sftcore$modifyMaxParallel(int original) {
        return original * 4;
    }

    @Inject(method = "canShared", at = @At("HEAD"), cancellable = true)
    private void sftcore$canShared(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
