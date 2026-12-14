package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.trait.CatalystItemStackHandler;
import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(ProgrammableCircuitSlotTrait.class)
public abstract class ProgrammableCircuitSlotTraitMixin {

    @Inject(method = "handleRecipeInner", at = @At("HEAD"), cancellable = true, remap = false)
    private void sftcore$protectVirtualCatalyst(
        IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate,
        CallbackInfoReturnable<List<SizedIngredient>> cir
    ) {
        var circuit = (ProgrammableCircuitSlotTrait) (Object) this;
        var stack = circuit.storage.getStackInSlot(0);
        if (recipe == null || io != IO.IN || stack.isEmpty()) {
            return;
        }
        if (
            circuit.getMachine().getTrait(ProgrammableCircuitHandler.class) != null &&
                CatalystItemStackHandler.isConsumed(recipe, stack)
        ) {
            cir.setReturnValue(left);
        }
    }
}
