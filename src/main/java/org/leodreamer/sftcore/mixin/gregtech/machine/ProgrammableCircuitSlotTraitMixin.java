package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.trait.CatalystItemStackHandler;
import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntCircuitIngredient;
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

    // Let GTM check the controller, slot and ghost-circuit settings first.
    @Inject(
        method = "handleRecipeInner", cancellable = true, remap = false,
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/common/machine/trait/ProgrammableCircuitSlotTrait;getHandlerIO()Lcom/gregtechceu/gtceu/api/capability/recipe/IO;"
        )
    )
    private void sftcore$matchVirtualCatalyst(
        IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate,
        CallbackInfoReturnable<List<SizedIngredient>> cir
    ) {
        var circuit = (ProgrammableCircuitSlotTrait) (Object) this;
        var stack = circuit.storage.getStackInSlot(0);
        if (recipe == null || io != IO.IN || stack.isEmpty()) {
            return;
        }
        if (circuit.getMachine().getTrait(ProgrammableCircuitHandler.class) == null) {
            return;
        }
        if (CatalystItemStackHandler.isConsumed(recipe, stack)) {
            cir.setReturnValue(left);
            return;
        }
        if (!simulate || left.size() != 1 || !recipe.ingredientActions.isEmpty()) {
            return;
        }
        var required = left.getFirst();
        if (
            required.count() == 1 && required.ingredient().getCustomIngredient() instanceof IntCircuitIngredient config
        ) {
            if (config.test(stack)) {
                left.clear();
            }
            cir.setReturnValue(left);
        }
    }
}
