package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.integration.ae2.logic.MERecipeOutput;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(
    targets = "com.gregtechceu.gtceu.integration.ae2.machine.MEOutputBusPartMachine$InaccessibleInfiniteHandler",
    remap = false
)
public abstract class MEOutputBusHandlerMixin extends NotifiableItemStackHandler implements MERecipeOutput.Handler {

    @Unique
    private MERecipeOutput sftcore$output;

    protected MEOutputBusHandlerMixin() {
        super(0, IO.OUT);
    }

    @Shadow
    public abstract KeyStorage getInternalBuffer();

    @Override
    public MERecipeOutput sftcore$getRecipeOutput() {
        if (sftcore$output == null) {
            sftcore$output = new MERecipeOutput(getInternalBuffer(), Long.MAX_VALUE);
        }
        return sftcore$output;
    }

    @Override
    public List<SizedIngredient> handleRecipeInner(
        IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate
    ) {
        if (io != IO.OUT || recipe != null && !recipe.ingredientActions.isEmpty()) {
            return super.handleRecipeInner(io, recipe, left, simulate);
        }
        return sftcore$getRecipeOutput().handleItems(recipe, left, simulate);
    }
}
