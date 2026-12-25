package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableLaserContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.RecipeAmperageEnergyContainer;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = NotifiableEnergyContainer.class, remap = false)
public abstract class NotifiableEnergyContainerMixin {

    @Shadow
    protected @Nullable TickableSubscription outputSubs;

    @WrapWithCondition(
        method = "setEnergyStored", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/notifiable/NotifiableEnergyContainer;checkOutputSubscription()V"
        )
    )
    private boolean sftcore$needsOutputUpdate(NotifiableEnergyContainer container) {
        var type = container.getClass();
        if (
            type != NotifiableEnergyContainer.class && type != RecipeAmperageEnergyContainer.class &&
                type != NotifiableLaserContainer.class
        ) {
            return true;
        }
        long voltage = container.getOutputVoltage();
        if (voltage <= 0) {
            return false;
        }
        // Recheck amperage only when the current subscription disagrees with the one-packet threshold.
        boolean subscribed = outputSubs != null && outputSubs.isStillSubscribed();
        return (container.getEnergyStored() >= voltage) != subscribed;
    }
}
