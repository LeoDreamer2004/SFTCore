package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.machine.multiblock.AdvancedAssemblyLineMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalRecipeModifiers;
import org.leodreamer.sftcore.common.optics.OpticalDevice;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Mixin(GTRecipeModifiers.class)
public class GTRecipeModifiersMixin {

    @Final
    @Shadow(remap = false)
    @Mutable
    public static Function<OverclockingLogic, RecipeModifier> ELECTRIC_OVERCLOCK;

    @WrapOperation(
        method = "batchMode",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/recipe/modifier/ParallelLogic;getParallelAmountWithoutEU(Lcom/gregtechceu/gtceu/api/machine/MetaMachine;Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;I)I"
        ),
        remap = false
    )
    private static int sftcore$limitBatches(
        MetaMachine machine, GTRecipe recipe, int limit, Operation<Integer> original
    ) {
        if (machine instanceof OpticalDevice && machine instanceof IRecipeLogicMachine logic) {
            return OpticalRecipeModifiers.batchLimit(logic, recipe, limit);
        }
        if (machine instanceof AdvancedAssemblyLineMachine line) {
            limit = line.orderedLimit(recipe, limit);
        }
        return original.call(machine, recipe, limit);
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void fixOverlock(CallbackInfo ci) {
        ELECTRIC_OVERCLOCK = Util
            .memoize(logic -> (machine, recipe) -> {
                if (recipe.duration == 0) {
                    recipe.duration = 1;
                }

                if (!(machine instanceof IOverclockMachine overclockMachine)) {

                    return ModifierFunction.IDENTITY;

                }
                if (RecipeHelper.getRecipeEUtTier(recipe) > overclockMachine.getMaxOverclockTier()) {
                    return ModifierFunction
                        .cancel(Component.translatable("gui.gtceu.recipe_modifier.insufficient_voltage"));
                }
                return logic.getModifier(machine, recipe, overclockMachine.getOverclockVoltage());
            });
    }
}
