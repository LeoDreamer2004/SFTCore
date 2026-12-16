package org.leodreamer.sftcore.mixin.mekanism;

import org.leodreamer.sftcore.common.data.SFTBlockEntities;
import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mekanism.common.content.network.transmitter.MechanicalPipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MechanicalPipe.class, remap = false)
public abstract class MechanicalPipeMixin {

    // Keep Mekanism's remaining-space checks for both standalone pipes and joined networks.
    @ModifyExpressionValue(
        method = { "getCapacity", "getAvailablePull" },
        at = {
            @At(value = "INVOKE", target = "Lmekanism/common/tier/PipeTier;getPipeCapacity()I"),
            @At(value = "INVOKE", target = "Lmekanism/common/tier/PipeTier;getPipePullAmount()I")
        },
        require = 3
    )
    private int sftcore$prismaticRate(int original) {
        var pipe = (MechanicalPipe) (Object) this;
        return pipe.getTransmitterTile().getType() == SFTBlockEntities.PRISMATIC_MECHANICAL_PIPE.get() ?
            PrismaticPipe.RATE : original;
    }
}
