package org.leodreamer.sftcore.mixin.gregtech.blockentity;

import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;

import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(CableBlockEntity.class)
public abstract class CableBlockEntityMixin {

    @Inject(
        method = "updateHeat",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z",
            ordinal = 0
        )
    )
    private void sftcore$triggerAdvancementWhenWireBurned(CallbackInfoReturnable<Boolean> cir) {
        SFTCriteriaTriggers.WIRE_BURNED.trigger((CableBlockEntity) (Object) this);
    }
}
