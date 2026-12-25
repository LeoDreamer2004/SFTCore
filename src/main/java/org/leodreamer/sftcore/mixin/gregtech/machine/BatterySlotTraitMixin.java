package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.machine.trait.BatterySlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = BatterySlotTrait.class, remap = false)
public abstract class BatterySlotTraitMixin {

    @Shadow
    @Final
    private CustomItemStackHandler storage;

    @ModifyArg(
        method = "onMachineLoad", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/notifiable/NotifiableEnergyContainer;addChangedListener(Ljava/lang/Runnable;)Lcom/gregtechceu/gtceu/utils/ISubscription;"
        )
    )
    private Runnable sftcore$checkOccupiedBattery(Runnable listener) {
        // Insertion and removal still update the subscription through the slot's own change listener.
        return () -> {
            if (!storage.getStackInSlot(0).isEmpty()) {
                listener.run();
            }
        };
    }
}
