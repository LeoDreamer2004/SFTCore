package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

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
        if (recipe != null) {
            for (int slot = 0; slot < storage.getSlots(); slot++) {
                if (isConsumed(recipe, storage.getStackInSlot(slot))) {
                    return left;
                }
            }
        }
        return super.handleRecipeInner(io, recipe, left, simulate);
    }

    public static boolean isConsumed(GTRecipe recipe, ItemStack stack) {
        return !stack.isEmpty() &&
            (isConsumed(recipe.getInputContents(ItemRecipeCapability.CAP), stack) ||
                isConsumed(recipe.getTickInputContents(ItemRecipeCapability.CAP), stack));
    }

    private static boolean isConsumed(List<Content> inputs, ItemStack stack) {
        for (var content : inputs) {
            if (content.chance() > 0 && ((SizedIngredient) content.content()).ingredient().test(stack)) {
                return true;
            }
        }
        return false;
    }
}
