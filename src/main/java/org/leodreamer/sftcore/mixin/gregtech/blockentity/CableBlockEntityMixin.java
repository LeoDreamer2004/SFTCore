package org.leodreamer.sftcore.mixin.gregtech.blockentity;

import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;
import org.leodreamer.sftcore.integration.gregtech.BareWireEffects;

import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(CableBlockEntity.class)
public abstract class CableBlockEntityMixin {

    @Unique
    private long sftcore$nextSparkTick;

    @Inject(method = "incrementAmperage", at = @At("HEAD"), remap = false)
    private void sftcore$onCurrent(long amps, long voltage, CallbackInfoReturnable<Boolean> cir) {
        var cable = (CableBlockEntity) (Object) this;
        if (amps <= 0 || voltage <= 0 || !(cable.getLevel() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        if (now < sftcore$nextSparkTick) {
            return;
        }
        if (
            cable.getPipeType().isCable() || cable.getNodeData().isSuperconductor() || cable.getFrameMaterial() != null
        ) {
            sftcore$nextSparkTick = now + 20;
            return;
        }
        sftcore$nextSparkTick = now + 40 + level.random.nextInt(60);
        BareWireEffects.play(level, cable, now);
    }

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
