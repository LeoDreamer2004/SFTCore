package org.leodreamer.sftcore.integration.ae2.progress;

import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.integration.ae2.progress.ProcessingStatus.Cycle;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MachineCycle {

    private MachineCycle() {}

    static @Nullable Cycle read(IRecipeLogicMachine machine, AEKey output) {
        var name = machine.self().getDefinition().getDescriptionId();
        if (machine instanceof MultiblockControllerMachine controller && !controller.isFormed()) {
            return new Cycle(name, 0, 0, 0, Optional.of(Component.translatable("gui.gtceu.machine.invalid_structure")));
        }

        var logic = machine.getRecipeLogic();
        var reason = logic.getBestFailureReason();
        if (logic.isSuspend() && reason == null) {
            reason = Component.translatable("gui.gtceu.machine.work_paused");
        } else if (logic.isWaiting() && reason == null) {
            reason = Component.translatable("gui.gtceu.machine.waiting");
        }

        // An idle machine can retain its last recipe. Only report a matching failed candidate.
        if (!logic.isActive()) {
            var failed = logic.getBestFailureRecipe();
            if (reason == null || (failed != null && !produces(failed, output))) {
                return null;
            }
            return new Cycle(name, 0, 0, 0, Optional.of(reason));
        }
        var recipe = logic.getLastUnrolledRecipe();
        if (recipe == null) {
            recipe = logic.getLastRecipe();
        }
        if (recipe == null || !produces(recipe, output)) {
            return null;
        }
        return new Cycle(
            name, logic.getProgress(), logic.getMaxProgress(), recipe.parallels, Optional.ofNullable(reason)
        );
    }

    private static boolean produces(GTRecipe recipe, AEKey output) {
        if (output instanceof AEItemKey item) {
            for (var content : recipe.getOutputContents(ItemRecipeCapability.CAP)) {
                var ingredient = ItemRecipeCapability.CAP.of(content.content()).ingredient();
                for (var stack : ingredient.getItems()) {
                    if (item.matches(stack)) {
                        return true;
                    }
                }
            }
        } else if (output instanceof AEFluidKey fluid) {
            for (var content : recipe.getOutputContents(FluidRecipeCapability.CAP)) {
                for (var stack : FluidRecipeCapability.CAP.of(content.content()).getFluids()) {
                    if (fluid.matches(stack)) {
                        return true;
                    }
                }
            }
        } else if (output instanceof MekanismKey chemical) {
            for (var content : recipe.getOutputContents(ChemicalRecipeCapability.CAP)) {
                var stack = ChemicalRecipeCapability.CAP.of(content.content());
                if (!stack.isEmpty() && chemical.equals(MekanismKey.of(stack))) {
                    return true;
                }
            }
        }
        return false;
    }
}
