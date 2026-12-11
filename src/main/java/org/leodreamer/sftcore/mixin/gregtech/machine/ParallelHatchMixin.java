package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ParallelHatchPartMachine.class, remap = false)
public abstract class ParallelHatchMixin {

    @Mutable
    @Final
    @Shadow
    private int maxParallel;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void sftcore$modifyMaxParallel(BlockEntityCreationInfo info, int tier, CallbackInfo ci) {
        this.maxParallel *= 4;
        this.setCurrentParallel(this.maxParallel);
    }

    @Shadow
    public abstract void setCurrentParallel(int parallelAmount);

    @Inject(method = "canShared", at = @At("HEAD"), cancellable = true)
    private void sftcore$canShared(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
