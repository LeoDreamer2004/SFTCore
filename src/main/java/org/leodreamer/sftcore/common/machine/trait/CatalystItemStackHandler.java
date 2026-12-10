package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CatalystItemStackHandler extends NotifiableItemStackHandler {

    public CatalystItemStackHandler(int slots, IO handlerIO, IO capabilityIO) {
        super(slots, handlerIO, capabilityIO, CustomItemStackHandler::new);
    }

    @Override
    public List<SizedIngredient> handleRecipeInner(
        IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate
    ) {
        if (recipe == null) {
            return super.handleRecipeInner(io, null, left, simulate);
        }
        for (var content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            if (content.chance() <= 0) {
                continue;
            }
            var ingredient = ((SizedIngredient) content.content()).ingredient();
            for (int slot = 0; slot < storage.getSlots(); slot++) {
                var stack = storage.getStackInSlot(slot);
                if (!stack.isEmpty() && ingredient.test(stack)) {
                    return left;
                }
            }
        }
        return super.handleRecipeInner(io, recipe, left, simulate);
    }
}
