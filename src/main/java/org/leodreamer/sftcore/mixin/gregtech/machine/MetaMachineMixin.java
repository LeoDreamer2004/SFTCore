package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MetaMachine.class, remap = false)
public abstract class MetaMachineMixin {

    @Unique
    private static final boolean sftcore$spoilageEnabled = SpoilUtils.spoilageEnabled();

    // GTM scans these inventories independently of its spoilage event listeners.
    @WrapOperation(
        method = "executeTick",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/MetaMachine;getTraits(Ljava/lang/Class;)Ljava/util/List;"
        )
    )
    private <T extends MachineTrait> List<T> sftcore$getSpoilageHandlers(
        MetaMachine machine, Class<T> type, Operation<List<T>> original
    ) {
        if (!sftcore$spoilageEnabled && type == NotifiableItemStackHandler.class) {
            return List.of();
        }
        return original.call(machine, type);
    }
}
