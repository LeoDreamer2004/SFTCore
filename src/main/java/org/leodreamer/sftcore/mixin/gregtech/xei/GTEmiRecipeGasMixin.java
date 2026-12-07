package org.leodreamer.sftcore.mixin.gregtech.xei;

import org.leodreamer.sftcore.api.recipe.capability.GasRecipeCapability;
import org.leodreamer.sftcore.integration.emi.recipe.IGTEmiRecipe;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.integration.recipeviewer.emi.recipe.GTEmiRecipe;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.jemi.JemiUtil;
import mekanism.client.jei.MekanismJEI;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Mixin(value = GTEmiRecipe.class, remap = false)
public abstract class GTEmiRecipeGasMixin implements IGTEmiRecipe {

    @Final
    @Shadow
    GTRecipe recipe;

    @Unique
    private List<EmiIngredient> sftcore$inputs;

    @Unique
    private List<EmiStack> sftcore$outputs;

    @Override
    public GTRecipe sftcore$recipe() {
        return recipe;
    }

    @WrapMethod(method = "getInputs")
    private List<EmiIngredient> sftcore$cacheInputs(Operation<List<EmiIngredient>> original) {
        if (sftcore$inputs == null) {
            var inputs = original.call();
            recipe.getInputContents(GasRecipeCapability.CAP).stream()
                .map(content -> sftcore$createGasStack(recipe, content))
                .filter(stack -> !stack.isEmpty())
                .forEach(inputs::add);
            sftcore$inputs = List.copyOf(inputs);
        }
        return sftcore$inputs;
    }

    @WrapMethod(method = "getOutputs")
    private List<EmiStack> sftcore$cacheOutputs(Operation<List<EmiStack>> original) {
        if (sftcore$outputs == null) {
            var outputs = original.call();
            recipe.getOutputContents(GasRecipeCapability.CAP).stream()
                .map(content -> sftcore$createGasStack(recipe, content))
                .filter(stack -> !stack.isEmpty())
                .forEach(outputs::add);
            sftcore$outputs = List.copyOf(outputs);
        }
        return sftcore$outputs;
    }

    @Unique
    private static EmiStack sftcore$createGasStack(GTRecipe recipe, Content content) {
        var gas = GasRecipeCapability.CAP.of(content.content());
        if (gas == null || gas.isEmpty()) {
            return EmiStack.EMPTY;
        }

        var stack = JemiUtil.getStack(MekanismJEI.TYPE_GAS, gas.copy());
        stack.setAmount(gas.getAmount());

        float chance = (float) content.chance() / content.maxChance();
        stack.setChance(chance);
        return stack;
    }
}
