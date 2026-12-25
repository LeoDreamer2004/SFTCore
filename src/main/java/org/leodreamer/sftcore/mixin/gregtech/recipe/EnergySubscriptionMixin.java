package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.utils.ISubscription;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = WorkableTieredMachine.class, remap = false)
public abstract class EnergySubscriptionMixin {

    @WrapOperation(
        method = "onLoad", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeHandlerList;subscribe(Ljava/lang/Runnable;)Lcom/gregtechceu/gtceu/utils/ISubscription;"
        )
    )
    private ISubscription sftcore$bindEnergyListener(
        RecipeHandlerList handlers, Runnable listener, Operation<ISubscription> original
    ) {
        // Tiered machines share this wakeup with the other handlers on the same IO side.
        var machine = (IRecipeLogicMachine) this;
        return original.call(handlers, SFTRecipeLogic.energyHandlerListener(machine, handlers, listener));
    }
}
