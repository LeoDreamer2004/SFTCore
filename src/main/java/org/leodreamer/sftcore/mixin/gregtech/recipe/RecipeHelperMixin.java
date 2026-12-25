package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.integration.ae2.logic.MEOutputRouting;
import org.leodreamer.sftcore.integration.gregtech.FixedRecipeInputs;
import org.leodreamer.sftcore.integration.gregtech.MachineRecipeIO;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;

import net.minecraft.MethodsReturnNonnullByDefault;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeHelper.class, remap = false)
public abstract class RecipeHelperMixin {

    @Inject(
        method = "handleRecipe", at = @At(value = "NEW", target = "com/gregtechceu/gtceu/api/recipe/RecipeRunner"),
        cancellable = true
    )
    private static void sftcore$handleFixedTransfers(
        IRecipeCapabilityHolder holder, GTRecipe recipe, IO io, Map<RecipeCapability<?>, List<Content>> contents,
        Map<RecipeCapability<?>, Object2IntMap<?>> chanceCaches, boolean isTick, boolean simulated,
        CallbackInfoReturnable<ActionResult> cir
    ) {
        if (isTick && MachineRecipeIO.tryEnergyTransfer(holder, io, contents, simulated)) {
            cir.setReturnValue(ActionResult.SUCCESS);
        } else if (!isTick && io == IO.IN) {
            var result = FixedRecipeInputs.tryTransfer(holder, recipe, contents, simulated);
            if (result != null) {
                cir.setReturnValue(result);
            }
        } else if (io == IO.OUT && MEOutputRouting.tryTransfer(holder, recipe, contents, isTick, simulated)) {
            cir.setReturnValue(ActionResult.SUCCESS);
        }
    }

    @Inject(method = "doTickPrerolls", at = @At("HEAD"), cancellable = true)
    private static void sftcore$skipFixedTickCopy(
        GTRecipe recipe, IdentityHashMap<RecipeCapability<?>, Object2IntMap<?>> chanceCaches,
        @Nullable GTRecipe lastDisplayedRecipe, CallbackInfoReturnable<GTRecipe> cir
    ) {
        if (!recipe.hasTick() || lastDisplayedRecipe == null) {
            return;
        }
        // Keep the original path if the displayed template differs or contains anything that must be rerolled.
        if (
            sftcore$sameTickContents(recipe.tickInputs, lastDisplayedRecipe.tickInputs) &&
                sftcore$sameTickContents(recipe.tickOutputs, lastDisplayedRecipe.tickOutputs) &&
                sftcore$hasFixedAmounts(lastDisplayedRecipe.tickInputs) &&
                sftcore$hasFixedAmounts(lastDisplayedRecipe.tickOutputs)
        ) {
            cir.setReturnValue(recipe);
        }
    }

    @Unique
    private static boolean sftcore$sameTickContents(
        Map<RecipeCapability<?>, List<Content>> current, Map<RecipeCapability<?>, List<Content>> displayed
    ) {
        if (current == displayed || current.equals(displayed)) {
            return true;
        }
        // Recipe copies omit empty capability lists; those do not change the IO that will be executed.
        int count = 0;
        for (var entry : current.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                if (!entry.getValue().equals(displayed.get(entry.getKey()))) {
                    return false;
                }
                count++;
            }
        }
        for (var contents : displayed.values()) {
            if (!contents.isEmpty()) {
                count--;
            }
        }
        return count == 0;
    }

    @Unique
    private static boolean sftcore$hasFixedAmounts(Map<RecipeCapability<?>, List<Content>> entries) {
        for (var contents : entries.values()) {
            for (var content : contents) {
                if (MachineRecipeIO.isRanged(content)) {
                    return false;
                }
            }
        }
        return true;
    }
}
